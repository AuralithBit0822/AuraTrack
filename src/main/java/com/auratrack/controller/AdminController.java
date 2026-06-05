package com.auratrack.controller;
import com.auratrack.dto.*;
import com.auratrack.entity.*;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import com.auratrack.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
@Controller @RequestMapping("/admin") @RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final InstitutionService institutionService;
    private final ClassService classService;
    private final LeaveService leaveService;
    private final DashboardService dashboardService;
    private final AuditService auditService;
    private final NotificationService notifService;
    private final ReportService reportService;

    private void addCommon(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("stats", dashboardService.getAdminStats(p.getInstitutionId()));
        m.addAttribute("classes", classService.getClasses(p.getInstitutionId()));
        m.addAttribute("pendingLeaves", leaveService.getPending(PageRequest.of(0,5)));
        return "admin/dashboard";
    }

    // ── Users ──
    @GetMapping("/users")
    public String users(@AuthenticationPrincipal UserPrincipal p,
                        @RequestParam(defaultValue="STUDENT") String role,
                        @RequestParam(defaultValue="0") int page, Model m) {
        addCommon(m, p);
        m.addAttribute("users", userService.getByRole(p.getInstitutionId(), Role.valueOf(role), PageRequest.of(page,15,Sort.by("fullName"))));
        m.addAttribute("selectedRole", role);
        m.addAttribute("roleList", new String[]{"STUDENT","TEACHER","HOD","PARENT","ADMIN"});
        return "admin/users";
    }
    @GetMapping("/users/new")
    public String newUserForm(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("dto", new UserDto());
        m.addAttribute("roleList", new String[]{"STUDENT","TEACHER","HOD","PARENT","ADMIN"});
        return "admin/user-form";
    }
    @PostMapping("/users/new")
    public String createUser(@AuthenticationPrincipal UserPrincipal p, @ModelAttribute("dto") UserDto dto, RedirectAttributes ra) {
        try {
            dto.setInstitutionId(p.getInstitutionId());
            userService.createUser(dto, p.getId(), p.getFullName());
            ra.addFlashAttribute("success", "User created! Credentials sent (check logs for simulated email/SMS).");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/users";
    }
    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("dto", userService.toDto(userService.findById(id)));
        m.addAttribute("editId", id);
        m.addAttribute("roleList", new String[]{"STUDENT","TEACHER","HOD","PARENT","ADMIN"});
        return "admin/user-form";
    }
    @PostMapping("/users/{id}/edit")
    public String updateUser(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, @ModelAttribute UserDto dto, RedirectAttributes ra) {
        try { userService.updateUser(id, dto, p.getId(), p.getFullName()); ra.addFlashAttribute("success","User updated."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/users";
    }
    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, RedirectAttributes ra) {
        userService.toggleActive(id, p.getId(), p.getFullName()); ra.addFlashAttribute("success","Status updated.");
        return "redirect:/admin/users";
    }
    @PostMapping("/users/{id}/reset-password")
    public String resetPass(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, RedirectAttributes ra) {
        userService.resetPassword(id, p.getId(), p.getFullName());
        ra.addFlashAttribute("success","Password reset. Credentials sent (check logs).");
        return "redirect:/admin/users";
    }
    @GetMapping("/users/export")
    public ResponseEntity<byte[]> exportUsers(@AuthenticationPrincipal UserPrincipal p,
                                              @RequestParam(required=false) Role role) {
        try {
            List<Role> roles = role != null ? List.of(role) : List.of(Role.STUDENT, Role.TEACHER, Role.PARENT);
            byte[] data = reportService.generateInstitutionUsersExcel(p.getInstitutionId(), roles);
            String suffix = role != null ? role.name().toLowerCase() : "students-teachers-parents";
            return excel(data, "auratrack-" + suffix + ".xlsx");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ── Classes ──
    @GetMapping("/classes")
    public String classes(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("classes", classService.getClasses(p.getInstitutionId()));
        m.addAttribute("years", institutionService.getYears(p.getInstitutionId()));
        return "admin/classes";
    }
    @PostMapping("/classes/new")
    public String newClass(@AuthenticationPrincipal UserPrincipal p,
                           @RequestParam String name, @RequestParam(required=false) String section,
                           @RequestParam(required=false) String room, @RequestParam Long academicYearId, RedirectAttributes ra) {
        try { classService.createClass(p.getInstitutionId(), academicYearId, name, section, room); ra.addFlashAttribute("success","Class created."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/classes";
    }
    @GetMapping("/classes/{id}")
    public String classDetail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("schoolClass", classService.findClass(id));
        m.addAttribute("subjects", classService.getClassSubjects(id));
        m.addAttribute("students", classService.getStudentsInClass(id));
        m.addAttribute("allSubjects", classService.getSubjects(p.getInstitutionId()));
        m.addAttribute("allTeachers", userService.listByRole(p.getInstitutionId(), Role.TEACHER));
        m.addAttribute("allStudents", userService.listByRole(p.getInstitutionId(), Role.STUDENT));
        return "admin/class-detail";
    }
    @PostMapping("/classes/{id}/assign-teacher")
    public String assignTeacher(@PathVariable Long id, @RequestParam Long subjectId, @RequestParam Long teacherId, RedirectAttributes ra) {
        try { classService.assignTeacher(id, subjectId, teacherId); ra.addFlashAttribute("success","Teacher assigned."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/classes/" + id;
    }
    @PostMapping("/classes/{id}/enroll")
    public String enroll(@PathVariable Long id, @RequestParam Long studentId, RedirectAttributes ra) {
        try { classService.enroll(studentId, id); ra.addFlashAttribute("success","Student enrolled."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/classes/" + id;
    }

    // ── Subjects ──
    @GetMapping("/subjects")
    public String subjects(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("subjects", classService.getSubjects(p.getInstitutionId()));
        return "admin/subjects";
    }
    @PostMapping("/subjects/new")
    public String newSubject(@AuthenticationPrincipal UserPrincipal p,
                             @RequestParam String name, @RequestParam(required=false) String code,
                             @RequestParam(defaultValue="75") int minPct, RedirectAttributes ra) {
        try { classService.createSubject(p.getInstitutionId(), name, code, minPct); ra.addFlashAttribute("success","Subject created."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/subjects";
    }

    // ── Institution ──
    @GetMapping("/institution")
    public String institution(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("institution", institutionService.findById(p.getInstitutionId()));
        m.addAttribute("years", institutionService.getYears(p.getInstitutionId()));
        return "admin/institution";
    }
    @PostMapping("/institution/update")
    public String updateInst(@AuthenticationPrincipal UserPrincipal p, @ModelAttribute Institution inst, RedirectAttributes ra) {
        try { institutionService.update(p.getInstitutionId(), inst, p.getId(), p.getFullName()); ra.addFlashAttribute("success","Institution updated."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/institution";
    }
    @PostMapping("/institution/year")
    public String newYear(@AuthenticationPrincipal UserPrincipal p, @ModelAttribute AcademicYear ay, RedirectAttributes ra) {
        try { institutionService.createYear(p.getInstitutionId(), ay); ra.addFlashAttribute("success","Academic year added."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/institution";
    }

    // ── Leaves ──
    @GetMapping("/leaves")
    public String leaves(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        addCommon(m, p);
        m.addAttribute("leaves", leaveService.getAll(PageRequest.of(page, 15)));
        return "admin/leaves";
    }
    @PostMapping("/leaves/{id}/process")
    public String processLeave(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p,
                               @RequestParam boolean approve, @RequestParam(required=false) String comment, RedirectAttributes ra) {
        try { leaveService.process(id, approve, comment, p.getId(), p.getFullName()); ra.addFlashAttribute("success", approve ? "Approved." : "Rejected."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/leaves";
    }

    // ── Reports ──
    @GetMapping("/reports")
    public String reports(@AuthenticationPrincipal UserPrincipal p, Model m) {
        addCommon(m, p);
        m.addAttribute("classes", classService.getClasses(p.getInstitutionId()));
        m.addAttribute("subjects", classService.getSubjects(p.getInstitutionId()));
        return "admin/reports";
    }

    // ── Audit ──
    @GetMapping("/audit")
    public String audit(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        addCommon(m, p);
        m.addAttribute("logs", auditService.getAll(PageRequest.of(page, 20)));
        return "admin/audit";
    }

    // ── Notifications ──
    @GetMapping("/notifications")
    public String notifs(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        addCommon(m, p);
        m.addAttribute("allNotifs", notifService.getAll(p.getId(), PageRequest.of(page, 20)));
        return "admin/notifications";
    }

    private ResponseEntity<byte[]> excel(byte[] data, String filename) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }
}
