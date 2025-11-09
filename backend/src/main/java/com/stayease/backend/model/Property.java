package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "propertie", indexes = {
        @Index(name = "idx_property_owner", columnList = "owner_id")
})
@Data
public class Property {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long propertyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonBackReference("user-properties")
    private User owner;

    private String name;
    private String address;
    private String city;
    private String state;
    private String postalCode;

    @Lob
    private String meta;

    private Boolean isActive = true;
    private Boolean isDeleted = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("property-floors")
    @ToString.Exclude
    private List<Floor> floors;
}

