package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="classes") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SchoolClass {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="institution_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private Institution institution;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="academic_year_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private AcademicYear academicYear;
    @Column(nullable=false) private String name;
    private String section;
    private String room;
    @Builder.Default private boolean active = true;
    public String getDisplayName() {
        String base = name == null ? "" : name.trim().replaceFirst("(?i)^(grade|class)\\s+", "");
        if (section == null || section.isBlank()) return base;
        return base + "(" + section.trim().toUpperCase() + ")";
    }
}
