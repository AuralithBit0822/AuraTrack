package com.auratrack.controller;
import com.auratrack.security.UserPrincipal;
import com.auratrack.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class ApiController {
    private final ReportService reportService;
    private final NotificationService notifService;

    @GetMapping("/reports/excel")
    public ResponseEntity<byte[]> excel(@AuthenticationPrincipal UserPrincipal p,
                                        @RequestParam(required=false) Long classId,
                                        @RequestParam(required=false) Long subjectId,
                                        @RequestParam(required=false) String from,
                                        @RequestParam(required=false) String to) {
        try {
            LocalDate f = from != null ? LocalDate.parse(from) : LocalDate.now().minusMonths(6);
            LocalDate t = to != null ? LocalDate.parse(to) : LocalDate.now();
            byte[] data = reportService.generateExcel(classId, subjectId, f, t);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) { return ResponseEntity.internalServerError().build(); }
    }

    @PostMapping("/notifications/mark-read")
    public ResponseEntity<Void> markRead(@AuthenticationPrincipal UserPrincipal p) {
        notifService.markAllRead(p.getId()); return ResponseEntity.ok().build();
    }
}
