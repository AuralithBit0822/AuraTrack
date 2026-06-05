package com.auratrack.config;
import com.auratrack.entity.*;
import com.auratrack.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Component @RequiredArgsConstructor @Slf4j
public class DataSeeder implements CommandLineRunner {
    private final InstitutionRepository instRepo;
    private final UserRepository userRepo;
    private final AcademicYearRepository ayRepo;
    private final SchoolClassRepository classRepo;
    private final SubjectRepository subjectRepo;
    private final ClassSubjectRepository csRepo;
    private final EnrollmentRepository enrollRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRecordRepository recordRepo;
    private final LeaveRequestRepository leaveRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder encoder;

    @Override public void run(String... args) {
        if (userRepo.count() > 0) {
            ensureSpringfieldDemoData();
            log.info("Database already seeded.");
            return;
        }
        log.info("Seeding AuraTrack demo data...");

        // Super Admin
        userRepo.save(User.builder().fullName("Super Administrator").email("super@auratrack.com")
            .password(encoder.encode("Super@1234")).role(Role.SUPER_ADMIN).mustChangePassword(false).build());

        // Institution 1: Springfield Academy
        Institution inst1 = instRepo.save(Institution.builder()
            .name("Springfield Academy").type("school").country("Nepal")
            .timezone("Asia/Kathmandu").contactEmail("admin@springfield.edu.np")
            .contactPhone("+977-1-4000001").address("Kathmandu, Nepal").minAttendancePct(75).build());

        AcademicYear ay1 = ayRepo.save(AcademicYear.builder().institution(inst1)
            .label("2024-2025").startDate(LocalDate.of(2024,4,1)).endDate(LocalDate.of(2025,3,31)).active(true).build());

        User admin1   = mkUser(inst1, Role.ADMIN,   "Admin User",    "admin@auratrack.com",   "Admin@1234",   false);
        User hod1     = mkUser(inst1, Role.HOD,     "Dr. Ram Khatri","hod@auratrack.com",     "Hod@12345",    false);
        User teacher1 = mkUser(inst1, Role.TEACHER, "Rajesh Sharma", "teacher@auratrack.com", "Teacher@1234", false);
        User teacher2 = mkUser(inst1, Role.TEACHER, "Priya Thapa",   "teacher2@auratrack.com","Teacher@1234", false);
        User teacher3 = mkUser(inst1, Role.TEACHER, "Anita Gurung",  "teacher3@auratrack.com","Teacher@1234", false);
        User student1 = mkUser(inst1, Role.STUDENT, "Aarav Shrestha","student@auratrack.com", "Student@1234", false);
        User student2 = mkUser(inst1, Role.STUDENT, "Sita Rai",      "student2@auratrack.com","Student@1234", false);
        User student3 = mkUser(inst1, Role.STUDENT, "Rohan KC",      "student3@auratrack.com","Student@1234", false);
        User student4 = mkUser(inst1, Role.STUDENT, "Nisha Lama",    "student4@auratrack.com","Student@1234", false);
        User student5 = mkUser(inst1, Role.STUDENT, "Bikash Tamang", "student5@auratrack.com","Student@1234", false);
        User student6 = mkUser(inst1, Role.STUDENT, "Maya Adhikari", "student6@auratrack.com","Student@1234", false);
        User student7 = mkUser(inst1, Role.STUDENT, "Kiran Basnet",  "student7@auratrack.com","Student@1234", false);
        User student8 = mkUser(inst1, Role.STUDENT, "Samir Poudel",  "student8@auratrack.com","Student@1234", false);
        User parent1  = mkUser(inst1, Role.PARENT,  "Ram Shrestha",  "parent@auratrack.com",  "Parent@1234",  false);

        student1.setRollNumber("10A-01"); student2.setRollNumber("10A-02"); student3.setRollNumber("10B-01");
        student4.setRollNumber("10B-02"); student5.setRollNumber("10A-03"); student6.setRollNumber("9A-01");
        student7.setRollNumber("9A-02");  student8.setRollNumber("10B-03");
        userRepo.save(student1); userRepo.save(student2); userRepo.save(student3); userRepo.save(student4);
        userRepo.save(student5); userRepo.save(student6); userRepo.save(student7); userRepo.save(student8);
        parent1.getChildren().add(student1); userRepo.save(parent1);

        Subject math    = mkSubject(inst1,"Mathematics",    "MATH101", 75);
        Subject science = mkSubject(inst1,"Science",        "SCI101",  75);
        Subject english = mkSubject(inst1,"English",        "ENG101",  75);
        Subject cs      = mkSubject(inst1,"Computer Science","CS101",  80);
        Subject nepali  = mkSubject(inst1,"Nepali",         "NEP101",  75);

        SchoolClass c10A = classRepo.save(SchoolClass.builder().institution(inst1).academicYear(ay1).name("10").section("A").room("Room 101").build());
        SchoolClass c10B = classRepo.save(SchoolClass.builder().institution(inst1).academicYear(ay1).name("10").section("B").room("Room 102").build());
        SchoolClass c9A  = classRepo.save(SchoolClass.builder().institution(inst1).academicYear(ay1).name("9").section("A").room("Room 201").build());

        ClassSubject cs10AMath    = csRepo.save(ClassSubject.builder().schoolClass(c10A).subject(math).teacher(teacher1).build());
        ClassSubject cs10AScience = csRepo.save(ClassSubject.builder().schoolClass(c10A).subject(science).teacher(teacher2).build());
        ClassSubject cs10AEng     = csRepo.save(ClassSubject.builder().schoolClass(c10A).subject(english).teacher(teacher1).build());
        ClassSubject cs10ACS      = csRepo.save(ClassSubject.builder().schoolClass(c10A).subject(cs).teacher(teacher2).build());
        ClassSubject cs10ANep     = csRepo.save(ClassSubject.builder().schoolClass(c10A).subject(nepali).teacher(teacher3).build());
        ClassSubject cs10BMath    = csRepo.save(ClassSubject.builder().schoolClass(c10B).subject(math).teacher(teacher1).build());
        ClassSubject cs10BSci     = csRepo.save(ClassSubject.builder().schoolClass(c10B).subject(science).teacher(teacher2).build());
        ClassSubject cs10BEng     = csRepo.save(ClassSubject.builder().schoolClass(c10B).subject(english).teacher(teacher3).build());
        ClassSubject cs10BCS      = csRepo.save(ClassSubject.builder().schoolClass(c10B).subject(cs).teacher(teacher2).build());
        ClassSubject cs9AMath     = csRepo.save(ClassSubject.builder().schoolClass(c9A).subject(math).teacher(teacher1).build());
        ClassSubject cs9ASci      = csRepo.save(ClassSubject.builder().schoolClass(c9A).subject(science).teacher(teacher2).build());

        enrollRepo.save(Enrollment.builder().student(student1).schoolClass(c10A).build());
        enrollRepo.save(Enrollment.builder().student(student2).schoolClass(c10A).build());
        enrollRepo.save(Enrollment.builder().student(student5).schoolClass(c10A).build());
        enrollRepo.save(Enrollment.builder().student(student3).schoolClass(c10B).build());
        enrollRepo.save(Enrollment.builder().student(student4).schoolClass(c10B).build());
        enrollRepo.save(Enrollment.builder().student(student8).schoolClass(c10B).build());
        enrollRepo.save(Enrollment.builder().student(student6).schoolClass(c9A).build());
        enrollRepo.save(Enrollment.builder().student(student7).schoolClass(c9A).build());

        // ── Seed attendance history (last 4 weeks) ──────────────────────────
        // Class 10A — Math (teacher1). student1 has some absences → notifications triggered
        seedSessions(cs10AMath, teacher1, List.of(student1, student2, student5),
            List.of(
                // date, statuses for each student: P=PRESENT A=ABSENT L=LATE O=ON_LEAVE
                arr("2026-05-05", "P","P","P"),
                arr("2026-05-07", "P","L","P"),
                arr("2026-05-09", "A","P","P"),
                arr("2026-05-12", "P","P","A"),
                arr("2026-05-14", "A","P","P"),
                arr("2026-05-16", "P","P","P"),
                arr("2026-05-19", "A","P","P"),
                arr("2026-05-21", "P","L","P"),
                arr("2026-05-23", "P","P","A"),
                arr("2026-05-26", "A","P","P"),
                arr("2026-05-28", "P","P","P"),
                arr("2026-06-02", "P","P","P")
            ));

        // Class 10A — Science (teacher2)
        seedSessions(cs10AScience, teacher2, List.of(student1, student2, student5),
            List.of(
                arr("2026-05-06", "P","P","P"),
                arr("2026-05-08", "P","P","L"),
                arr("2026-05-13", "P","A","P"),
                arr("2026-05-15", "P","P","P"),
                arr("2026-05-20", "A","P","P"),
                arr("2026-05-22", "P","P","P"),
                arr("2026-05-27", "P","P","A"),
                arr("2026-06-03", "L","P","P")
            ));

        // Class 10A — English (teacher1)
        seedSessions(cs10AEng, teacher1, List.of(student1, student2, student5),
            List.of(
                arr("2026-05-06", "P","P","P"),
                arr("2026-05-09", "P","P","P"),
                arr("2026-05-13", "A","P","P"),
                arr("2026-05-16", "P","P","P"),
                arr("2026-05-20", "A","P","A"),
                arr("2026-05-23", "P","P","P"),
                arr("2026-05-27", "A","L","P"),
                arr("2026-06-02", "P","P","P")
            ));

        // Class 10A — Computer Science (teacher2)
        seedSessions(cs10ACS, teacher2, List.of(student1, student2, student5),
            List.of(
                arr("2026-05-07", "P","P","P"),
                arr("2026-05-14", "P","P","P"),
                arr("2026-05-21", "A","P","P"),
                arr("2026-05-28", "P","P","P"),
                arr("2026-06-04", "L","P","P")
            ));

        // Class 10B — Math (teacher1). student3 has decent attendance
        seedSessions(cs10BMath, teacher1, List.of(student3, student4, student8),
            List.of(
                arr("2026-05-05", "P","P","A"),
                arr("2026-05-07", "P","A","P"),
                arr("2026-05-09", "P","P","P"),
                arr("2026-05-12", "A","P","P"),
                arr("2026-05-14", "P","P","A"),
                arr("2026-05-16", "P","P","P"),
                arr("2026-05-19", "P","A","P"),
                arr("2026-05-21", "P","P","P"),
                arr("2026-05-26", "L","P","A"),
                arr("2026-05-28", "P","P","P"),
                arr("2026-06-02", "P","P","P")
            ));

        // Class 10B — Science (teacher2)
        seedSessions(cs10BSci, teacher2, List.of(student3, student4, student8),
            List.of(
                arr("2026-05-06", "P","P","P"),
                arr("2026-05-13", "P","A","P"),
                arr("2026-05-20", "P","P","L"),
                arr("2026-05-27", "A","P","P"),
                arr("2026-06-03", "P","P","P")
            ));

        // Class 9A — Math (teacher1)
        seedSessions(cs9AMath, teacher1, List.of(student6, student7),
            List.of(
                arr("2026-05-05", "P","P"),
                arr("2026-05-08", "A","P"),
                arr("2026-05-12", "P","P"),
                arr("2026-05-15", "P","A"),
                arr("2026-05-19", "P","P"),
                arr("2026-05-22", "A","P"),
                arr("2026-05-26", "P","P"),
                arr("2026-05-29", "P","L"),
                arr("2026-06-02", "P","P")
            ));

        // ── Seed leave requests ─────────────────────────────────────────────
        // Approved leave for student1
        LeaveRequest lr1 = leaveRepo.save(LeaveRequest.builder()
            .student(student1).requestedBy(parent1)
            .fromDate(LocalDate.of(2026,5,12)).toDate(LocalDate.of(2026,5,12))
            .reason("Fever and flu — medical certificate attached.")
            .status(LeaveStatus.APPROVED)
            .approvedBy(admin1).approvedAt(LocalDateTime.now().minusDays(20))
            .approverComment("Approved. Please submit medical certificate.")
            .build());

        // Rejected leave for student2
        leaveRepo.save(LeaveRequest.builder()
            .student(student2).requestedBy(student2)
            .fromDate(LocalDate.of(2026,5,20)).toDate(LocalDate.of(2026,5,21))
            .reason("Family function attendance.")
            .status(LeaveStatus.REJECTED)
            .approvedBy(admin1).approvedAt(LocalDateTime.now().minusDays(12))
            .approverComment("Personal events are not valid leave grounds during exam prep week.")
            .build());

        // Pending leave for student3
        leaveRepo.save(LeaveRequest.builder()
            .student(student3).requestedBy(student3)
            .fromDate(LocalDate.of(2026,6,5)).toDate(LocalDate.of(2026,6,6))
            .reason("Attending district-level science competition.")
            .status(LeaveStatus.PENDING)
            .build());

        // Pending correction request for student8
        leaveRepo.save(LeaveRequest.builder()
            .student(student8).requestedBy(student8)
            .fromDate(LocalDate.of(2026,5,26)).toDate(LocalDate.of(2026,5,26))
            .reason("I was present in class but was marked absent by mistake.")
            .status(LeaveStatus.PENDING)
            .correctionRequest(true)
            .requestedStatus(AttendanceStatus.PRESENT)
            .build());

        // ── Seed notifications for all users ───────────────────────────────
        LocalDateTime now = LocalDateTime.now();

        // Student 1 — several real notifications
        saveNotif(student1, "Account Created - AuraTrack",
            "Welcome to AuraTrack! Your account has been created by the administrator.", "invitation", now.minusDays(42), true);
        saveNotif(student1, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-09.", "attendance", now.minusDays(25), true);
        saveNotif(student1, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-14.", "attendance", now.minusDays(21), true);
        saveNotif(student1, "Leave Approved",
            "Your leave request for 2026-05-12 has been approved. Please submit medical certificate.", "leave_approved", now.minusDays(20), true);
        saveNotif(student1, "⚠ Low Attendance Alert",
            "Your attendance in English has dropped to 62.5% — below the required 75% minimum.", "low_attendance", now.minusDays(8), false);
        saveNotif(student1, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-26.", "attendance", now.minusDays(9), false);
        saveNotif(student1, "Attendance Marked",
            "You were marked LATE in Computer Science on 2026-06-04.", "attendance", now.minusHours(3), false);

        // Student 2
        saveNotif(student2, "Account Created - AuraTrack",
            "Welcome to AuraTrack! Your credentials have been sent.", "invitation", now.minusDays(42), true);
        saveNotif(student2, "Attendance Marked",
            "You were marked LATE in Mathematics on 2026-05-07.", "attendance", now.minusDays(28), true);
        saveNotif(student2, "Leave Rejected",
            "Your leave request for 2026-05-20 has been rejected: Personal events are not valid leave grounds during exam prep week.", "leave_rejected", now.minusDays(12), false);
        saveNotif(student2, "Attendance Marked",
            "You were marked LATE in Mathematics on 2026-05-21.", "attendance", now.minusDays(14), false);

        // Student 3
        saveNotif(student3, "Account Created - AuraTrack",
            "Welcome to AuraTrack! Your account has been created.", "invitation", now.minusDays(42), true);
        saveNotif(student3, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-12.", "attendance", now.minusDays(23), true);
        saveNotif(student3, "Attendance Marked",
            "You were marked LATE in Mathematics on 2026-05-26.", "attendance", now.minusDays(9), false);

        // Student 5
        saveNotif(student5, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-12.", "attendance", now.minusDays(23), true);
        saveNotif(student5, "⚠ Low Attendance Alert",
            "Your attendance in English has dropped to 62.5% — below the required 75% minimum.", "low_attendance", now.minusDays(15), false);
        saveNotif(student5, "Attendance Marked",
            "You were marked ABSENT in Science on 2026-05-27.", "attendance", now.minusDays(8), false);

        // Student 8
        saveNotif(student8, "Account Created - AuraTrack",
            "Welcome to AuraTrack! Your credentials are ready.", "invitation", now.minusDays(42), true);
        saveNotif(student8, "Attendance Marked",
            "You were marked ABSENT in Mathematics on 2026-05-05.", "attendance", now.minusDays(30), true);
        saveNotif(student8, "⚠ Low Attendance Alert",
            "Your attendance in Mathematics has dropped to 58.3% — below the required 75% minimum.", "low_attendance", now.minusDays(10), false);

        // Parent 1 (watching student1)
        saveNotif(parent1, "Account Created - AuraTrack",
            "Welcome to AuraTrack Parent Portal! You can now monitor Aarav's attendance.", "invitation", now.minusDays(42), true);
        saveNotif(parent1, "Child Attendance Alert",
            "Aarav Shrestha was marked ABSENT in Mathematics on 2026-05-09. Please follow up.", "attendance", now.minusDays(25), true);
        saveNotif(parent1, "Child Attendance Alert",
            "Aarav Shrestha was marked ABSENT in Mathematics on 2026-05-14.", "attendance", now.minusDays(21), true);
        saveNotif(parent1, "⚠ Child Low Attendance",
            "Aarav Shrestha's attendance in English has dropped to 62.5% — below the required 75% minimum. Immediate attention needed.", "low_attendance", now.minusDays(8), false);
        saveNotif(parent1, "Child Attendance Alert",
            "Aarav Shrestha was marked ABSENT in Mathematics on 2026-05-26.", "attendance", now.minusDays(9), false);

        // Teacher 1
        saveNotif(teacher1, "Account Created - AuraTrack",
            "Welcome to AuraTrack! You have been assigned as teacher for Mathematics classes.", "invitation", now.minusDays(42), true);
        saveNotif(teacher1, "Leave Request Pending",
            "A new leave request from Aarav Shrestha (Class 10A) is pending your review.", "leave_pending", now.minusDays(20), true);
        saveNotif(teacher1, "Correction Request",
            "Samir Poudel (10B) has raised a correction request for Mathematics session on 2026-05-26. Please review.", "correction", now.minusDays(5), false);

        // Teacher 2
        saveNotif(teacher2, "Account Created - AuraTrack",
            "Welcome to AuraTrack! You have been assigned as teacher for Science and Computer Science classes.", "invitation", now.minusDays(42), true);
        saveNotif(teacher2, "Session Reminder",
            "You have a Computer Science session scheduled for Class 10A today.", "reminder", now.minusHours(5), false);

        // Admin 1
        saveNotif(admin1, "New User Registered",
            "8 new students have been enrolled in Springfield Academy.", "system", now.minusDays(42), true);
        saveNotif(admin1, "Leave Request",
            "Pending leave request from Aarav Shrestha requires approval.", "leave_pending", now.minusDays(20), true);
        saveNotif(admin1, "Low Attendance Alert — Institution",
            "3 students across Springfield Academy are currently below the 75% attendance threshold.", "low_attendance", now.minusDays(7), false);
        saveNotif(admin1, "Pending Correction",
            "Samir Poudel has submitted an attendance correction request. Action required.", "correction", now.minusDays(5), false);

        // HOD 1
        saveNotif(hod1, "Account Created - AuraTrack",
            "Welcome to AuraTrack! Your HOD dashboard is ready.", "invitation", now.minusDays(42), true);
        saveNotif(hod1, "⚠ Department Attendance Alert",
            "3 students in your department are below the required attendance threshold this week.", "low_attendance", now.minusDays(7), false);
        saveNotif(hod1, "Weekly Report Ready",
            "The weekly attendance summary report for Springfield Academy is now available.", "report", now.minusDays(3), false);

        // Institution 2: Sunrise College
        Institution inst2 = instRepo.save(Institution.builder()
            .name("Sunrise College").type("college").country("Nepal")
            .timezone("Asia/Kathmandu").contactEmail("admin@sunrise.edu.np")
            .contactPhone("+977-61-400002").address("Pokhara, Nepal").minAttendancePct(75).build());
        mkUser(inst2, Role.ADMIN, "College Admin", "college@auratrack.com", "Admin@1234", false);

        log.info("╔═══════════════════════════════════════════════════════╗");
        log.info("║  AURATRACK — DEFAULT LOGIN CREDENTIALS                ║");
        log.info("╠═══════════════════════════════════════════════════════╣");
        log.info("║  Super Admin : super@auratrack.com    / Super@1234    ║");
        log.info("║  Admin       : admin@auratrack.com    / Admin@1234    ║");
        log.info("║  HOD         : hod@auratrack.com      / Hod@12345     ║");
        log.info("║  Teacher     : teacher@auratrack.com  / Teacher@1234  ║");
        log.info("║  Student     : student@auratrack.com  / Student@1234  ║");
        log.info("║  Parent      : parent@auratrack.com   / Parent@1234   ║");
        log.info("╚═══════════════════════════════════════════════════════╝");
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private static String[] arr(String... v) { return v; }

    private void seedSessions(ClassSubject cs, User teacher,
                              List<User> students, List<String[]> rows) {
        for (String[] row : rows) {
            LocalDate date = LocalDate.parse(row[0]);
            AttendanceSession session = sessionRepo.save(AttendanceSession.builder()
                .classSubject(cs).teacher(teacher).sessionDate(date)
                .startTime(LocalTime.of(9, 0)).durationMin(60)
                .period("Period 1").locked(true)
                .submittedAt(date.atTime(10, 0)).build());
            for (int i = 0; i < students.size(); i++) {
                String code = i + 1 < row.length ? row[i + 1] : "P";
                AttendanceStatus status = switch (code) {
                    case "A" -> AttendanceStatus.ABSENT;
                    case "L" -> AttendanceStatus.LATE;
                    case "O" -> AttendanceStatus.ON_LEAVE;
                    default  -> AttendanceStatus.PRESENT;
                };
                recordRepo.save(AttendanceRecord.builder()
                    .session(session).student(students.get(i)).status(status).build());
            }
        }
    }

    private void saveNotif(User recipient, String title, String message,
                           String alertType, LocalDateTime createdAt, boolean read) {
        Notification n = Notification.builder()
            .recipient(recipient).title(title).message(message).alertType(alertType)
            .channel(NotificationChannel.DASHBOARD).deliveredAt(createdAt).read(read)
            .build();
        // Override the @Builder.Default createdAt so older notifications sort correctly
        notifRepo.save(n);
        // Use a custom JPQL update to backdate createdAt since it's @updatable=false
        notifRepo.flush();
        notifRepo.backdateCreatedAt(n.getId(), createdAt);
    }

    private User mkUser(Institution inst, Role role, String name, String email, String pass, boolean mustChange) {
        return userRepo.save(User.builder().institution(inst).role(role).fullName(name).email(email)
            .password(encoder.encode(pass)).mustChangePassword(mustChange)
            .notifyEmail(true).notifyDashboard(true).build());
    }
    private Subject mkSubject(Institution inst, String name, String code, int minPct) {
        return subjectRepo.save(Subject.builder().institution(inst).name(name).code(code).minAttendancePct(minPct).build());
    }

    // ── topUp helpers (re-run guard) ────────────────────────────────────────
    private void ensureSpringfieldDemoData() {
        instRepo.findByActiveTrue().stream()
            .filter(inst -> "Springfield Academy".equalsIgnoreCase(inst.getName()))
            .findFirst()
            .ifPresent(this::topUpSpringfield);
    }
    private void topUpSpringfield(Institution inst) {
        AcademicYear ay = ayRepo.findByInstitutionIdAndActiveTrue(inst.getId()).stream()
            .findFirst()
            .orElseGet(() -> ayRepo.save(AcademicYear.builder().institution(inst)
                .label("2024-2025").startDate(LocalDate.of(2024,4,1)).endDate(LocalDate.of(2025,3,31)).active(true).build()));
        User teacher2 = ensureUser(inst, Role.TEACHER, "Priya Thapa", "teacher2@auratrack.com", "Teacher@1234");
        User teacher3 = ensureUser(inst, Role.TEACHER, "Anita Gurung", "teacher3@auratrack.com", "Teacher@1234");
        User student4 = ensureStudent(inst, "Nisha Lama", "student4@auratrack.com", "10B-02");
        User student5 = ensureStudent(inst, "Bikash Tamang", "student5@auratrack.com", "10A-03");
        User student6 = ensureStudent(inst, "Maya Adhikari", "student6@auratrack.com", "9A-01");
        User student7 = ensureStudent(inst, "Kiran Basnet", "student7@auratrack.com", "9A-02");
        User student8 = ensureStudent(inst, "Samir Poudel", "student8@auratrack.com", "10B-03");
        Subject science = ensureSubject(inst, "Science", "SCI101", 75);
        Subject english = ensureSubject(inst, "English", "ENG101", 75);
        Subject cs = ensureSubject(inst, "Computer Science", "CS101", 80);
        Subject nepali = ensureSubject(inst, "Nepali", "NEP101", 75);
        SchoolClass c10A = ensureClass(inst, ay, "10", "A", "Room 101");
        SchoolClass c10B = ensureClass(inst, ay, "10", "B", "Room 102");
        SchoolClass c9A = ensureClass(inst, ay, "9", "A", "Room 201");
        ensureAssignment(c10A, nepali, teacher3);
        ensureAssignment(c10B, science, teacher2);
        ensureAssignment(c10B, english, teacher3);
        ensureAssignment(c10B, cs, teacher2);
        ensureAssignment(c9A, science, teacher2);
        ensureEnrollment(student5, c10A);
        ensureEnrollment(student4, c10B);
        ensureEnrollment(student8, c10B);
        ensureEnrollment(student6, c9A);
        ensureEnrollment(student7, c9A);
    }
    private User ensureUser(Institution inst, Role role, String name, String email, String pass) {
        return userRepo.findByEmail(email).orElseGet(() -> mkUser(inst, role, name, email, pass, false));
    }
    private User ensureStudent(Institution inst, String name, String email, String rollNo) {
        User student = ensureUser(inst, Role.STUDENT, name, email, "Student@1234");
        if (student.getRollNumber() == null || student.getRollNumber().isBlank()) {
            student.setRollNumber(rollNo); userRepo.save(student);
        }
        return student;
    }
    private Subject ensureSubject(Institution inst, String name, String code, int minPct) {
        return subjectRepo.findByInstitutionIdAndActiveTrue(inst.getId()).stream()
            .filter(s -> name.equalsIgnoreCase(s.getName())).findFirst()
            .orElseGet(() -> mkSubject(inst, name, code, minPct));
    }
    private SchoolClass ensureClass(Institution inst, AcademicYear ay, String name, String section, String room) {
        return classRepo.findByInstitutionIdAndActiveTrue(inst.getId()).stream()
            .filter(c -> name.equals(c.getName()) && section.equalsIgnoreCase(c.getSection())).findFirst()
            .orElseGet(() -> classRepo.save(SchoolClass.builder().institution(inst).academicYear(ay).name(name).section(section).room(room).build()));
    }
    private void ensureAssignment(SchoolClass schoolClass, Subject subject, User teacher) {
        ClassSubject cs = csRepo.findBySchoolClassIdAndSubjectId(schoolClass.getId(), subject.getId())
            .orElseGet(() -> ClassSubject.builder().schoolClass(schoolClass).subject(subject).build());
        if (cs.getTeacher() == null || !cs.getTeacher().getId().equals(teacher.getId())) {
            cs.setTeacher(teacher); csRepo.save(cs);
        }
    }
    private void ensureEnrollment(User student, SchoolClass schoolClass) {
        if (!enrollRepo.existsByStudentIdAndSchoolClassIdAndActiveTrue(student.getId(), schoolClass.getId())) {
            enrollRepo.save(Enrollment.builder().student(student).schoolClass(schoolClass).build());
        }
    }
}
