package com.auratrack.repository;
import com.auratrack.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    List<AcademicYear> findByInstitutionId(Long institutionId);
    List<AcademicYear> findByInstitutionIdAndActiveTrue(Long institutionId);
}
