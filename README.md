# AuraTrack — Online Attendance Management System
**Version 2.0** | Multi-school | Role-based | Invitation login

---

## Quick Start (3 steps)

### Step 1 — Create MySQL database
```sql
CREATE DATABASE auratrack_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Step 2 — Set your database password
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
Or set environment variable: `export DB_PASSWORD=YOUR_MYSQL_PASSWORD`

### Step 3 — Run
```bash
mvn clean spring-boot:run
```
**Open:** http://localhost:8080

Database tables are created and demo data is seeded automatically on first boot.

---

## Default Login Credentials

| Role         | Email                      | Password       | Redirects to           |
|--------------|----------------------------|----------------|------------------------|
| Super Admin  | super@auratrack.com        | Super@1234     | /super/dashboard       |
| Admin        | admin@auratrack.com        | Admin@1234     | /admin/dashboard       |
| HOD          | hod@auratrack.com          | Hod@12345      | /hod/dashboard         |
| Teacher      | teacher@auratrack.com      | Teacher@1234   | /teacher/dashboard     |
| Teacher 2    | teacher2@auratrack.com     | Teacher@1234   | /teacher/dashboard     |
| Student      | student@auratrack.com      | Student@1234   | /student/dashboard     |
| Parent       | parent@auratrack.com       | Parent@1234    | /parent/dashboard      |

> **Note:** New users created by admin receive a temporary password via simulated email.  
> Check Spring Boot logs for the `╔═══╝` bordered invitation block.

---

## Features by Role

### Admin
- Create users (Teacher, Student, Parent, HOD) with auto-generated credentials
- Manage classes, sections, academic years
- Assign teachers to subjects
- Enroll students in classes
- Process leave requests
- Generate Excel attendance reports
- View immutable audit log

### Teacher
- Mark attendance per session (Present / Absent / Late / On Leave / Duty Leave)
- Bulk mark all present or absent
- View session history and class-wise summaries
- Approve/reject correction requests
- Analytics with progress bars per student

### Student
- Subject-wise attendance dashboard with % indicators
- Red highlight when below threshold
- Apply for leave with file upload
- Track leave status

### Parent
- View linked children's attendance
- Receive low-attendance notifications
- Apply leave on behalf of children

### HOD
- Institution-wide analytics
- Export Excel reports by class/subject/date

### Super Admin
- Manage all institutions on the platform
- View all users across institutions
- Platform-wide audit log

---

## Tech Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Backend    | Spring Boot 3.2.5, Java 17             |
| Security   | Spring Security 6, BCrypt (strength 12)|
| Database   | MySQL 8, Spring Data JPA               |
| Templates  | Thymeleaf 3                            |
| CSS        | Custom portal-dashboard.css (Inter)    |
| Reports    | Apache POI 5.2.5 (Excel)               |
| Build      | Maven 3.9                              |

---

## Production Deployment

### Environment Variables
```bash
export DB_URL=jdbc:mysql://your-db-host:3306/auratrack_db?useSSL=true&serverTimezone=UTC
export DB_USERNAME=auratrack_user
export DB_PASSWORD=your-secure-password
export MAIL_USERNAME=your@gmail.com
export MAIL_PASSWORD=your-gmail-app-password
export NOTIFY_SIMULATE=false
export UPLOAD_DIR=/var/auratrack/uploads
```

### Build JAR for production
```bash
mvn clean package -DskipTests
java -jar target/auratrack.jar
```

### With Docker
```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY target/auratrack.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Nginx reverse proxy
```nginx
location / {
    proxy_pass http://localhost:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header X-Real-IP $remote_addr;
}
```

---

## Notification System

Notifications are **simulated by default** (`auratrack.notification.simulate=true`).  
Simulated notifications are logged to the console — look for the `╔═══╝` block.

To use real email, set:
```properties
auratrack.notification.simulate=false
MAIL_USERNAME=your@gmail.com
MAIL_PASSWORD=your-app-password   # Gmail App Password (not account password)
```
