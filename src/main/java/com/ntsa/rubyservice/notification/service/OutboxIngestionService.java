package com.ntsa.rubyservice.notification.service;

import com.ntsa.rubyservice.notification.entity.NotificationBatch;
import com.ntsa.rubyservice.notification.entity.NotificationCard;
import com.ntsa.rubyservice.notification.entity.OutboxEntry;
import com.ntsa.rubyservice.notification.repo.NotificationBatchRepository;
import com.ntsa.rubyservice.notification.repo.NotificationCardRepository;
import com.ntsa.rubyservice.notification.repo.OutboxRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OutboxIngestionService {

    private final OutboxRepository outboxRepository;
    private final NotificationBatchRepository batchRepository;
    private final NotificationCardRepository cardRepository;
    private final JdbcTemplate jdbcTemplate;

    public OutboxIngestionService(OutboxRepository outboxRepository,
                                  NotificationBatchRepository batchRepository,
                                  NotificationCardRepository cardRepository,
                                  JdbcTemplate jdbcTemplate) {
        this.outboxRepository = outboxRepository;
        this.batchRepository = batchRepository;
        this.cardRepository = cardRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void processOutboxBatch(int maxRows) {
        List<OutboxEntry> entries = outboxRepository.findUnprocessedEntries(maxRows);
        for (OutboxEntry entry : entries) {
            ingestOne(entry);
        }
    }

    private void ingestOne(OutboxEntry entry) {
        NotificationBatch batch = batchRepository.findByBatchExternalId(entry.getBatchExternalId())
                .orElseGet(() -> {
                    NotificationBatch nb = new NotificationBatch();
                    nb.setBatchExternalId(entry.getBatchExternalId());
                    nb.setState("PENDING");
                    OffsetDateTime now = OffsetDateTime.now();
                    nb.setCreatedAt(now);
                    nb.setUpdatedAt(now);
                    return batchRepository.save(nb);
                });

        // First, get all REQUEST.EXTERNAL_ID values that belong to this batch
        // Query: find REQUEST records that belong to the batch with the given external_id
        List<String> requestExternalIds = jdbcTemplate.query(
                "select r.EXTERNAL_ID\n" +
                        "from USR_PM3.REQUEST r\n" +
                        "where r.BATCH_ID in (\n" +
                        "    select b.ID\n" +
                        "    from USR_PM3.BATCH b\n" +
                        "    where b.EXTERNAL_ID = ?\n" +
                        ")",
                new Object[]{entry.getBatchExternalId()},
                (rs, rowNum) -> rs.getString("EXTERNAL_ID")
        );

        if (requestExternalIds.isEmpty()) {
            // No requests found for this batch - mark as processed but log warning
            entry.setProcessedAt(OffsetDateTime.now());
            outboxRepository.save(entry);
            return;
        }

        // For each REQUEST.EXTERNAL_ID, fetch card details and create NotificationCard
        List<NotificationCard> allCards = new ArrayList<>();
        for (String requestExternalId : requestExternalIds) {
            List<NotificationCard> cards = jdbcTemplate.query(
                    "select EXTERNAL_ID as ORDER_ID, d.PHYSICAL_STATE as STATUS, CHIP_SN as CSN, CARD_BODY_NUMBER as CBN, REJECTION as MESSAGE\n" +
                            "from USR_PM3.REQUEST r\n" +
                            "inner join USR_PM3.document d on r.DOCUMENT_ID = d.ID\n" +
                            "where r.EXTERNAL_ID = ?",
                    new Object[]{requestExternalId},
                    (rs, rowNum) -> mapCard(rs, batch)
            );
            allCards.addAll(cards);
        }

        cardRepository.saveAll(allCards);

        entry.setProcessedAt(OffsetDateTime.now());
        outboxRepository.save(entry);
    }

    private NotificationCard mapCard(ResultSet rs, NotificationBatch batch) throws SQLException {
        NotificationCard card = new NotificationCard();
        card.setNotificationBatch(batch);
        card.setOrderId(rs.getString("ORDER_ID"));
        card.setStatus(rs.getString("STATUS"));
        card.setCsn(rs.getString("CSN"));
        card.setCbn(rs.getString("CBN"));
        card.setMessage(rs.getString("MESSAGE"));
        card.setNotifyState("PENDING");
        card.setAttemptCount(0);
        OffsetDateTime now = OffsetDateTime.now();
        card.setCreatedAt(now);
        card.setUpdatedAt(now);
        return card;
    }
}


