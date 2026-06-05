package com.auratrack.dto;
import com.auratrack.entity.Role;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String rollNumber;
    private Role role;
    private Long institutionId;
    private String institutionName;
    private boolean active;
    private boolean mustChangePassword;
    private boolean notifyEmail;
    private boolean notifySms;
    private boolean notifyDashboard;
}
