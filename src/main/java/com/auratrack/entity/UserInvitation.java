package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="user_invitations") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserInvitation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User user;
    @Column(nullable=false) private String temporaryPassword;
    @Builder.Default private boolean used = false;
    private LocalDateTime usedAt;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
}
