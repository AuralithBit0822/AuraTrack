package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="subjects") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Subject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="institution_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private Institution institution;
    @Column(nullable=false) private String name;
    private String code;
    @Builder.Default private Integer minAttendancePct = 75;
    @Builder.Default private boolean active = true;
}
