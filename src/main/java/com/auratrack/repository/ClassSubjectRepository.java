package com.auratrack.repository;
import com.auratrack.entity.ClassSubject;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface ClassSubjectRepository extends JpaRepository<ClassSubject, Long> {
    @Override
    @EntityGraph(attributePaths = {"schoolClass", "schoolClass.academicYear", "subject", "teacher"})
    Optional<ClassSubject> findById(Long id);

    @EntityGraph(attributePaths = {"schoolClass", "schoolClass.academicYear", "subject", "teacher"})
    List<ClassSubject> findBySchoolClassId(Long classId);

    @EntityGraph(attributePaths = {"schoolClass", "schoolClass.academicYear", "subject", "teacher"})
    List<ClassSubject> findByTeacherIdAndActiveTrue(Long teacherId);

    @EntityGraph(attributePaths = {"schoolClass", "schoolClass.academicYear", "subject", "teacher"})
    Optional<ClassSubject> findBySchoolClassIdAndSubjectId(Long classId, Long subjectId);

    @EntityGraph(attributePaths = {"schoolClass", "schoolClass.academicYear", "subject", "teacher"})
    @Query("SELECT cs FROM ClassSubject cs WHERE cs.schoolClass.institution.id=:iid AND cs.active=true")
    List<ClassSubject> findAllByInstitution(@Param("iid") Long instId);
}
