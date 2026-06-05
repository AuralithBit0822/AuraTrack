package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="notifications") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="recipient_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User recipient;
    @Enumerated(EnumType.STRING) @Column(nullable=false) @Builder.Default
    private NotificationChannel channel = NotificationChannel.DASHBOARD;
    private String title;
    @Column(columnDefinition="TEXT") private String message;
    private String alertType;
    @Column(name = "read_flag", nullable = false)
    @Builder.Default private boolean read = false;
    private LocalDateTime deliveredAt;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
}
