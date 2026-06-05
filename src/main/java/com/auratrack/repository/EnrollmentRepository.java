package com.auratrack.repository;
import com.auratrack.entity.Enrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = {"student", "schoolClass", "schoolClass.academicYear"})
    List<Enrollment> findBySchoolClassIdAndActiveTrue(Long classId);

    @EntityGraph(attributePaths = {"student", "schoolClass", "schoolClass.academicYear"})
    Optional<Enrollment> findFirstByStudentIdAndActiveTrue(Long studentId);

    boolean existsByStudentIdAndSchoolClassIdAndActiveTrue(Long studentId, Long classId);
}
