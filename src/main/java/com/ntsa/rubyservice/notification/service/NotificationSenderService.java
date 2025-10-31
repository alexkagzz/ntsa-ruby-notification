package com.ntsa.rubyservice.notification.service;

import com.ntsa.rubyservice.config.NTSANotificationSoapClient;
import com.ntsa.rubyservice.notification.entity.NotificationBatch;
import com.ntsa.rubyservice.notification.entity.NotificationCard;
import com.ntsa.rubyservice.notification.repo.NotificationBatchRepository;
import com.ntsa.rubyservice.notification.repo.NotificationCardRepository;
import com.ntsa.rubyservice.soap.ObjectFactory;
import com.ntsa.rubyservice.soap.UpdateOrderStatus;
import com.ntsa.rubyservice.soap.UpdateOrderStatusResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.bind.JAXBElement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationSenderService {

    private static final Logger log = LoggerFactory.getLogger(NotificationSenderService.class);
    
    private final NotificationCardRepository cardRepository;
    private final NotificationBatchRepository batchRepository;
    private final NTSANotificationSoapClient soapClient;
    
    @Value("${ntsa.notification.max.retries:3}")
    private int maxRetries;
    
    @Value("${ntsa.notification.stale.sending.timeout.seconds:300}")
    private int staleSendingTimeoutSeconds;

    public NotificationSenderService(NotificationCardRepository cardRepository,
                                     NotificationBatchRepository batchRepository,
                                     NTSANotificationSoapClient soapClient) {
        this.cardRepository = cardRepository;
        this.batchRepository = batchRepository;
        this.soapClient = soapClient;
    }

    /**
     * Claims pending cards for processing by resetting stale SENDING cards and claiming PENDING cards.
     * This handles recovery from crashes and prevents duplicate processing.
     */
    @Transactional
    public void claimPendingCards(int batchSize) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime staleBefore = now.minusSeconds(staleSendingTimeoutSeconds);
        
        // First, reset any stale SENDING cards (stuck due to crashes) back to PENDING
        int resetCount = cardRepository.resetStaleSendingCards(staleBefore, now);
        if (resetCount > 0) {
            log.info("Reset {} stale SENDING cards back to PENDING (were stuck > {} seconds)", 
                    resetCount, staleSendingTimeoutSeconds);
        }
        
        // Find pending cards (including those just reset from stale SENDING)
        List<NotificationCard> pendingCards = cardRepository.findPendingCards(batchSize);
        
        if (pendingCards.isEmpty()) {
            return;
        }

        // Claim cards by updating their state to SENDING (prevents duplicate processing)
        List<Long> cardIds = new ArrayList<>();
        for (NotificationCard card : pendingCards) {
            cardIds.add(card.getId());
        }
        
        int claimed = cardRepository.claimPendingCards(cardIds, now);
        
        if (claimed > 0) {
            log.info("Claimed {} pending notification cards for processing", claimed);
        } else {
            log.debug("No cards were claimed (may have been processed by another instance)");
        }
    }

    /**
     * Processes cards that are in SENDING state by actually sending the notifications.
     * This method should be called after claimPendingCards() to process the claimed cards.
     */
    @Transactional
    public void sendClaimedNotifications(int batchSize) {
        // Find cards that are in SENDING state (claimed for processing)
        List<NotificationCard> sendingCards = cardRepository.findSendingCards(batchSize);
        
        if (sendingCards.isEmpty()) {
            return;
        }

        log.info("Sending notifications for {} claimed cards", sendingCards.size());

        for (NotificationCard card : sendingCards) {
            // Double-check state hasn't changed (defensive check)
            if (!"SENDING".equals(card.getNotifyState())) {
                continue;
            }
            
            try {
                sendNotification(card);
            } catch (Exception e) {
                log.error("Error sending notification for card {} (order: {})", card.getId(), card.getOrderId(), e);
                handleFailure(card, e.getMessage());
            }
        }

        // Update batch states after processing
        updateBatchStates();
    }

    private void sendNotification(NotificationCard card) {
        log.info("Sending notification for order: {}", card.getOrderId());

        // Build SOAP request
        ObjectFactory factory = new ObjectFactory();
        UpdateOrderStatus request = factory.createUpdateOrderStatus();
        
        if (card.getOrderId() != null) {
            request.setOrderId(factory.createUpdateOrderStatusOrderId(card.getOrderId()));
        }
        if (card.getStatus() != null) {
            request.setStatus(factory.createUpdateOrderStatusStatus(card.getStatus()));
        }
        if (card.getCsn() != null) {
            request.setCSN(factory.createUpdateOrderStatusCSN(card.getCsn()));
        }
        if (card.getCbn() != null) {
            request.setCBN(factory.createUpdateOrderStatusCBN(card.getCbn()));
        }
        if (card.getMessage() != null) {
            request.setMessage(factory.createUpdateOrderStatusMessage(card.getMessage()));
        }

        // Send SOAP request
        UpdateOrderStatusResponse response = soapClient.sendUpdateOrderStatus(request);

        // Check response
        if (response != null && response.getUpdateOrderStatusResult() != null) {
            JAXBElement<com.ntsa.rubyservice.soap.Response> resultElement = response.getUpdateOrderStatusResult();
            com.ntsa.rubyservice.soap.Response result = resultElement.getValue();
            
            if (result != null) {
                String code = null;
                String message = null;
                
                if (result.getCode() != null && result.getCode().getValue() != null) {
                    code = result.getCode().getValue();
                }
                if (result.getMessage() != null && result.getMessage().getValue() != null) {
                    message = result.getMessage().getValue();
                }

                if ("OK".equalsIgnoreCase(code)) {
                    handleSuccess(card);
                    log.info("Successfully sent notification for order: {} - {}", card.getOrderId(), message);
                } else {
                    String errorMsg = String.format("SOAP returned non-OK code: %s - %s", code, message);
                    handleFailure(card, errorMsg);
                }
            } else {
                handleFailure(card, "SOAP response result is null");
            }
        } else {
            handleFailure(card, "SOAP response or result is null");
        }
    }

    private void handleSuccess(NotificationCard card) {
        card.setNotifyState("SENT");
        card.setAttemptCount(card.getAttemptCount() + 1);
        card.setLastError(null);
        card.setUpdatedAt(OffsetDateTime.now());
        cardRepository.save(card);
    }

    private void handleFailure(NotificationCard card, String errorMessage) {
        int newAttemptCount = card.getAttemptCount() + 1;
        card.setAttemptCount(newAttemptCount);
        card.setLastError(errorMessage);
        card.setUpdatedAt(OffsetDateTime.now());

        if (newAttemptCount >= maxRetries) {
            card.setNotifyState("FAILED");
            log.warn("Card {} (order: {}) exceeded max retries ({}). Marking as FAILED.", 
                    card.getId(), card.getOrderId(), maxRetries);
        } else {
            // Reset to PENDING for retry
            card.setNotifyState("PENDING");
            log.debug("Card {} (order: {}) will be retried. Attempt {}/{}", 
                    card.getId(), card.getOrderId(), newAttemptCount, maxRetries);
        }

        cardRepository.save(card);
    }

    @Transactional
    public void updateBatchStates() {
        List<NotificationBatch> batches = batchRepository.findAll();
        
        for (NotificationBatch batch : batches) {
            List<NotificationCard> cards = cardRepository.findByNotificationBatchId(batch.getId());
            
            if (cards.isEmpty()) {
                continue;
            }

            long pendingCount = cards.stream().filter(c -> "PENDING".equals(c.getNotifyState())).count();
            long sendingCount = cards.stream().filter(c -> "SENDING".equals(c.getNotifyState())).count();
            long sentCount = cards.stream().filter(c -> "SENT".equals(c.getNotifyState())).count();
            long failedCount = cards.stream().filter(c -> "FAILED".equals(c.getNotifyState())).count();
            
            String newState;
            if (pendingCount > 0 || sendingCount > 0) {
                newState = "SENDING";
            } else if (failedCount == cards.size()) {
                newState = "FAILED";
            } else if (sentCount == cards.size()) {
                newState = "DONE";
            } else {
                newState = "SENDING"; // Mixed state
            }

            if (!newState.equals(batch.getState())) {
                batch.setState(newState);
                batch.setUpdatedAt(OffsetDateTime.now());
                batchRepository.save(batch);
                log.debug("Updated batch {} state to: {} (sent: {}, failed: {}, pending: {})", 
                        batch.getBatchExternalId(), newState, sentCount, failedCount, pendingCount);
            }
        }
    }
}

