package com.auratrack.repository;
import com.auratrack.entity.Role;
import com.auratrack.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"institution"})
    Optional<User> findByEmail(String email);

    @Override
    @EntityGraph(attributePaths = {"institution"})
    Optional<User> findById(Long id);

    @EntityGraph(attributePaths = {"institution"})
    List<User> findByInstitutionIdAndRoleAndActiveTrue(Long instId, Role role);

    @EntityGraph(attributePaths = {"institution"})
    List<User> findByInstitutionIdAndRoleInAndActiveTrue(Long instId, List<Role> roles);

    @EntityGraph(attributePaths = {"institution"})
    Page<User> findByInstitutionIdAndRole(Long instId, Role role, Pageable p);

    @EntityGraph(attributePaths = {"institution"})
    Page<User> findByInstitutionId(Long instId, Pageable p);

    long countByInstitutionIdAndRole(Long instId, Role role);
    long countByInstitutionId(Long instId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role=:r AND u.active=true")
    long countByRoleActive(@Param("r") Role role);

    /** Find all parents who have this student in their children list */
    @Query("SELECT p FROM User p JOIN p.children c WHERE c.id = :studentId AND p.active = true")
    List<User> findParentsByStudentId(@Param("studentId") Long studentId);
}
