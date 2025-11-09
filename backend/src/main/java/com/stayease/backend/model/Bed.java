package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonBackReference;
import java.time.LocalDateTime;

@Entity
@Table(name = "bed")
@Data
public class Bed {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bedId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    @JsonBackReference("room-beds")
    private Room room;

    private String bedCode;
    private Boolean isAvailable = true;

    @Column(name = "current_tenant_id")
    private String currentTenantId;

    @Lob
    private String meta;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
