package com.ntsa.rubyservice.notification.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.OffsetDateTime;

@Setter
@Getter
@Entity
@Table(name = "NTSA_NOTIF_CARD", uniqueConstraints = {
        @UniqueConstraint(name = "UK_NOTIF_CARD_BATCH_ORDER", columnNames = {"NOTIF_BATCH_ID", "ORDER_ID"})
})
public class NotificationCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NOTIF_BATCH_ID", nullable = false)
    private NotificationBatch notificationBatch;

    @Column(name = "ORDER_ID", nullable = false, length = 100)
    private String orderId;

    @Column(name = "STATUS", length = 50)
    private String status;

    @Column(name = "CSN", length = 100)
    private String csn;

    @Column(name = "CBN", length = 100)
    private String cbn;

    @Column(name = "MESSAGE", length = 1000)
    private String message;

    @Column(name = "NOTIFY_STATE", nullable = false, length = 20)
    private String notifyState; // PENDING, SENDING, SENT, FAILED

    @Column(name = "ATTEMPT_COUNT", nullable = false)
    private int attemptCount;

    @Column(name = "LAST_ERROR", length = 2000)
    private String lastError;

    @Column(name = "CREATED_AT", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

}


