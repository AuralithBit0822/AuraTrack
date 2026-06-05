package com.auratrack.repository;
import com.auratrack.entity.AttendanceRecord;
import com.auratrack.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    @EntityGraph(attributePaths = {"student", "session", "session.classSubject", "session.classSubject.schoolClass", "session.classSubject.subject"})
    List<AttendanceRecord> findBySessionId(Long sessionId);

    @EntityGraph(attributePaths = {"student", "session", "session.classSubject", "session.classSubject.schoolClass", "session.classSubject.subject", "session.teacher"})
    List<AttendanceRecord> findTop10ByStudentIdOrderBySessionSessionDateDescSessionStartTimeDesc(Long studentId);

    List<AttendanceRecord> findByStudentIdAndSessionClassSubjectId(Long studentId, Long csId);
    long countByStudentIdAndSessionClassSubjectId(Long studentId, Long csId);
    long countByStudentIdAndSessionClassSubjectIdAndStatus(Long studentId, Long csId, AttendanceStatus status);

    Optional<AttendanceRecord> findBySessionIdAndStudentId(Long sessionId, Long studentId);

    @Query("SELECT ar.student.id, COUNT(ar), SUM(CASE WHEN ar.status IN (com.auratrack.entity.AttendanceStatus.PRESENT, com.auratrack.entity.AttendanceStatus.LATE) THEN 1 ELSE 0 END) FROM AttendanceRecord ar WHERE ar.session.classSubject.id=:csId GROUP BY ar.student.id")
    List<Object[]> summarizeByClassSubject(@Param("csId") Long csId);

    @Query("SELECT ar.session.classSubject.id, COUNT(ar), SUM(CASE WHEN ar.status IN (com.auratrack.entity.AttendanceStatus.PRESENT, com.auratrack.entity.AttendanceStatus.LATE) THEN 1 ELSE 0 END) FROM AttendanceRecord ar WHERE ar.student.id=:sid GROUP BY ar.session.classSubject.id")
    List<Object[]> summarizeByStudent(@Param("sid") Long studentId);
}
