package com.ntsa.rubyservice.notification.scheduler;

import com.ntsa.rubyservice.notification.service.OutboxIngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxScheduler.class);

    private final OutboxIngestionService ingestionService;

    public OutboxScheduler(OutboxIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @Scheduled(fixedDelayString = "${ntsa.outbox.poll.delay.ms:30000}")
    public void pollOutbox() {
        try {
            ingestionService.processOutboxBatch(100);
        } catch (Exception e) {
            log.error("Outbox polling failed", e);
        }
    }
}


