package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user", indexes = {
        @Index(name = "idx_user_role", columnList = "role")
})
@Data
public class User {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
	private String username;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDate lastVisitAt;

    @Lob
    private String profile;

    private Boolean isActive = true;
    private Boolean isDeleted = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("user-properties")
    @ToString.Exclude
    private List<Property> properties;

    public enum Role {
        TENANT, OWNER, ADMIN, STAFF
    }
}
