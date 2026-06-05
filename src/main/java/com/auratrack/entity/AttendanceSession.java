package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
@Entity @Table(name="attendance_sessions",indexes={@Index(name="idx_sess_cs",columnList="class_subject_id"),@Index(name="idx_sess_date",columnList="session_date")})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="class_subject_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private ClassSubject classSubject;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="teacher_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User teacher;
    @Column(nullable=false) private LocalDate sessionDate;
    @Column(nullable=false) private LocalTime startTime;
    private Integer durationMin;
    private String period;
    private LocalDateTime submittedAt;
    @Builder.Default private boolean locked = false;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
}
