package com.auratrack.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceSummaryDto {
    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private long totalSessions;
    private long presentCount;
    private long absentCount;
    private long lateCount;
    private long leaveCount;
    private double percentage;
    private int minThreshold;
    private boolean belowThreshold;
}
