package com.ntsa.rubyservice.notification.controller;

import com.ntsa.rubyservice.notification.repo.NotificationBatchRepository;
import com.ntsa.rubyservice.notification.repo.NotificationCardRepository;
import com.ntsa.rubyservice.notification.repo.OutboxRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ntsa/notifications")
public class NotificationAdminController {

    private final OutboxRepository outboxRepository;
    private final NotificationBatchRepository batchRepository;
    private final NotificationCardRepository cardRepository;

    public NotificationAdminController(OutboxRepository outboxRepository,
                                       NotificationBatchRepository batchRepository,
                                       NotificationCardRepository cardRepository) {
        this.outboxRepository = outboxRepository;
        this.batchRepository = batchRepository;
        this.cardRepository = cardRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> body = new HashMap<>();
        body.put("outboxPending", outboxRepository.countByProcessedAtIsNull());
        Map<String, Object> batches = new HashMap<>();
        batches.put("pending", batchRepository.countByState("PENDING"));
        batches.put("sending", batchRepository.countByState("SENDING"));
        batches.put("done", batchRepository.countByState("DONE"));
        batches.put("failed", batchRepository.countByState("FAILED"));
        body.put("batches", batches);

        Map<String, Object> cards = new HashMap<>();
        cards.put("pending", cardRepository.countByNotifyState("PENDING"));
        cards.put("sending", cardRepository.countByNotifyState("SENDING"));
        cards.put("sent", cardRepository.countByNotifyState("SENT"));
        cards.put("failed", cardRepository.countByNotifyState("FAILED"));
        body.put("cards", cards);
        return ResponseEntity.ok(body);
    }
}


