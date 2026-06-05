package com.auratrack.service;
import com.auratrack.entity.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class ReportService {
    private final AttendanceRecordRepository recordRepo;
    private final EnrollmentRepository enrollRepo;
    private final ClassSubjectRepository csRepo;
    private final SchoolClassRepository classRepo;
    private final UserRepository userRepo;

    @Transactional(readOnly=true)
    public byte[] generateExcel(Long classId, Long subjectId, LocalDate from, LocalDate to) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Attendance");
            CellStyle hdr = createStyle(wb, true, IndexedColors.DARK_BLUE, IndexedColors.WHITE);
            CellStyle grp = createStyle(wb, true, IndexedColors.LIGHT_BLUE, IndexedColors.BLACK);
            CellStyle red = createStyle(wb, false, IndexedColors.ROSE, IndexedColors.BLACK);
            CellStyle grn = createStyle(wb, false, IndexedColors.LIGHT_GREEN, IndexedColors.BLACK);
            Row title = sheet.createRow(0); Cell tc = title.createCell(0);
            tc.setCellValue("AuraTrack - Attendance Report | Period: " + from + " to " + to); tc.setCellStyle(hdr);
            sheet.addMergedRegion(new CellRangeAddress(0,0,0,7));
            Row hr = sheet.createRow(2);
            for (int i=0; i<8; i++) { Cell c = hr.createCell(i); c.setCellStyle(hdr); }
            hr.getCell(0).setCellValue("#"); hr.getCell(1).setCellValue("Student"); hr.getCell(2).setCellValue("Roll No");
            hr.getCell(3).setCellValue("Total"); hr.getCell(4).setCellValue("Present"); hr.getCell(5).setCellValue("Absent");
            hr.getCell(6).setCellValue("Late"); hr.getCell(7).setCellValue("Attendance %");
            List<SchoolClass> classes = classId != null ? List.of(classRepo.findById(classId).orElseThrow()) : classRepo.findAll();
            int rowNum = 3; int sno = 1;
            for (SchoolClass sc : classes) {
                List<ClassSubject> subjects = subjectId != null
                    ? csRepo.findBySchoolClassId(sc.getId()).stream().filter(cs -> cs.getSubject().getId().equals(subjectId)).collect(Collectors.toList())
                    : csRepo.findBySchoolClassId(sc.getId());
                for (ClassSubject cs : subjects) {
                    Row sr = sheet.createRow(rowNum++); Cell sc2 = sr.createCell(0);
                    sc2.setCellValue(sc.getDisplayName() + " — " + cs.getSubject().getName()); sc2.setCellStyle(grp);
                    sheet.addMergedRegion(new CellRangeAddress(rowNum-1, rowNum-1, 0, 7));
                    for (Enrollment e : enrollRepo.findBySchoolClassIdAndActiveTrue(sc.getId())) {
                        var recs = recordRepo.findByStudentIdAndSessionClassSubjectId(e.getStudent().getId(), cs.getId());
                        long total = recs.size();
                        long present = recs.stream().filter(r -> r.getStatus()==AttendanceStatus.PRESENT||r.getStatus()==AttendanceStatus.LATE).count();
                        long absent = recs.stream().filter(r -> r.getStatus()==AttendanceStatus.ABSENT).count();
                        long late = recs.stream().filter(r -> r.getStatus()==AttendanceStatus.LATE).count();
                        double pct = total > 0 ? (double) present / total * 100 : 0;
                        Row dr = sheet.createRow(rowNum++);
                        dr.createCell(0).setCellValue(sno++);
                        dr.createCell(1).setCellValue(e.getStudent().getFullName());
                        dr.createCell(2).setCellValue(e.getStudent().getRollNumber() != null ? e.getStudent().getRollNumber() : "-");
                        dr.createCell(3).setCellValue(total); dr.createCell(4).setCellValue(present);
                        dr.createCell(5).setCellValue(absent); dr.createCell(6).setCellValue(late);
                        Cell pc = dr.createCell(7); pc.setCellValue(String.format("%.1f%%", pct));
                        pc.setCellStyle(pct < cs.getSubject().getMinAttendancePct() ? red : grn);
                    }
                    rowNum++;
                }
            }
            for (int i=0;i<8;i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream(); wb.write(out); return out.toByteArray();
        }
    }

    private CellStyle createStyle(XSSFWorkbook wb, boolean bold, IndexedColors bg, IndexedColors fg) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont(); f.setBold(bold); f.setColor(fg.getIndex()); s.setFont(f);
        s.setFillForegroundColor(bg.getIndex()); s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setAlignment(HorizontalAlignment.LEFT); return s;
    }

    @Transactional(readOnly=true)
    public byte[] generateInstitutionUsersExcel(Long institutionId, List<Role> roles) throws IOException {
        List<User> users = userRepo.findByInstitutionIdAndRoleInAndActiveTrue(institutionId, roles);
        List<Enrollment> enrollments = users.stream()
            .map(u -> u.getRole() == Role.STUDENT ? enrollRepo.findFirstByStudentIdAndActiveTrue(u.getId()).orElse(null) : null)
            .toList();
        return generateUsersWorkbook("Users", users, enrollments);
    }

    @Transactional(readOnly=true)
    public byte[] generateTeacherRosterExcel(List<Enrollment> enrollments) throws IOException {
        return generateUsersWorkbook("Teacher Roster", enrollments.stream().map(Enrollment::getStudent).toList(), enrollments);
    }

    private byte[] generateUsersWorkbook(String titleText, List<User> users, List<Enrollment> enrollments) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Users");
            CellStyle hdr = createStyle(wb, true, IndexedColors.DARK_BLUE, IndexedColors.WHITE);
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("AuraTrack - " + titleText);
            titleCell.setCellStyle(hdr);
            sheet.addMergedRegion(new CellRangeAddress(0,0,0,7));

            Row hr = sheet.createRow(2);
            String[] headers = {"#", "Role", "Full Name", "Email", "Phone", "Roll No", "Class/Section", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell c = hr.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(hdr);
            }
            int rowNum = 3;
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                Enrollment enrollment = enrollments != null && i < enrollments.size() ? enrollments.get(i) : null;
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(u.getRole().name());
                row.createCell(2).setCellValue(u.getFullName());
                row.createCell(3).setCellValue(u.getEmail());
                row.createCell(4).setCellValue(u.getPhone() != null ? u.getPhone() : "");
                row.createCell(5).setCellValue(u.getRollNumber() != null ? u.getRollNumber() : "");
                row.createCell(6).setCellValue(enrollment != null ? enrollment.getSchoolClass().getDisplayName() : "");
                row.createCell(7).setCellValue(u.isActive() ? "Active" : "Inactive");
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }
}
