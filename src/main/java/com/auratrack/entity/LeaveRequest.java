package com.auratrack.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity @Table(name="leave_requests") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User student;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="requested_by",nullable=false)
    @ToString.Exclude @EqualsAndHashCode.Exclude private User requestedBy;
    @Column(nullable=false) private LocalDate fromDate;
    @Column(nullable=false) private LocalDate toDate;
    @Column(nullable=false) private String reason;
    private String evidenceFile;
    @Enumerated(EnumType.STRING) @Builder.Default private LeaveStatus status = LeaveStatus.PENDING;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approved_by")
    @ToString.Exclude @EqualsAndHashCode.Exclude private User approvedBy;
    private LocalDateTime approvedAt;
    private String approverComment;
    @Column(nullable=false,updatable=false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    @Builder.Default private boolean correctionRequest = false;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="session_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude private AttendanceSession session;
    @Enumerated(EnumType.STRING) private AttendanceStatus requestedStatus;
}
