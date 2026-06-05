package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Table(name="academic_years") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AcademicYear {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="institution_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private Institution institution;
    @Column(nullable=false) private String label;
    private LocalDate startDate;
    private LocalDate endDate;
    @Builder.Default private boolean active = true;
}
