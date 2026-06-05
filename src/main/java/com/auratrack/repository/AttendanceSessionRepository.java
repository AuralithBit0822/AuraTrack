package com.auratrack.repository;
import com.auratrack.entity.AttendanceSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    @Override
    @EntityGraph(attributePaths = {"classSubject", "classSubject.schoolClass", "classSubject.subject", "teacher"})
    Optional<AttendanceSession> findById(Long id);

    @EntityGraph(attributePaths = {"classSubject", "classSubject.schoolClass", "classSubject.subject", "teacher"})
    List<AttendanceSession> findByTeacherIdAndSessionDateOrderByStartTimeDesc(Long teacherId, LocalDate date);

    @EntityGraph(attributePaths = {"classSubject", "classSubject.schoolClass", "classSubject.subject", "teacher"})
    Page<AttendanceSession> findByTeacherIdOrderBySessionDateDesc(Long teacherId, Pageable p);

    @EntityGraph(attributePaths = {"classSubject", "classSubject.schoolClass", "classSubject.subject", "teacher"})
    List<AttendanceSession> findByClassSubjectIdOrderBySessionDateDesc(Long csId);
}
