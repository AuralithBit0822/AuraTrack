package com.auratrack.service;
import com.auratrack.entity.*;
import com.auratrack.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
@Service @RequiredArgsConstructor @Slf4j
public class NotificationService {
    private final NotificationRepository repo;
    @Value("${auratrack.notification.simulate:true}") private boolean simulate;
    @Transactional
    public void create(User recipient, String title, String message, String alertType) {
        if (recipient == null) return;
        repo.save(Notification.builder().recipient(recipient).channel(NotificationChannel.DASHBOARD).title(title).message(message).alertType(alertType).deliveredAt(LocalDateTime.now()).build());
        if (simulate) log.info("[NOTIFY] To:{} | {} | {}", recipient.getEmail(), title, message);
    }
    @Transactional
    public void sendInvitation(User user, String tempPass) {
        if (user == null) return;
        String msg = "Welcome to AuraTrack! Your credentials: Email: " + user.getEmail() + " | Temporary Password: " + tempPass + " | Please login and change your password immediately.";
        create(user, "Account Created - AuraTrack", msg, "invitation");
        if (simulate) {
            log.info("╔═══════════════════════════════════════════════════╗");
            log.info("║  INVITATION (Simulated Email/SMS)                 ║");
            log.info("║  Name:  {}",  user.getFullName());
            log.info("║  Email: {}",  user.getEmail());
            log.info("║  Phone: {}",  user.getPhone() != null ? user.getPhone() : "N/A");
            log.info("║  Role:  {}",  user.getRole());
            log.info("║  Pass:  {}",  tempPass);
            log.info("╚═══════════════════════════════════════════════════╝");
        }
    }
    @Transactional(readOnly=true) public List<Notification> getUnread(Long uid) { return repo.findByRecipientIdAndReadFalseOrderByCreatedAtDesc(uid); }
    @Transactional(readOnly=true) public long countUnread(Long uid) { return repo.countByRecipientIdAndReadFalse(uid); }
    @Transactional(readOnly=true) public Page<Notification> getAll(Long uid, Pageable p) { return repo.findByRecipientIdOrderByCreatedAtDesc(uid, p); }
    @Transactional public void markAllRead(Long uid) { repo.markAllRead(uid); }
}
