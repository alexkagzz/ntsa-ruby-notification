package com.ntsa.rubyservice.notification.repo;

import com.ntsa.rubyservice.notification.entity.NotificationBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationBatchRepository extends JpaRepository<NotificationBatch, Long> {
    Optional<NotificationBatch> findByBatchExternalId(String batchExternalId);

    long countByState(String state);
}


