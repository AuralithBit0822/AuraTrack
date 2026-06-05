package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="attendance_records",indexes={@Index(name="idx_rec_sess",columnList="session_id"),@Index(name="idx_rec_student",columnList="student_id")})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="session_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private AttendanceSession session;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User student;
    @Enumerated(EnumType.STRING) @Column(nullable=false) @Builder.Default
    private AttendanceStatus status = AttendanceStatus.PRESENT;
    @Column(length=200) private String remarks;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
    @PreUpdate public void onUpdate() { updatedAt = LocalDateTime.now(); }
}
