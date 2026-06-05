package com.auratrack.service;
import com.auratrack.entity.*;
import com.auratrack.exception.NotFoundException;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class InstitutionService {
    private final InstitutionRepository instRepo;
    private final AcademicYearRepository ayRepo;
    private final AuditService audit;
    @Transactional public Institution create(Institution i, Long actorId, String actorName) {
        Institution s = instRepo.save(i);
        audit.log(actorId,actorName,"Institution",s.getId(),"CREATE",null,i.getName(),"Created"); return s;
    }
    @Transactional public Institution update(Long id, Institution data, Long actorId, String actorName) {
        Institution i = findById(id); String old = i.getName();
        i.setName(data.getName()); i.setType(data.getType()); i.setCountry(data.getCountry());
        i.setTimezone(data.getTimezone()); i.setContactEmail(data.getContactEmail());
        i.setContactPhone(data.getContactPhone()); i.setAddress(data.getAddress());
        i.setMinAttendancePct(data.getMinAttendancePct());
        Institution s = instRepo.save(i);
        audit.log(actorId,actorName,"Institution",id,"UPDATE",old,data.getName(),"Updated"); return s;
    }
    @Transactional(readOnly=true) public Institution findById(Long id) { return instRepo.findById(id).orElseThrow(()->new NotFoundException("Institution",id)); }
    @Transactional(readOnly=true) public List<Institution> findAll() { return instRepo.findByActiveTrue(); }
    @Transactional public AcademicYear createYear(Long instId, AcademicYear ay) {
        Institution i = findById(instId); ay.setInstitution(i); return ayRepo.save(ay);
    }
    @Transactional(readOnly=true) public List<AcademicYear> getYears(Long instId) { return ayRepo.findByInstitutionId(instId); }
}
