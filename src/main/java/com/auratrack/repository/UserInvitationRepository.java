package com.auratrack.repository;
import com.auratrack.entity.UserInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface UserInvitationRepository extends JpaRepository<UserInvitation, Long> {
    Optional<UserInvitation> findFirstByUserIdAndUsedFalseOrderByCreatedAtDesc(Long userId);
}
