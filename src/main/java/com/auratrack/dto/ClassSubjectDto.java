package com.auratrack.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ClassSubjectDto {
    private Long id;
    private Long classId;
    private String className;
    private String section;
    private String classDisplayName;
    private Long subjectId;
    private String subjectName;
    private String subjectCode;
    private Long teacherId;
    private String teacherName;
    private int minAttendancePct;
}
