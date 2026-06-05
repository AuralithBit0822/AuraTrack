package com.auratrack.service;
import com.auratrack.dto.*;
import com.auratrack.entity.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class DashboardService {
    private final UserRepository userRepo;
    private final SchoolClassRepository classRepo;
    private final SubjectRepository subjectRepo;
    private final InstitutionRepository instRepo;
    private final LeaveRequestRepository leaveRepo;
    private final AttendanceService attendanceService;
    private final NotificationService notifService;
    private final ClassSubjectRepository csRepo;

    @Transactional(readOnly=true)
    public DashboardDto getSuperAdminStats() {
        return DashboardDto.builder()
            .totalInstitutions(instRepo.count())
            .totalStudents(userRepo.countByRoleActive(Role.STUDENT))
            .totalTeachers(userRepo.countByRoleActive(Role.TEACHER))
            .totalClasses(classRepo.count())
            .pendingLeaves(leaveRepo.countByStatus(LeaveStatus.PENDING))
            .build();
    }

    @Transactional(readOnly=true)
    public DashboardDto getAdminStats(Long instId) {
        return DashboardDto.builder()
            .totalStudents(userRepo.countByInstitutionIdAndRole(instId, Role.STUDENT))
            .totalTeachers(userRepo.countByInstitutionIdAndRole(instId, Role.TEACHER))
            .totalClasses(classRepo.countByInstitutionId(instId))
            .totalSubjects(subjectRepo.countByInstitutionId(instId))
            .pendingLeaves(leaveRepo.countByStatus(LeaveStatus.PENDING))
            .unreadCount(0)
            .build();
    }

    @Transactional(readOnly=true)
    public DashboardDto getStudentStats(Long studentId) {
        List<AttendanceSummaryDto> stats = attendanceService.getStudentSummary(studentId);
        double overall = stats.isEmpty() ? 0 : stats.stream().mapToDouble(AttendanceSummaryDto::getPercentage).average().orElse(0);
        long atRisk = stats.stream().filter(AttendanceSummaryDto::isBelowThreshold).count();
        return DashboardDto.builder()
            .subjectStats(stats).overallPct(Math.round(overall * 10.0) / 10.0)
            .atRisk(atRisk).unreadCount(notifService.countUnread(studentId)).build();
    }

    @Transactional(readOnly=true)
    public DashboardDto getTeacherStats(Long teacherId) {
        return DashboardDto.builder()
            .pendingLeaves(leaveRepo.countByStatus(LeaveStatus.PENDING))
            .unreadCount(notifService.countUnread(teacherId)).build();
    }

    @Transactional(readOnly=true)
    public DashboardDto getParentStats(Long parentId) {
        return DashboardDto.builder().unreadCount(notifService.countUnread(parentId)).build();
    }
}
