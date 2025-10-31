package com.ntsa.rubyservice.notification.repo;

import com.ntsa.rubyservice.notification.entity.OutboxEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEntry, Long> {
    
    @Query(value = "SELECT * FROM NTSA_OUTBOX WHERE PROCESSED_AT IS NULL ORDER BY PRODUCED_AT ASC FETCH FIRST :limit ROWS ONLY", nativeQuery = true)
    List<OutboxEntry> findUnprocessedEntries(@Param("limit") int limit);

    long countByProcessedAtIsNull();
}


