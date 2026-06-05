package com.auratrack.controller;
import com.auratrack.dto.*;
import com.auratrack.entity.*;
import com.auratrack.exception.BusinessException;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
@Controller @RequestMapping("/teacher") @RequiredArgsConstructor
public class TeacherController {
    private final AttendanceService attendanceService;
    private final ClassService classService;
    private final LeaveService leaveService;
    private final DashboardService dashboardService;
    private final NotificationService notifService;
    private final UserService userService;
    private final ReportService reportService;
    private void common(Model m, UserPrincipal p) {
        m.addAttribute("principal", p);
        m.addAttribute("unread", notifService.countUnread(p.getId()));
        m.addAttribute("recentNotifs", notifService.getUnread(p.getId()));
    }
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("stats", dashboardService.getTeacherStats(p.getId()));
        m.addAttribute("assignments", classService.getTeacherAssignments(p.getId()));
        m.addAttribute("recentSessions", attendanceService.getTeacherSessions(p.getId(), null));
        return "teacher/dashboard";
    }
    @GetMapping("/mark-attendance")
    public String markForm(@AuthenticationPrincipal UserPrincipal p,
                           @RequestParam(required=false) Long csId,
                           @RequestParam(required=false) String date, Model m) {
        common(m, p);
        m.addAttribute("assignments", classService.getTeacherAssignments(p.getId()));
        if (csId != null) {
            ClassSubject cs = classService.findCs(csId);
            m.addAttribute("selectedCsId", csId);
            m.addAttribute("selectedCs", cs);
            m.addAttribute("students", classService.getStudentsInClass(cs.getSchoolClass().getId()));
            m.addAttribute("sessionDate", date != null ? date : LocalDate.now().toString());
            m.addAttribute("statuses", AttendanceStatus.values());
        }
        return "teacher/mark-attendance";
    }
    @PostMapping("/mark-attendance/submit")
    public String submitAttendance(@AuthenticationPrincipal UserPrincipal p,
                                   @RequestParam Long csId,
                                   @RequestParam String sessionDate,
                                   @RequestParam String startTime,
                                   @RequestParam(defaultValue="60") int duration,
                                   @RequestParam(required=false) String period,
                                   @RequestParam List<Long> studentIds,
                                   @RequestParam Map<String,String> all,
                                   RedirectAttributes ra) {
        try {
            AttendanceSession session = attendanceService.createSession(
                csId, p.getId(), LocalDate.parse(sessionDate), LocalTime.parse(startTime), duration, period);
            List<AttendanceEntryDto> entries = studentIds.stream().map(sid -> {
                String status = all.getOrDefault("status_" + sid, "PRESENT");
                String remarks = all.get("remarks_" + sid);
                return new AttendanceEntryDto(sid, AttendanceStatus.valueOf(status), remarks);
            }).toList();
            attendanceService.submit(session.getId(), entries, p.getId(), p.getFullName());
            ra.addFlashAttribute("success", "Attendance submitted and locked successfully!");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/teacher/sessions";
    }
    @GetMapping("/sessions")
    public String sessions(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("sessions", attendanceService.getTeacherSessions(p.getId(), null));
        return "teacher/sessions";
    }
    @GetMapping("/sessions/{id}")
    public String sessionDetail(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("session", attendanceService.findSession(id));
        m.addAttribute("records", attendanceService.getSessionRecords(id));
        return "teacher/session-detail";
    }
    @GetMapping("/class-summary/{csId}")
    public String classSummary(@PathVariable Long csId, @AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("summary", attendanceService.getClassSummary(csId));
        m.addAttribute("cs", classService.findCs(csId));
        return "teacher/class-summary";
    }
    @GetMapping("/my-classes")
    @Transactional(readOnly=true)
    public String myClasses(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("assignments", classService.getTeacherAssignments(p.getId()));
        return "teacher/my-classes";
    }
    @GetMapping("/students/new")
    public String newStudent(@AuthenticationPrincipal UserPrincipal p, Model m) {
        common(m, p);
        m.addAttribute("dto", UserDto.builder().role(Role.STUDENT).notifyEmail(true).notifyDashboard(true).build());
        m.addAttribute("classes", classService.getTeacherClasses(p.getId()));
        return "teacher/student-form";
    }
    @PostMapping("/students/new")
    public String createStudent(@AuthenticationPrincipal UserPrincipal p,
                                @ModelAttribute("dto") UserDto dto,
                                @RequestParam Long classId,
                                RedirectAttributes ra) {
        try {
            if (!classService.teacherHasClass(p.getId(), classId)) {
                throw new BusinessException("You can only add students to your assigned classes.");
            }
            dto.setRole(Role.STUDENT);
            dto.setInstitutionId(p.getInstitutionId());
            dto.setNotifyEmail(true);
            dto.setNotifyDashboard(true);
            User saved = userService.createUser(dto, p.getId(), p.getFullName());
            classService.enroll(saved.getId(), classId);
            ra.addFlashAttribute("success", "Student created and enrolled successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/teacher/students/new";
        }
        return "redirect:/teacher/my-classes";
    }
    @GetMapping("/students/export")
    public ResponseEntity<byte[]> exportStudents(@AuthenticationPrincipal UserPrincipal p) {
        try {
            byte[] data = reportService.generateTeacherRosterExcel(classService.getTeacherEnrollments(p.getId()));
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=teacher-student-roster.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @GetMapping("/corrections")
    public String corrections(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("leaves", leaveService.getPending(PageRequest.of(page, 15)));
        return "teacher/corrections";
    }
    @PostMapping("/corrections/{id}/process")
    public String processCorrection(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal p,
                                    @RequestParam boolean approve, @RequestParam(required=false) String comment, RedirectAttributes ra) {
        try { leaveService.process(id, approve, comment, p.getId(), p.getFullName()); ra.addFlashAttribute("success","Processed."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/teacher/corrections";
    }
    @GetMapping("/analytics")
    public String analytics(@AuthenticationPrincipal UserPrincipal p,
                            @RequestParam(required=false) Long csId, Model m) {
        common(m, p);
        m.addAttribute("assignments", classService.getTeacherAssignments(p.getId()));
        if (csId != null) {
            m.addAttribute("summary", attendanceService.getClassSummary(csId));
            m.addAttribute("selectedCsId", csId);
            m.addAttribute("cs", classService.findCs(csId));
        }
        return "teacher/analytics";
    }
    @GetMapping("/notifications")
    public String notifs(@AuthenticationPrincipal UserPrincipal p, @RequestParam(defaultValue="0") int page, Model m) {
        common(m, p);
        m.addAttribute("allNotifs", notifService.getAll(p.getId(), PageRequest.of(page, 20)));
        return "teacher/notifications";
    }
}
