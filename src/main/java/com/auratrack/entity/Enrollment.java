package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="enrollments",indexes={@Index(name="idx_enr_student",columnList="student_id"),@Index(name="idx_enr_class",columnList="class_id")})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User student;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="class_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private SchoolClass schoolClass;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime enrolledAt = LocalDateTime.now();
    @Builder.Default private boolean active = true;
}
