package com.auratrack.controller;
import com.auratrack.dto.LeaveDto;
import com.auratrack.entity.AttendanceStatus;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import com.auratrack.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/student") @RequiredArgsConstructor
public class StudentController {
    private final AttendanceService attendanceService;
    private final LeaveService leaveService;
    private final DashboardService dashboardService;
    private final NotificationService notifService;
    private final FileStorageService fileStorage;
    private void common(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("stats", dashboardService.getStudentStats(p.getId()));
        return "student/dashboard";
    }
    @GetMapping("/attendance")
    public String attendance(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("summary", attendanceService.getStudentSummary(p.getId()));
        return "student/attendance";
    }
    @GetMapping("/leaves")
    public String leaves(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("leaves", leaveService.getForStudent(p.getId()));
        return "student/leaves";
    }
    @GetMapping("/leaves/new")
    public String leaveForm(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("dto", new LeaveDto());
        m.addAttribute("statuses", AttendanceStatus.values());
        return "student/leave-form";
    }
    @PostMapping("/leaves/submit")
    public String submitLeave(@AuthenticationPrincipal UserPrincipal p,
                              @ModelAttribute LeaveDto dto,
                              @RequestParam(required=false) MultipartFile evidence,
                              RedirectAttributes ra) {
        try {
            dto.setStudentId(p.getId());
            if (evidence != null && !evidence.isEmpty()) dto.setEvidenceFile(fileStorage.store(evidence, "leave-evidence"));
            leaveService.submit(dto, p.getId(), p.getFullName());
            ra.addFlashAttribute("success", "Leave application submitted successfully.");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/student/leaves";
    }
    @GetMapping("/notifications")
    public String notifs(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("allNotifs", notifService.getAll(p.getId(), PageRequest.of(page, 20)));
        return "student/notifications";
    }
}
