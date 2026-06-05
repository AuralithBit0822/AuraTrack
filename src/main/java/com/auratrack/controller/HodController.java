package com.auratrack.controller;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;
@Controller @RequestMapping("/hod") @RequiredArgsConstructor
public class HodController {
    private final AttendanceService attendanceService;
    private final ClassService classService;
    private final DashboardService dashboardService;
    private final NotificationService notifService;
    private void common(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("stats", dashboardService.getAdminStats(p.getInstitutionId()));
        m.addAttribute("classes", classService.getClasses(p.getInstitutionId()));
        return "hod/dashboard";
    }
    @GetMapping("/analytics")
    public String analytics(@AuthenticationPrincipal UserPrincipal p,
                            @RequestParam(required=false) Long csId, Model m) {
        common(m, p);
        m.addAttribute("allCs", classService.getAllByInstitution(p.getInstitutionId()));
        if (csId != null) {
            m.addAttribute("summary", attendanceService.getClassSummary(csId));
            m.addAttribute("selectedCsId", csId);
            m.addAttribute("cs", classService.findCs(csId));
        }
        return "hod/analytics";
    }
    @GetMapping("/reports")
    public String reports(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("classes", classService.getClasses(p.getInstitutionId()));
        m.addAttribute("subjects", classService.getSubjects(p.getInstitutionId()));
        return "hod/reports";
    }
    @GetMapping("/notifications")
    public String notifs(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("allNotifs", notifService.getAll(p.getId(), PageRequest.of(page, 20)));
        return "hod/notifications";
    }
}
