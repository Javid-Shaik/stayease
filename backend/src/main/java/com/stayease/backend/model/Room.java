package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "room")
@Data
public class Room {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roomId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "floor_id", nullable = false)
    @JsonBackReference("floor-rooms")
    private Floor floor;

    private String roomCode;

    @Enumerated(EnumType.STRING)
    private SharingType sharingType = SharingType.SINGLE;

    private Integer maxCapacity;
    private Double rentBase;

    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    @Lob
    private String meta;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("room-beds")
    @ToString.Exclude
    private List<Bed> beds;

    public enum SharingType { SINGLE, DOUBLE, TRIPLE, QUAD }
    public enum Status { AVAILABLE, OCCUPIED, MAINTAINENCE }
}
