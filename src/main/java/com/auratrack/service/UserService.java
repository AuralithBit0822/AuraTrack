package com.auratrack.service;
import com.auratrack.dto.UserDto;
import com.auratrack.entity.*;
import com.auratrack.exception.*;
import com.auratrack.repository.*;
import com.auratrack.util.PasswordGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepo;
    private final InstitutionRepository instRepo;
    private final UserInvitationRepository inviteRepo;
    private final PasswordEncoder encoder;
    private final PasswordGenerator passGen;
    private final AuditService audit;
    private final NotificationService notifService;
    @Value("${auratrack.invite.password-length:10}") private int passLen;

    @Transactional
    public User createUser(UserDto dto, Long actorId, String actorName) {
        if (userRepo.findByEmail(dto.getEmail()).isPresent())
            throw new BusinessException("Email already registered: " + dto.getEmail());
        Institution inst = dto.getInstitutionId() != null
            ? instRepo.findById(dto.getInstitutionId()).orElseThrow(() -> new NotFoundException("Institution", dto.getInstitutionId()))
            : null;
        String tempPass = passGen.generate(passLen);
        User user = User.builder()
            .fullName(dto.getFullName()).email(dto.getEmail())
            .password(encoder.encode(tempPass)).role(dto.getRole())
            .phone(dto.getPhone()).rollNumber(dto.getRollNumber())
            .institution(inst).mustChangePassword(true)
            .notifyEmail(dto.isNotifyEmail()).notifySms(dto.isNotifySms()).notifyDashboard(dto.isNotifyDashboard())
            .build();
        User saved = userRepo.save(user);
        inviteRepo.save(UserInvitation.builder().user(saved).temporaryPassword(tempPass).build());
        notifService.sendInvitation(saved, tempPass);
        audit.log(actorId, actorName, "User", saved.getId(), "CREATE", null, dto.getEmail(), "Created with invitation");
        return saved;
    }

    @Transactional
    public void changePassword(Long userId, String newPass) {
        User u = findById(userId);
        u.setPassword(encoder.encode(newPass));
        u.setMustChangePassword(false);
        userRepo.save(u);
        inviteRepo.findFirstByUserIdAndUsedFalseOrderByCreatedAtDesc(userId).ifPresent(inv -> {
            inv.setUsed(true); inv.setUsedAt(LocalDateTime.now()); inviteRepo.save(inv);
        });
    }

    @Transactional
    public User updateUser(Long id, UserDto dto, Long actorId, String actorName) {
        User u = findById(id);
        u.setFullName(dto.getFullName()); u.setPhone(dto.getPhone()); u.setRollNumber(dto.getRollNumber());
        u.setNotifyEmail(dto.isNotifyEmail()); u.setNotifySms(dto.isNotifySms()); u.setNotifyDashboard(dto.isNotifyDashboard());
        User saved = userRepo.save(u);
        audit.log(actorId, actorName, "User", id, "UPDATE", null, dto.getFullName(), "Updated");
        return saved;
    }

    @Transactional
    public void toggleActive(Long id, Long actorId, String actorName) {
        User u = findById(id); u.setActive(!u.isActive()); userRepo.save(u);
        audit.log(actorId, actorName, "User", id, u.isActive() ? "ACTIVATE" : "DEACTIVATE", null, String.valueOf(u.isActive()), "Toggled");
    }

    @Transactional
    public void resetPassword(Long id, Long actorId, String actorName) {
        User u = findById(id);
        String tempPass = passGen.generate(passLen);
        u.setPassword(encoder.encode(tempPass)); u.setMustChangePassword(true); userRepo.save(u);
        inviteRepo.save(UserInvitation.builder().user(u).temporaryPassword(tempPass).build());
        notifService.sendInvitation(u, tempPass);
        audit.log(actorId, actorName, "User", id, "RESET_PASSWORD", null, "reset", "Password reset");
    }

    @Transactional(readOnly=true) public User findById(Long id) { return userRepo.findById(id).orElseThrow(() -> new NotFoundException("User", id)); }
    @Transactional(readOnly=true) public User findByEmail(String email) { return userRepo.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found: " + email)); }

    @Transactional(readOnly=true)
    public Page<UserDto> getByRole(Long instId, Role role, Pageable p) {
        if (instId == null) return userRepo.findAll(p).map(this::toDto);
        if (role == null)   return userRepo.findByInstitutionId(instId, p).map(this::toDto);
        return userRepo.findByInstitutionIdAndRole(instId, role, p).map(this::toDto);
    }

    @Transactional(readOnly=true)
    public List<UserDto> listByRole(Long instId, Role role) {
        return userRepo.findByInstitutionIdAndRoleAndActiveTrue(instId, role).stream().map(this::toDto).collect(Collectors.toList());
    }

    public UserDto toDto(User u) {
        return UserDto.builder().id(u.getId()).fullName(u.getFullName()).email(u.getEmail())
            .phone(u.getPhone()).rollNumber(u.getRollNumber()).role(u.getRole())
            .institutionId(u.getInstitution() != null ? u.getInstitution().getId() : null)
            .institutionName(u.getInstitution() != null ? u.getInstitution().getName() : null)
            .active(u.isActive()).mustChangePassword(u.isMustChangePassword())
            .notifyEmail(u.isNotifyEmail()).notifySms(u.isNotifySms()).notifyDashboard(u.isNotifyDashboard())
            .build();
    }
}
