package com.auratrack.repository;
import com.auratrack.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByInstitutionIdAndActiveTrue(Long instId);
    long countByInstitutionId(Long instId);
}
