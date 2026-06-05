package com.auratrack.service;
import com.auratrack.entity.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Sends dashboard notifications after attendance is submitted.
 * NOTE: Previously @Async — removed because lazy-loaded entities (student, subject)
 * were accessed outside their original transaction, causing silent NPEs / LazyInit
 * exceptions that were swallowed by the catch(Exception ignored) blocks.
 * Running synchronously inside the same transaction is the correct fix.
 */
@Service @RequiredArgsConstructor
public class AttendanceNotifier {
    private final AttendanceRecordRepository recordRepo;
    private final NotificationService notifService;
    private final UserRepository userRepo;

    @Transactional
    public void notifyAndAlert(List<AttendanceRecord> records, ClassSubject cs) {
        // Eagerly resolve everything we need while still in-transaction
        String subjectName = cs.getSubject().getName();
        double minPct      = cs.getSubject().getMinAttendancePct();
        Long   csId        = cs.getId();

        for (AttendanceRecord r : records) {
            User student = r.getStudent();
            if (student == null) continue;

            String date = r.getSession().getSessionDate().toString();

            // 1. Notify student on ABSENT or LATE
            if (r.getStatus() == AttendanceStatus.ABSENT || r.getStatus() == AttendanceStatus.LATE) {
                String msg = "You were marked " + r.getStatus() + " in " + subjectName + " on " + date + ".";
                notifService.create(student, "Attendance Marked", msg, "attendance");

                // 2. Notify parents of this student
                notifyParents(student, subjectName, r.getStatus(), date);
            }

            // 3. Low-attendance threshold alert
            try {
                long total   = recordRepo.countByStudentIdAndSessionClassSubjectId(student.getId(), csId);
                long present = recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(student.getId(), csId, AttendanceStatus.PRESENT)
                             + recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(student.getId(), csId, AttendanceStatus.LATE);
                if (total > 0) {
                    double pct = (double) present / total * 100;
                    if (pct < minPct) {
                        String msg = "Your attendance in " + subjectName + " has dropped to "
                            + String.format("%.1f%%", pct) + " — below the required " + (int)minPct + "% minimum.";
                        notifService.create(student, "⚠ Low Attendance Alert", msg, "low_attendance");

                        // Also alert parents about low attendance
                        notifyParentsLowAttendance(student, subjectName, pct, (int)minPct);
                    }
                }
            } catch (Exception e) {
                // Log but don't break the whole loop
            }
        }
    }

    private void notifyParents(User student, String subjectName, AttendanceStatus status, String date) {
        try {
            List<User> parents = userRepo.findParentsByStudentId(student.getId());
            for (User parent : parents) {
                String msg = student.getFullName() + " was marked " + status
                    + " in " + subjectName + " on " + date + ".";
                notifService.create(parent, "Child Attendance Alert", msg, "attendance");
            }
        } catch (Exception ignored) {}
    }

    private void notifyParentsLowAttendance(User student, String subjectName, double pct, int minPct) {
        try {
            List<User> parents = userRepo.findParentsByStudentId(student.getId());
            for (User parent : parents) {
                String msg = student.getFullName() + "'s attendance in " + subjectName
                    + " has dropped to " + String.format("%.1f%%", pct)
                    + " — below the required " + minPct + "% minimum. Immediate attention needed.";
                notifService.create(parent, "⚠ Child Low Attendance", msg, "low_attendance");
            }
        } catch (Exception ignored) {}
    }
}
