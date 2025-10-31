package com.ntsa.rubyservice.notification.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.OffsetDateTime;

@Setter
@Getter
@Entity
@Table(name = "NTSA_OUTBOX")
public class OutboxEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "BATCH_EXTERNAL_ID", nullable = false, length = 100)
    private String batchExternalId;

    @Column(name = "PRODUCED_AT", nullable = false)
    private OffsetDateTime producedAt;

    @Column(name = "PROCESSED_AT")
    private OffsetDateTime processedAt;

}


