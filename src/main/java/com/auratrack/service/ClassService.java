package com.auratrack.service;
import com.auratrack.dto.ClassSubjectDto;
import com.auratrack.entity.*;
import com.auratrack.exception.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class ClassService {
    private final SchoolClassRepository classRepo;
    private final SubjectRepository subjectRepo;
    private final ClassSubjectRepository csRepo;
    private final EnrollmentRepository enrollRepo;
    private final UserRepository userRepo;
    private final InstitutionRepository instRepo;
    private final AcademicYearRepository ayRepo;
    @Transactional public SchoolClass createClass(Long instId, Long ayId, String name, String section, String room) {
        Institution inst = instRepo.findById(instId).orElseThrow(()->new NotFoundException("Institution",instId));
        AcademicYear ay = ayRepo.findById(ayId).orElseThrow(()->new NotFoundException("AcademicYear",ayId));
        return classRepo.save(SchoolClass.builder()
            .institution(inst).academicYear(ay)
            .name(normalizeClassName(name)).section(normalizeSection(section)).room(room)
            .build());
    }
    @Transactional public Subject createSubject(Long instId, String name, String code, int minPct) {
        Institution inst = instRepo.findById(instId).orElseThrow(()->new NotFoundException("Institution",instId));
        return subjectRepo.save(Subject.builder().institution(inst).name(name).code(code).minAttendancePct(minPct).build());
    }
    @Transactional public ClassSubject assignTeacher(Long classId, Long subjectId, Long teacherId) {
        SchoolClass sc = classRepo.findById(classId).orElseThrow(()->new NotFoundException("Class",classId));
        Subject s = subjectRepo.findById(subjectId).orElseThrow(()->new NotFoundException("Subject",subjectId));
        User t = userRepo.findById(teacherId).orElseThrow(()->new NotFoundException("Teacher",teacherId));
        ClassSubject cs = csRepo.findBySchoolClassIdAndSubjectId(classId,subjectId).orElseGet(()->ClassSubject.builder().schoolClass(sc).subject(s).build());
        cs.setTeacher(t); return csRepo.save(cs);
    }
    @Transactional public Enrollment enroll(Long studentId, Long classId) {
        if (enrollRepo.existsByStudentIdAndSchoolClassIdAndActiveTrue(studentId,classId)) throw new BusinessException("Student already enrolled");
        User st = userRepo.findById(studentId).orElseThrow(()->new NotFoundException("Student",studentId));
        SchoolClass sc = classRepo.findById(classId).orElseThrow(()->new NotFoundException("Class",classId));
        return enrollRepo.save(Enrollment.builder().student(st).schoolClass(sc).build());
    }
    @Transactional(readOnly=true) public List<SchoolClass> getClasses(Long instId) { return classRepo.findByInstitutionIdAndActiveTrue(instId); }
    @Transactional(readOnly=true) public List<Subject> getSubjects(Long instId) { return subjectRepo.findByInstitutionIdAndActiveTrue(instId); }
    @Transactional(readOnly=true) public List<ClassSubjectDto> getClassSubjects(Long classId) {
        return csRepo.findBySchoolClassId(classId).stream().map(this::toDto).collect(Collectors.toList());
    }
    @Transactional(readOnly=true) public List<User> getStudentsInClass(Long classId) {
        return enrollRepo.findBySchoolClassIdAndActiveTrue(classId).stream().map(Enrollment::getStudent).collect(Collectors.toList());
    }
    @Transactional(readOnly=true) public List<ClassSubjectDto> getTeacherAssignments(Long teacherId) {
        return csRepo.findByTeacherIdAndActiveTrue(teacherId).stream().map(this::toDto).collect(Collectors.toList());
    }
    @Transactional(readOnly=true) public List<SchoolClass> getTeacherClasses(Long teacherId) {
        return csRepo.findByTeacherIdAndActiveTrue(teacherId).stream()
            .map(ClassSubject::getSchoolClass)
            .collect(Collectors.toMap(SchoolClass::getId, sc -> sc, (first, ignored) -> first))
            .values().stream()
            .sorted((a, b) -> a.getDisplayName().compareToIgnoreCase(b.getDisplayName()))
            .toList();
    }
    @Transactional(readOnly=true) public List<Enrollment> getTeacherEnrollments(Long teacherId) {
        return getTeacherClasses(teacherId).stream()
            .flatMap(sc -> enrollRepo.findBySchoolClassIdAndActiveTrue(sc.getId()).stream())
            .collect(Collectors.toMap(e -> e.getStudent().getId(), e -> e, (first, ignored) -> first))
            .values().stream()
            .sorted((a, b) -> {
                int byClass = a.getSchoolClass().getDisplayName().compareToIgnoreCase(b.getSchoolClass().getDisplayName());
                if (byClass != 0) return byClass;
                String left = a.getStudent().getRollNumber() != null ? a.getStudent().getRollNumber() : a.getStudent().getFullName();
                String right = b.getStudent().getRollNumber() != null ? b.getStudent().getRollNumber() : b.getStudent().getFullName();
                return left.compareToIgnoreCase(right);
            })
            .toList();
    }
    @Transactional(readOnly=true) public boolean teacherHasClass(Long teacherId, Long classId) {
        return csRepo.findByTeacherIdAndActiveTrue(teacherId).stream()
            .anyMatch(cs -> cs.getSchoolClass().getId().equals(classId));
    }
    @Transactional(readOnly=true) public List<ClassSubject> getAllByInstitution(Long instId) { return csRepo.findAllByInstitution(instId); }
    @Transactional(readOnly=true) public SchoolClass findClass(Long id) { return classRepo.findById(id).orElseThrow(()->new NotFoundException("Class",id)); }
    @Transactional(readOnly=true) public ClassSubject findCs(Long id) { return csRepo.findById(id).orElseThrow(()->new NotFoundException("ClassSubject",id)); }
    private ClassSubjectDto toDto(ClassSubject cs) {
        return ClassSubjectDto.builder().id(cs.getId()).classId(cs.getSchoolClass().getId()).className(cs.getSchoolClass().getName()).section(cs.getSchoolClass().getSection()).classDisplayName(cs.getSchoolClass().getDisplayName()).subjectId(cs.getSubject().getId()).subjectName(cs.getSubject().getName()).subjectCode(cs.getSubject().getCode()).teacherId(cs.getTeacher()!=null?cs.getTeacher().getId():null).teacherName(cs.getTeacher()!=null?cs.getTeacher().getFullName():"Unassigned").minAttendancePct(cs.getSubject().getMinAttendancePct()).build();
    }
    private String normalizeClassName(String name) {
        return name == null ? "" : name.trim().replaceFirst("(?i)^(grade|class)\\s+", "");
    }
    private String normalizeSection(String section) {
        return section == null || section.isBlank() ? null : section.trim().toUpperCase();
    }
}
