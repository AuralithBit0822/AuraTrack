package com.auratrack.repository;
import com.auratrack.entity.LeaveRequest;
import com.auratrack.entity.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    @EntityGraph(attributePaths = {"student", "requestedBy", "approvedBy", "session"})
    List<LeaveRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "requestedBy", "approvedBy", "session"})
    Page<LeaveRequest> findByStatusOrderByCreatedAtDesc(LeaveStatus status, Pageable p);

    @EntityGraph(attributePaths = {"student", "requestedBy", "approvedBy", "session"})
    Page<LeaveRequest> findAllByOrderByCreatedAtDesc(Pageable p);

    long countByStatus(LeaveStatus status);
}
