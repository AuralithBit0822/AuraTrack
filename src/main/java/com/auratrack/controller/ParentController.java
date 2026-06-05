package com.auratrack.controller;
import com.auratrack.dto.LeaveDto;
import com.auratrack.dto.AttendanceSummaryDto;
import com.auratrack.entity.Enrollment;
import com.auratrack.entity.User;
import com.auratrack.repository.EnrollmentRepository;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import com.auratrack.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
@Controller @RequestMapping("/parent") @RequiredArgsConstructor
public class ParentController {
    private final AttendanceService attendanceService;
    private final LeaveService leaveService;
    private final DashboardService dashboardService;
    private final NotificationService notifService;
    private final UserService userService;
    private final ClassService classService;
    private final EnrollmentRepository enrollmentRepo;
    private final FileStorageService fileStorage;
    private void common(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }
    @GetMapping("/dashboard")
    @Transactional(readOnly=true)
    public String dashboard(@AuthenticationPrincipal UserPrincipal p,
                            @RequestParam(required=false) Long childId,
                            Model m) {
        common(m, p);
        m.addAttribute("stats", dashboardService.getParentStats(p.getId()));
        List<User> children = new ArrayList<>(userService.findById(p.getId()).getChildren());
        children.sort(Comparator.comparing(User::getFullName, Comparator.nullsLast(String::compareToIgnoreCase)));
        Optional<User> selected = children.stream()
            .filter(c -> childId != null && c.getId().equals(childId))
            .findFirst()
            .or(() -> children.stream().findFirst());

        m.addAttribute("children", children);
        m.addAttribute("selectedChild", selected.orElse(null));
        m.addAttribute("selectedClassLabel", "No active class");
        m.addAttribute("summary", List.of());
        m.addAttribute("recentRecords", List.of());
        m.addAttribute("leaves", List.of());
        m.addAttribute("teachers", List.of());
        m.addAttribute("overallPct", 0.0);
        m.addAttribute("totalSessions", 0L);
        m.addAttribute("attendedSessions", 0L);
        m.addAttribute("missedSessions", 0L);
        m.addAttribute("atRiskSubjects", 0L);

        if (selected.isPresent()) {
            User child = selected.get();
            List<AttendanceSummaryDto> summary = attendanceService.getStudentSummary(child.getId());
            long totalSessions = summary.stream().mapToLong(AttendanceSummaryDto::getTotalSessions).sum();
            long attendedSessions = summary.stream().mapToLong(AttendanceSummaryDto::getPresentCount).sum();
            long missedSessions = summary.stream().mapToLong(AttendanceSummaryDto::getAbsentCount).sum();
            double overallPct = totalSessions > 0 ? Math.round(((double) attendedSessions / totalSessions * 100) * 10.0) / 10.0 : 0;
            Optional<Enrollment> enrollment = enrollmentRepo.findFirstByStudentIdAndActiveTrue(child.getId());

            m.addAttribute("summary", summary);
            m.addAttribute("recentRecords", attendanceService.getRecentStudentRecords(child.getId()));
            m.addAttribute("leaves", leaveService.getForStudent(child.getId()));
            m.addAttribute("overallPct", overallPct);
            m.addAttribute("totalSessions", totalSessions);
            m.addAttribute("attendedSessions", attendedSessions);
            m.addAttribute("missedSessions", missedSessions);
            m.addAttribute("atRiskSubjects", summary.stream().filter(AttendanceSummaryDto::isBelowThreshold).count());
            enrollment.ifPresent(e -> {
                m.addAttribute("selectedClassLabel", e.getSchoolClass().getDisplayName());
                m.addAttribute("teachers", classService.getClassSubjects(e.getSchoolClass().getId()));
            });
        }
        return "parent/dashboard";
    }
    @GetMapping("/child/{childId}/attendance")
    public String childAttendance(@PathVariable Long childId, @AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("child", userService.findById(childId));
        m.addAttribute("summary", attendanceService.getStudentSummary(childId));
        return "parent/child-attendance";
    }
    @GetMapping("/leaves/new")
    @Transactional(readOnly=true)
    public String leaveForm(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("children", new ArrayList<>(userService.findById(p.getId()).getChildren()));
        m.addAttribute("dto", new LeaveDto());
        return "parent/leave-form";
    }
    @PostMapping("/leaves/submit")
    public String submitLeave(@AuthenticationPrincipal UserPrincipal p,
                              @ModelAttribute LeaveDto dto,
                              @RequestParam(required=false) MultipartFile evidence,
                              RedirectAttributes ra) {
        try {
            if (evidence != null && !evidence.isEmpty()) dto.setEvidenceFile(fileStorage.store(evidence, "leave-evidence"));
            leaveService.submit(dto, p.getId(), p.getFullName());
            ra.addFlashAttribute("success","Leave submitted successfully.");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/parent/dashboard";
    }
    @GetMapping("/notifications")
    public String notifs(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("allNotifs", notifService.getAll(p.getId(), PageRequest.of(page, 20)));
        return "parent/notifications";
    }
}
