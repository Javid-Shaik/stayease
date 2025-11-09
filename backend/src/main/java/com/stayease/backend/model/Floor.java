package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "floor")
@Data
public class Floor {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long floorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    @JsonBackReference("property-floors")
    private Property property;

    private String floorNumber;
    private String name;

    @Lob
    private String meta;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "floor", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("floor-rooms")
    @ToString.Exclude
    private List<Room> rooms;
}

