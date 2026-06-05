package com.auratrack.dto;
import lombok.*;
import java.util.List;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardDto {
    // Admin / HOD / Super
    private long totalInstitutions;
    private long totalStudents;
    private long totalTeachers;
    private long totalClasses;
    private long totalSubjects;
    private long pendingLeaves;
    // Student
    private List<AttendanceSummaryDto> subjectStats;
    private double overallPct;
    private long atRisk;
    // Common
    private long unreadCount;
}
