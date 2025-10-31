package com.ntsa.rubyservice.notification.repo;

import com.ntsa.rubyservice.notification.entity.NotificationCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface NotificationCardRepository extends JpaRepository<NotificationCard, Long> {
    
    @Query(value = "SELECT * FROM NTSA_NOTIF_CARD WHERE NOTIFY_STATE = 'PENDING' ORDER BY CREATED_AT ASC FETCH FIRST :limit ROWS ONLY", nativeQuery = true)
    List<NotificationCard> findPendingCards(@Param("limit") int limit);
    
    @Query(value = "SELECT * FROM NTSA_NOTIF_CARD WHERE NOTIFY_STATE = 'SENDING' ORDER BY UPDATED_AT ASC FETCH FIRST :limit ROWS ONLY", nativeQuery = true)
    List<NotificationCard> findSendingCards(@Param("limit") int limit);
    
    @Query("SELECT c FROM NotificationCard c WHERE c.notificationBatch.id = :batchId")
    List<NotificationCard> findByNotificationBatchId(@Param("batchId") Long batchId);
    
    @Modifying
    @Query("UPDATE NotificationCard c SET c.notifyState = 'PENDING', c.updatedAt = :now WHERE c.notifyState = 'SENDING' AND c.updatedAt < :staleBefore")
    int resetStaleSendingCards(@Param("staleBefore") OffsetDateTime staleBefore, @Param("now") OffsetDateTime now);
    
    @Modifying
    @Query("UPDATE NotificationCard c SET c.notifyState = 'SENDING', c.updatedAt = :now WHERE c.id IN :ids AND c.notifyState = 'PENDING'")
    int claimPendingCards(@Param("ids") List<Long> ids, @Param("now") OffsetDateTime now);

    long countByNotifyState(String notifyState);
}


