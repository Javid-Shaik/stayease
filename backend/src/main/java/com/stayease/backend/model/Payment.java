package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment", indexes = {
        @Index(name = "idx_payment_tenant", columnList = "tenant_id")
})
@Data
public class Payment {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    private Double amount;
    private String currency;
    private String paymentMethod;
    private String providerRef;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime paidAt;

    @Lob
    private String meta;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Status { pending, success, failed, refunded }
}

