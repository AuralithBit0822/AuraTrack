package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity @Table(name="users", indexes={@Index(name="idx_email",columnList="email")})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="institution_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude private Institution institution;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    @Column(nullable=false) private String fullName;
    @Column(unique=true,nullable=false) private String email;
    @Column(nullable=false) private String password;
    private String phone;
    private String rollNumber;
    @Builder.Default private boolean active = true;
    @Builder.Default private boolean mustChangePassword = true;
    @Builder.Default private int failedAttempts = 0;
    private LocalDateTime lockedUntil;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    @Builder.Default private LocalDateTime updatedAt = LocalDateTime.now();
    @ManyToMany(fetch=FetchType.LAZY)
    @JoinTable(name="parent_student",
        joinColumns=@JoinColumn(name="parent_id"),
        inverseJoinColumns=@JoinColumn(name="student_id"))
    @ToString.Exclude @EqualsAndHashCode.Exclude @Builder.Default
    private List<User> children = new ArrayList<>();
    @Builder.Default private boolean notifyEmail = true;
    @Builder.Default private boolean notifySms = false;
    @Builder.Default private boolean notifyDashboard = true;
    @PreUpdate public void onUpdate() { this.updatedAt = LocalDateTime.now(); }
    public String getInitials() {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] p = fullName.trim().split("\\s+");
        if (p.length >= 2) return ("" + p[0].charAt(0) + p[p.length-1].charAt(0)).toUpperCase();
        return fullName.substring(0, Math.min(2, fullName.length())).toUpperCase();
    }
}
