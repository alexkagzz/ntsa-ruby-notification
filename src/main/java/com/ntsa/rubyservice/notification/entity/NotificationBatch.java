package com.ntsa.rubyservice.notification.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.OffsetDateTime;

@Setter
@Getter
@Entity
@Table(name = "NTSA_NOTIF_BATCH", uniqueConstraints = {
        @UniqueConstraint(name = "UK_NOTIF_BATCH_EXTID", columnNames = {"BATCH_EXTERNAL_ID"})
})
public class NotificationBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "BATCH_EXTERNAL_ID", nullable = false, length = 100)
    private String batchExternalId;

    @Column(name = "STATE", nullable = false, length = 20)
    private String state; // PENDING, SENDING, DONE, FAILED

    @Column(name = "CREATED_AT", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

}


