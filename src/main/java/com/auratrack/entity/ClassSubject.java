package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="class_subjects") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ClassSubject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="class_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private SchoolClass schoolClass;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="subject_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private Subject subject;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="teacher_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude private User teacher;
    @Builder.Default private boolean active = true;
    public String getDisplayName() {
        return schoolClass.getDisplayName() + " - " + subject.getName();
    }
}
