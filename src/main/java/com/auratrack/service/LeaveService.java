package com.auratrack.service;
import com.auratrack.dto.LeaveDto;
import com.auratrack.entity.*;
import com.auratrack.exception.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class LeaveService {
    private final LeaveRequestRepository leaveRepo;
    private final UserRepository userRepo;
    private final AttendanceRecordRepository recordRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AuditService audit;
    private final NotificationService notifService;

    @Transactional
    public LeaveRequest submit(LeaveDto dto, Long requestorId, String requestorName) {
        User student = userRepo.findById(dto.getStudentId()).orElseThrow(() -> new NotFoundException("Student", dto.getStudentId()));
        User requestedBy = userRepo.findById(requestorId).orElseThrow(() -> new NotFoundException("User", requestorId));
        LeaveRequest lr = LeaveRequest.builder().student(student).requestedBy(requestedBy)
            .fromDate(dto.getFromDate()).toDate(dto.getToDate()).reason(dto.getReason())
            .evidenceFile(dto.getEvidenceFile()).correctionRequest(dto.isCorrectionRequest()).build();
        if (dto.isCorrectionRequest() && dto.getSessionId() != null) {
            lr.setSession(sessionRepo.findById(dto.getSessionId()).orElse(null));
            lr.setRequestedStatus(dto.getRequestedStatus());
        }
        LeaveRequest saved = leaveRepo.save(lr);
        audit.log(requestorId, requestorName, "LeaveRequest", saved.getId(), "CREATE", null, "PENDING", "Submitted");
        return saved;
    }

    @Transactional
    public LeaveRequest process(Long id, boolean approve, String comment, Long actorId, String actorName) {
        LeaveRequest lr = leaveRepo.findById(id).orElseThrow(() -> new NotFoundException("LeaveRequest", id));
        if (lr.getStatus() != LeaveStatus.PENDING) throw new BusinessException("Already processed");
        User approver = userRepo.findById(actorId).orElseThrow(() -> new NotFoundException("User", actorId));
        lr.setApprovedBy(approver); lr.setApprovedAt(LocalDateTime.now());
        lr.setApproverComment(comment); lr.setStatus(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        if (approve && lr.isCorrectionRequest() && lr.getSession() != null) {
            recordRepo.findBySessionIdAndStudentId(lr.getSession().getId(), lr.getStudent().getId()).ifPresent(r -> {
                r.setStatus(lr.getRequestedStatus() != null ? lr.getRequestedStatus() : AttendanceStatus.ON_LEAVE);
                recordRepo.save(r);
            });
        }
        LeaveRequest saved = leaveRepo.save(lr);
        audit.log(actorId, actorName, "LeaveRequest", id, approve ? "APPROVE" : "REJECT", "PENDING", saved.getStatus().name(), comment);
        notifService.create(lr.getStudent(),
            "Leave " + (approve ? "Approved" : "Rejected"),
            "Your request has been " + (approve ? "approved" : "rejected") + (comment != null && !comment.isBlank() ? ": " + comment : ""),
            approve ? "leave_approved" : "leave_rejected");
        return saved;
    }

    @Transactional(readOnly=true) public Page<LeaveDto> getPending(Pageable p) { return leaveRepo.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING, p).map(this::toDto); }
    @Transactional(readOnly=true) public Page<LeaveDto> getAll(Pageable p) { return leaveRepo.findAllByOrderByCreatedAtDesc(p).map(this::toDto); }
    @Transactional(readOnly=true) public List<LeaveDto> getForStudent(Long studentId) { return leaveRepo.findByStudentIdOrderByCreatedAtDesc(studentId).stream().map(this::toDto).collect(Collectors.toList()); }
    @Transactional(readOnly=true) public LeaveRequest findById(Long id) { return leaveRepo.findById(id).orElseThrow(() -> new NotFoundException("LeaveRequest", id)); }

    public LeaveDto toDto(LeaveRequest lr) {
        return LeaveDto.builder().id(lr.getId()).studentId(lr.getStudent().getId()).studentName(lr.getStudent().getFullName())
            .fromDate(lr.getFromDate()).toDate(lr.getToDate()).reason(lr.getReason()).evidenceFile(lr.getEvidenceFile())
            .status(lr.getStatus()).approverComment(lr.getApproverComment())
            .approvedByName(lr.getApprovedBy() != null ? lr.getApprovedBy().getFullName() : null)
            .createdAt(lr.getCreatedAt()).approvedAt(lr.getApprovedAt())
            .correctionRequest(lr.isCorrectionRequest()).sessionId(lr.getSession() != null ? lr.getSession().getId() : null)
            .requestedStatus(lr.getRequestedStatus()).build();
    }
}
