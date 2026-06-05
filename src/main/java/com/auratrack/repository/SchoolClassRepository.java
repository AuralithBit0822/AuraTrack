package com.auratrack.repository;
import com.auratrack.entity.SchoolClass;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {
    @Override
    @EntityGraph(attributePaths = {"institution", "academicYear"})
    Optional<SchoolClass> findById(Long id);

    @EntityGraph(attributePaths = {"institution", "academicYear"})
    List<SchoolClass> findByInstitutionIdAndActiveTrue(Long instId);

    @EntityGraph(attributePaths = {"institution", "academicYear"})
    List<SchoolClass> findByInstitutionId(Long instId);

    long countByInstitutionId(Long instId);
}
