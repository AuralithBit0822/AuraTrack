package com.auratrack.controller;
import com.auratrack.dto.UserDto;
import com.auratrack.entity.*;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/super") @RequiredArgsConstructor
public class SuperAdminController {
    private final InstitutionService institutionService;
    private final UserService userService;
    private final DashboardService dashboardService;
    private final AuditService auditService;
    private final NotificationService notifService;
    private void common(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("stats", dashboardService.getSuperAdminStats());
        m.addAttribute("institutions", institutionService.findAll());
        return "super/dashboard";
    }
    @GetMapping("/institutions")
    public String institutions(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("institutions", institutionService.findAll());
        return "super/institutions";
    }
    @GetMapping("/institutions/new")
    public String newInstForm(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("institution", new Institution());
        return "super/institution-form";
    }
    @PostMapping("/institutions/new")
    public String createInst(@AuthenticationPrincipal UserPrincipal p, @ModelAttribute Institution inst, RedirectAttributes ra) {
        try { institutionService.create(inst, p.getId(), p.getFullName()); ra.addFlashAttribute("success","Institution created."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/super/institutions";
    }
    @GetMapping("/users")
    public String users(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("users", userService.getByRole(null, null, PageRequest.of(page, 20, Sort.by("fullName"))));
        return "super/users";
    }
    @GetMapping("/audit")
    public String audit(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("logs", auditService.getAll(PageRequest.of(page, 25)));
        return "super/audit";
    }
}
