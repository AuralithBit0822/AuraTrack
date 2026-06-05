package com.auratrack.repository;
import com.auratrack.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientIdAndReadFalseOrderByCreatedAtDesc(Long userId);
    long countByRecipientIdAndReadFalse(Long userId);
    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId, Pageable p);
    @Modifying @Query("UPDATE Notification n SET n.read=true WHERE n.recipient.id=:uid")
    void markAllRead(@Param("uid") Long userId);

    /** Backdate createdAt for demo seeding (column is normally updatable=false). */
    @Modifying
    @Query(value="UPDATE notifications SET created_at=:ts WHERE id=:id", nativeQuery=true)
    void backdateCreatedAt(@Param("id") Long id, @Param("ts") LocalDateTime ts);
}
