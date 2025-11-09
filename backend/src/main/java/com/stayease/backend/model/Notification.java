package com.stayease.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification", indexes = {
        @Index(name = "idx_notification_user", columnList = "user_id")
})
@Data
public class Notification {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notifId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String type;

    @Enumerated(EnumType.STRING)
    private Channel channel;

    @Lob
    private String message;

    @Lob
    private String payload;

    private Boolean isSent;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    public enum Channel { email, whatsapp, push }
}

