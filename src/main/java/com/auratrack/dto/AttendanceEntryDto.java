package com.auratrack.dto;
import com.auratrack.entity.AttendanceStatus;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor
public class AttendanceEntryDto {
    private Long studentId;
    private AttendanceStatus status;
    private String remarks;
}
