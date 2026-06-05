package com.auratrack.dto;
import com.auratrack.entity.AttendanceStatus;
import com.auratrack.entity.LeaveStatus;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveDto {
    private Long id;
    private Long studentId;
    private String studentName;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String reason;
    private String evidenceFile;
    private LeaveStatus status;
    private String approverComment;
    private String approvedByName;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private boolean correctionRequest;
    private Long sessionId;
    private AttendanceStatus requestedStatus;
}
