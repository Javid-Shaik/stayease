package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tenant", indexes = {
        @Index(name = "idx_tenant_property", columnList = "property_id")
})
@Data
public class Tenant {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bed_id", nullable = false)
    private Bed bed;

    private String qrRefId;

    private LocalDate joinDate;
    private LocalDate leaseStart;
    private LocalDate leaseEnd;

    private Double monthlyRent;
    private Double securityDeposit;

    private Boolean depositPaid;
    private Boolean isActive;

    @Lob
    private String profileData;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

