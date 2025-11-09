package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoice", indexes = {
        @Index(name = "idx_invoice_tenant", columnList = "tenant_id")
})
@Data
public class Invoice {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long invoiceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    private Double amount;
    private LocalDate dueDate;
    private LocalDate issuedDate;

    @Enumerated(EnumType.STRING)
    private Status status;

    private String pdfUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Status { issued, paid, overdue, cancelled }
}

