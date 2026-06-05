package com.auratrack.service;
import com.auratrack.dto.*;
import com.auratrack.entity.*;
import com.auratrack.exception.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRecordRepository recordRepo;
    private final ClassSubjectRepository csRepo;
    private final EnrollmentRepository enrollRepo;
    private final UserRepository userRepo;
    private final AuditService audit;
    private final AttendanceNotifier notifier;

    @Transactional
    public AttendanceSession createSession(Long csId, Long teacherId, LocalDate date, LocalTime time, Integer duration, String period) {
        ClassSubject cs = csRepo.findById(csId).orElseThrow(() -> new NotFoundException("ClassSubject", csId));
        User t = userRepo.findById(teacherId).orElseThrow(() -> new NotFoundException("Teacher", teacherId));
        return sessionRepo.save(AttendanceSession.builder()
            .classSubject(cs).teacher(t).sessionDate(date)
            .startTime(time != null ? time : LocalTime.now())
            .durationMin(duration != null ? duration : 60)
            .period(period).build());
    }

    @Transactional
    public AttendanceSession submit(Long sessionId, List<AttendanceEntryDto> entries, Long actorId, String actorName) {
        AttendanceSession session = sessionRepo.findById(sessionId).orElseThrow(() -> new NotFoundException("Session", sessionId));
        if (session.isLocked()) throw new BusinessException("Session is already locked");
        Map<Long, AttendanceEntryDto> map = entries.stream().collect(Collectors.toMap(AttendanceEntryDto::getStudentId, e -> e));
        List<User> students = enrollRepo.findBySchoolClassIdAndActiveTrue(session.getClassSubject().getSchoolClass().getId())
            .stream().map(Enrollment::getStudent).collect(Collectors.toList());
        List<AttendanceRecord> saved = new ArrayList<>();
        for (User st : students) {
            AttendanceEntryDto e = map.get(st.getId());
            AttendanceStatus status = e != null ? e.getStatus() : AttendanceStatus.PRESENT;
            String remarks = e != null ? e.getRemarks() : null;
            AttendanceRecord rec = recordRepo.findBySessionIdAndStudentId(sessionId, st.getId())
                .map(r -> { r.setStatus(status); r.setRemarks(remarks); return r; })
                .orElseGet(() -> AttendanceRecord.builder().session(session).student(st).status(status).remarks(remarks).build());
            saved.add(recordRepo.save(rec));
        }
        session.setSubmittedAt(java.time.LocalDateTime.now()); session.setLocked(true);
        AttendanceSession result = sessionRepo.save(session);
        audit.log(actorId, actorName, "Session", sessionId, "SUBMIT", "open", "locked", "Attendance submitted");
        notifier.notifyAndAlert(saved, session.getClassSubject());
        return result;
    }

    @Transactional(readOnly=true)
    public List<AttendanceSummaryDto> getStudentSummary(Long studentId) {
        return csRepo.findAll().stream()
            .filter(cs -> enrollRepo.existsByStudentIdAndSchoolClassIdAndActiveTrue(studentId, cs.getSchoolClass().getId()))
            .map(cs -> buildSummary(studentId, null, cs))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public List<AttendanceSummaryDto> getClassSummary(Long csId) {
        ClassSubject cs = csRepo.findById(csId).orElseThrow(() -> new NotFoundException("ClassSubject", csId));
        return recordRepo.summarizeByClassSubject(csId).stream().map(row -> {
            Long sid = (Long) row[0]; long total = ((Number)row[1]).longValue(); long present = ((Number)row[2]).longValue();
            User s = userRepo.findById(sid).orElse(null);
            double pct = total > 0 ? (double) present / total * 100 : 0;
            return AttendanceSummaryDto.builder().studentId(sid).studentName(s != null ? s.getFullName() : "?")
                .totalSessions(total).presentCount(present).absentCount(total - present)
                .percentage(Math.round(pct * 10.0) / 10.0).minThreshold(cs.getSubject().getMinAttendancePct())
                .belowThreshold(pct < cs.getSubject().getMinAttendancePct()).build();
        }).collect(Collectors.toList());
    }

    private AttendanceSummaryDto buildSummary(Long studentId, String studentName, ClassSubject cs) {
        long total = recordRepo.countByStudentIdAndSessionClassSubjectId(studentId, cs.getId());
        long present = recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(studentId, cs.getId(), AttendanceStatus.PRESENT)
            + recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(studentId, cs.getId(), AttendanceStatus.LATE);
        long absent = recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(studentId, cs.getId(), AttendanceStatus.ABSENT);
        long late = recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(studentId, cs.getId(), AttendanceStatus.LATE);
        long leave = recordRepo.countByStudentIdAndSessionClassSubjectIdAndStatus(studentId, cs.getId(), AttendanceStatus.ON_LEAVE);
        double pct = total > 0 ? (double) present / total * 100 : 0;
        int thresh = cs.getSubject().getMinAttendancePct();
        return AttendanceSummaryDto.builder().studentId(studentId).studentName(studentName)
            .subjectId(cs.getSubject().getId()).subjectName(cs.getSubject().getName())
            .totalSessions(total).presentCount(present).absentCount(absent).lateCount(late).leaveCount(leave)
            .percentage(Math.round(pct * 10.0) / 10.0).minThreshold(thresh).belowThreshold(pct < thresh).build();
    }

    @Transactional(readOnly=true) public List<AttendanceRecord> getSessionRecords(Long sessionId) { return recordRepo.findBySessionId(sessionId); }
    @Transactional(readOnly=true) public List<AttendanceRecord> getRecentStudentRecords(Long studentId) { return recordRepo.findTop10ByStudentIdOrderBySessionSessionDateDescSessionStartTimeDesc(studentId); }
    @Transactional(readOnly=true) public AttendanceSession findSession(Long id) { return sessionRepo.findById(id).orElseThrow(() -> new NotFoundException("Session", id)); }
    @Transactional(readOnly=true)
    public List<AttendanceSession> getTeacherSessions(Long teacherId, LocalDate date) {
        if (date != null) return sessionRepo.findByTeacherIdAndSessionDateOrderByStartTimeDesc(teacherId, date);
        return sessionRepo.findByTeacherIdOrderBySessionDateDesc(teacherId, PageRequest.of(0, 30)).getContent();
    }
}
