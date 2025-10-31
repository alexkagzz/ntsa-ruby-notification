package com.ntsa.rubyservice.notification.scheduler;

import com.ntsa.rubyservice.notification.service.NotificationSenderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationSenderScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationSenderScheduler.class);

    private final NotificationSenderService senderService;

    @Value("${ntsa.notification.send.batch.size:50}")
    private int batchSize;

    public NotificationSenderScheduler(NotificationSenderService senderService) {
        this.senderService = senderService;
    }

    @Scheduled(fixedDelayString = "${ntsa.notification.send.delay.ms:5000}")
    public void sendNotifications() {
        try {
            // Step 1: Claim pending cards (resets stale SENDING and claims PENDING -> SENDING)
            senderService.claimPendingCards(batchSize);
            
            // Step 2: Send claimed cards (processes SENDING cards)
            senderService.sendClaimedNotifications(batchSize);
        } catch (Exception e) {
            log.error("Error in notification sender scheduler", e);
        }
    }
}

