package com.ntsa.rubyservice.notification.metrics;

import com.ntsa.rubyservice.notification.repo.NotificationBatchRepository;
import com.ntsa.rubyservice.notification.repo.NotificationCardRepository;
import com.ntsa.rubyservice.notification.repo.OutboxRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class NotificationMetrics {

    public NotificationMetrics(MeterRegistry registry,
                               OutboxRepository outboxRepository,
                               NotificationBatchRepository batchRepository,
                               NotificationCardRepository cardRepository) {

        Gauge.builder("ntsa.outbox.pending", outboxRepository, OutboxRepository::countByProcessedAtIsNull)
                .description("Number of outbox entries pending ingestion")
                .register(registry);

        Gauge.builder("ntsa.batch.pending", batchRepository, repo -> repo.countByState("PENDING"))
                .description("Number of notification batches in PENDING state")
                .register(registry);

        Gauge.builder("ntsa.batch.sending", batchRepository, repo -> repo.countByState("SENDING"))
                .description("Number of notification batches in SENDING state")
                .register(registry);

        Gauge.builder("ntsa.batch.done", batchRepository, repo -> repo.countByState("DONE"))
                .description("Number of notification batches in DONE state")
                .register(registry);

        Gauge.builder("ntsa.batch.failed", batchRepository, repo -> repo.countByState("FAILED"))
                .description("Number of notification batches in FAILED state")
                .register(registry);

        Gauge.builder("ntsa.card.pending", cardRepository, repo -> repo.countByNotifyState("PENDING"))
                .description("Number of cards pending notification")
                .register(registry);

        Gauge.builder("ntsa.card.sending", cardRepository, repo -> repo.countByNotifyState("SENDING"))
                .description("Number of cards currently being sent")
                .register(registry);

        Gauge.builder("ntsa.card.sent", cardRepository, repo -> repo.countByNotifyState("SENT"))
                .description("Number of cards successfully sent")
                .register(registry);

        Gauge.builder("ntsa.card.failed", cardRepository, repo -> repo.countByNotifyState("FAILED"))
                .description("Number of cards failed to send")
                .register(registry);
    }
}


