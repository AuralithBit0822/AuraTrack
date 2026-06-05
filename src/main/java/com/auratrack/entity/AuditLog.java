package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name="audit_logs") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long actorId;
    private String actorName;
    @Column(nullable=false) private String entityType;
    @Column(nullable=false) private Long entityId;
    private String action;
    @Column(columnDefinition="TEXT") private String oldValue;
    @Column(columnDefinition="TEXT") private String newValue;
    private String reason;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime timestamp = LocalDateTime.now();
}
