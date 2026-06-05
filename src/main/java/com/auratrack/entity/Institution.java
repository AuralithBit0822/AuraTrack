package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="institutions") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Institution {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    private String type; // school,college,university
    private String country;
    private String timezone;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String website;
    @Builder.Default private Integer minAttendancePct = 75;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    @Builder.Default private boolean active = true;
}
