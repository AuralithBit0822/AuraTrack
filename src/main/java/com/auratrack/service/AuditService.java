package com.auratrack.service;
import com.auratrack.entity.AuditLog;
import com.auratrack.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository repo;
    public void log(Long actorId, String actorName, String entity, Long entityId, String action, String oldVal, String newVal, String reason) {
        repo.save(AuditLog.builder().actorId(actorId).actorName(actorName).entityType(entity).entityId(entityId).action(action).oldValue(oldVal).newValue(newVal).reason(reason).build());
    }
    public Page<AuditLog> getAll(Pageable p) { return repo.findAllByOrderByTimestampDesc(p); }
}
