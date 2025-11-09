package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "document", indexes = {
        @Index(name = "idx_document_property", columnList = "property_id"),
        @Index(name = "idx_document_tenant", columnList = "tenant_id")
})
@Data
public class Document {

    @Id
    @Column(name = "doc_id", length = 36)
    private String docId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    private String docType;
    private String fileUrl;

    @Lob
    private String meta;

    private LocalDateTime uploadedAt;
}

