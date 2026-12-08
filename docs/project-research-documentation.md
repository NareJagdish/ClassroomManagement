# College Timetable and Classroom/Lab Booking System

## 1. Document purpose and evidence boundary

This document describes the current implementation in the repository to support a project report or research paper. It summarizes implemented software behavior; it is not an independent usability, performance, or security evaluation. Any claims about measured improvement, user satisfaction, scalability, or production readiness require separate evidence and should not be inferred from feature implementation alone.

The project is a web-based system for managing college academic structure, recurring lecture and practical schedules, dated teaching sessions, classroom/lab availability, and staff bookings.

## 2. Abstract

Colleges coordinate academic schedules across departments, programs, study years, semesters, teaching staff, classrooms, and practical laboratories. When this coordination is performed using disconnected documents or manual processes, it can be difficult to identify schedule conflicts and current room availability. This project implements a web-based College Timetable and Classroom/Lab Booking System to centralize these operations. Administrators maintain academic master data and create lecture and practical schedules. Recurring weekly templates are expanded into dated sessions over semester date ranges. Teaching staff can view their own daily schedules, release eligible sessions, and request classroom or laboratory bookings. Non-teaching staff can inspect resource availability. The backend is implemented as a Java/Spring Boot REST API using Spring Security, JWT authentication, JPA, and MySQL; the frontend is a React single-page application. Conflict checks are applied to overlapping schedules and active bookings, and selected actions are recorded in an audit log. The current implementation provides a functional basis for evaluating timetable management and resource booking workflows. Quantitative effectiveness and usability results remain to be established through a controlled evaluation.

## 3. Problem statement

Academic scheduling is a resource coordination problem. A timetable entry must associate a teacher, subject, stream/study year, semester, day, time, and room or laboratory. The same teacher, student cohort, and physical resource cannot be assigned to incompatible activities at the same time. Separately, a teacher may need to reserve an unused room or lab for a particular date and time. A recurring timetable and a one-off reservation therefore need distinct representations, while still participating in compatible availability checks.

The project addresses this coordination problem through a shared system that stores academic master data, recurring schedule templates, dated sessions, bookings, and release states in one application.

## 4. Aim and objectives

### Aim

To implement a web-based system that supports college timetable administration and classroom/laboratory availability and booking for staff.

### Objectives

1. Represent departments, staff, programs/streams, study years, courses/subjects, academic years, semesters, classrooms, and practical labs.
2. Provide role-aware authentication for administrators, teaching staff, and non-teaching staff.
3. Allow administrators to create teaching/practical assignments and recurring schedules.
4. Generate dated lecture and practical sessions within configured semester dates.
5. Detect overlapping teacher, cohort, room/lab, and booking conflicts.
6. Allow teaching staff to inspect their own schedule and release eligible future sessions.
7. Allow teaching staff to book available classrooms or labs for a specific date and time.
8. Provide non-teaching staff with a read-only availability view.
9. Record important operations such as bookings, releases, cancellations, and staff status changes.

## 5. Scope and user roles

### Administrator

- Manages staff status and academic/master data.
- Maintains departments, subjects, streams, study years, academic years, semesters, classrooms, and practical labs.
- Creates teaching and practical assignments.
- Creates weekly lecture schedules and practical schedules, and generates dated sessions.
- Has administrative visibility across the system's schedule and booking data.

### Teaching staff

- Registers using the teaching role; a new account is initially inactive.
- Signs in and, once active, views their own date-specific lecture and practical sessions.
- Books a classroom or practical lab for a specific date/time without a separate approval step.
- Releases their own eligible future dated sessions and active bookings.
- Views their own bookings and schedule items in the teacher dashboard.

### Non-teaching staff

- Signs in after the account has been activated by an administrator.
- Uses the availability view to inspect classrooms and labs for a requested date and time.
- Does not create bookings through the supported booking service.

### Out of scope in the current implementation

- Student accounts and student-facing timetable views.
- Automated timetable optimization or recommendation.
- Email/SMS notifications.
- Online password reset.
- Attendance, grading, or course-content management.
- A production deployment pipeline or a documented operational backup/recovery process.

## 6. System architecture

```text
Browser
  React + Vite user interface
  React Router protected pages
  Axios API service with bearer token
            |
            | HTTP/JSON REST
            v
Spring Boot application
  Controllers -> Services -> Repositories
  Spring Security + JWT filter
  Bean Validation and domain checks
            |
            | Spring Data JPA
            v
        MySQL database
```

The backend separates HTTP controllers, business services, repositories, entities, DTOs, security code, and configuration under `backend/classroom-management/src/main/java/com/classroom/management/`. The frontend separates pages, reusable components, and API services under `frontend/classroom-frontend/src/`.

The project uses MySQL through Spring Data JPA. Entity primary keys use system-generated identity values. Relationships are generally stored as scalar ID fields such as `staffId`, `semesterId`, and `classroomId`; the current model does not consistently express these as JPA object associations.

## 7. Data model and relationships

```text
Department
  ├── Staff
  └── Program (displayed as a Stream)
        └── ProgramYear (displayed as a Study Year)

AcademicYear (calendar-year range, e.g. 2025–2026)
  └── Semester (semester number and date range)

Staff + ProgramYear + Course + Semester
  └── TeachingAssignment
        └── WeeklySchedule + Classroom
              └── ClassSession (dated occurrence)

Staff + ProgramYear + Course + Semester
  └── PracticalAssignment
        └── PracticalSchedule + PracticalLab
              └── PracticalSession (dated occurrence)

Staff + Classroom XOR PracticalLab + Course + ProgramYear
  └── Booking (one-off reservation)

SessionRelease -> released ClassSession or PracticalSession
AuditLog       -> actor and description of a recorded action
```

### Main entities

| Entity | Purpose |
|---|---|
| `Department` | Organizational department associated with staff and programs. |
| `Staff` | Staff identity, unique employee code, email, phone, password hash, role, department, and active status. |
| `Program` | Stream/program such as BSc, BCA, MSc, or MCA. |
| `ProgramYear` | Study year within a program, such as FY, SY, or TY. |
| `Course` | Subject/course with a code, name, credits, type, and status. Course type distinguishes theory, practical, and both. |
| `AcademicYear` | Named calendar-year period with start/end dates. |
| `Semester` | Semester number and its date range within an academic year. |
| `Classroom` | Classroom number, building, floor, capacity, and status. |
| `PracticalLab` | Lab code/name, building, floor, capacity, and status. |
| `TeachingAssignment` | Links a teaching staff member with a study year, subject, and semester. |
| `WeeklySchedule` | Recurring weekday/time/classroom template for a teaching assignment. |
| `ClassSession` | Dated lecture occurrence generated from a weekly schedule, with status. |
| `PracticalAssignment` | Links a teaching staff member with a study year, subject, and semester for practical teaching. |
| `PracticalSchedule` | Recurring weekday/time/lab template for a practical assignment. |
| `PracticalSession` | Dated practical occurrence generated from a practical schedule, with status. |
| `Booking` | One-off date/time reservation for either a classroom or practical lab. |
| `SessionRelease` | Release record associated with a lecture or practical session. |
| `AuditLog` | Action name, actor, affected entity, description, and timestamp. |

`AcademicYear` means the college calendar year; `ProgramYear` means the learner's year within a stream. These are separate concepts in the database and user interface.

## 8. Core workflows and business rules

### 8.1 Registration and login

1. Registration accepts name, email, phone, password, department, and either `TEACHING` or `NON_TEACHING`.
2. Validation requires a valid email, a 10-digit phone number, and a password of at least eight characters.
3. Passwords are encoded with BCrypt before persistence.
4. The registration API sets the new staff member to `NON_ACTIVE`; `ADMIN` is excluded from the registration role validation.
5. Login authenticates credentials and returns a JWT and staff details.
6. Requests with a bearer token are checked against the staff record and active status.

### 8.2 Recurring lecture timetable

An administrator creates a teaching assignment for a staff member, subject, study year, and semester. One or more weekly schedule rows define the weekday, time range, and classroom. This permits different times on different days and multiple schedule rows for the same assignment.

For each template, generation iterates over the linked semester's inclusive start/end dates, selects dates matching its weekday, and creates a dated `ClassSession` if one does not already exist. The recurring template remains distinct from the generated occurrences.

### 8.3 Practical timetable

Practical scheduling follows the same pattern but uses a practical assignment and practical lab. A lecture uses a classroom; a practical uses a lab. The recurring schedule is converted into dated practical sessions within the semester range.

### 8.4 Conflict checking

The system checks time overlap using the standard interval condition:

```text
existingStart < requestedEnd AND existingEnd > requestedStart
```

Conflict checks cover:

- The same teacher at overlapping times.
- The same program year/cohort at overlapping times.
- The same classroom or lab at overlapping times.
- Cross-conflicts between lecture and practical templates/sessions for shared teachers and program years.
- Active bookings (`PENDING` or `CONFIRMED`) on the requested resource.

The booking service locks the selected classroom or lab during validation and persistence, then rechecks conflicts. This reduces the risk of simultaneous requests reserving the same resource. The browser's availability result is advisory; the server repeats the validation when the booking is submitted.

### 8.5 Releasing and deleting

Releasing a dated lecture or practical changes that occurrence's status; the recurring schedule is not changed. Releasing a booking changes the booking status and makes it no longer count as an active reservation. Deleting a recurring schedule cancels its scheduled dated occurrences rather than leaving them active as orphaned timetable entries.

A released lecture and a separate booking are different records. Releasing one does not release the other.

### 8.6 Availability

The availability endpoint accepts a date, start time, and end time and returns active classrooms and practical labs with an availability flag. Scheduled sessions and active bookings that overlap the requested interval make the resource unavailable. The teacher booking form calls this endpoint after the teacher enters a valid date/time interval, then displays selectable resources marked available.

### 8.7 Audit trail

The system records key actions including booking creation/release/cancellation and staff status changes. Audit records are available through administrator-protected API endpoints.

## 9. REST API overview

All backend endpoints use the `/api` prefix.

| Area | Base path | Primary purpose |
|---|---|---|
| Authentication | `/api/auth` | Login and registration. |
| Staff | `/api/staff` | Staff administration and status changes. |
| Academic master data | `/api/departments`, `/api/academic-years`, `/api/semesters` | Academic hierarchy and dates. |
| Program structure | `/api/programs`, `/api/program-years` | Streams/programs and study years. |
| Subjects/resources | `/api/courses`, `/api/classrooms`, `/api/practical-labs` | Subjects, rooms, and labs. |
| Assignments | `/api/teaching-assignments`, `/api/practical-assignments` | Teacher/course/cohort/semester links. |
| Recurring schedules | `/api/weekly-schedules`, `/api/practical-schedules` | Lecture and practical templates; includes session-generation actions. |
| Dated sessions | `/api/class-sessions`, `/api/practical-sessions` | Generated sessions and individual release actions. |
| Bookings | `/api/bookings` | Create, retrieve, update, release, or cancel bookings. |
| Availability | `/api/availability` | Date/time availability for classrooms and labs. |
| Teacher daily lectures | `/api/teacher/daily-schedule/lectures` | Teacher-specific lecture details for a selected date. |
| Audit | `/api/audit-logs` | Administrator view of audit records. |

The request/response behavior is implemented in the corresponding controller classes under `backend/classroom-management/src/main/java/com/classroom/management/controller/`.

## 10. Frontend functionality

The React application includes:

- Login and staff registration.
- An administrator dashboard with sidebar navigation for staff, subjects, streams, study years, semesters, timetables, classrooms, and academic-year dates.
- Admin forms for lecture/practical assignments and schedules.
- A teaching-staff dashboard with a date selector and combined lecture, practical, and personal booking cards.
- A booking form that checks date/time availability and lets the teacher select an available room or lab.
- A non-teaching availability screen.
- Role/status protected routes and sign-out controls.

The current teacher dashboard is day-oriented rather than a weekly calendar grid. The details exposed for lecture cards are richer than those for all practical-session and booking cards; some of the latter currently display a resource ID rather than full descriptive resource metadata.

## 11. Security and validation

Implemented controls include:

- BCrypt password hashing.
- JWT bearer authentication and stateless server-side sessions.
- Role restrictions in Spring Security and service-level role/ownership checks.
- Active-staff checks for operations.
- Registration validation and rejection of roles other than teaching/non-teaching.
- Booking ownership checks and prevention of user-supplied owner/status changes through booking updates.
- Conflict and time-range validations in schedule and booking services.
- Audit entries for selected state-changing operations.

Configuration includes database credentials and a JWT signing secret. Production secrets should be injected from an appropriate secret store/environment rather than committed to source control. The current CORS configuration is for local development and must be adjusted for deployment.

## 12. Technology stack

### Backend

- Java 21
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Jakarta Bean Validation
- MySQL Connector/J
- JJWT 0.12.6
- Lombok
- Maven

### Frontend

- React 19
- Vite 8
- React Router 7
- Axios
- Lucide React
- ESLint

## 13. Testing and verification

The backend has tests covering representative areas including booking lifecycle, availability calculation, schedule generation, timetable conflict repositories, session release, staff-status audit behavior, teacher schedule details, program-year behavior, and JWT authentication filtering. Test source files are under `backend/classroom-management/src/test/java/`.

The frontend provides `build` and `lint` npm scripts. During recent development, the production build and targeted lint for the teacher dashboard and booking form passed. The full frontend lint command has also reported existing errors in unrelated admin pages; those errors should be resolved and retested before describing the entire frontend as lint-clean.

Do not report performance, scalability, accuracy, user satisfaction, or error-rate results without running and documenting a suitable evaluation. A successful build or unit test is evidence of technical verification, not proof of those research outcomes.

## 14. Limitations and future work

1. **Evaluation:** Conduct usability testing with representative admins, teaching staff, and non-teaching staff; report task completion, error rates, and questionnaire results.
2. **Performance:** Measure availability-query and timetable-generation latency with realistic dataset sizes and concurrent requests.
3. **Concurrency:** Add integration tests that issue concurrent bookings for the same room/time and verify exactly one succeeds.
4. **Schedule administration:** Consider an explicit preview/validation step before persisting a recurring schedule and generating all sessions, so generation conflicts are easier to resolve.
5. **Session metadata:** Enrich practical-session and booking responses/cards with room/lab names and location rather than relying on IDs.
6. **Calendar UX:** Add a weekly calendar view and clearer navigation between recurring timetable and one-off bookings.
7. **Account lifecycle:** Add password reset, account-management recovery, and a documented secure admin provisioning process.
8. **Deployment:** Externalize secrets, configure production CORS, document database migrations, backups, logging, and deployment.
9. **Data model:** Consider explicit foreign-key/JPA relationships and database-level constraints where appropriate, after reviewing migration and compatibility requirements.
10. **Accessibility:** Test keyboard navigation, color contrast, labels, and screen-reader status announcements on all major pages.

## 15. Suggested research evaluation plan

The following is a proposal, not a result of the current codebase.

### Research questions

- **RQ1:** Does a centralized system reduce the time required to find an available classroom or lab compared with the current/manual process?
- **RQ2:** Does automated conflict validation reduce invalid or overlapping timetable and booking submissions?
- **RQ3:** Can administrators and staff complete core timetable and booking tasks with acceptable usability?
- **RQ4:** How does session-generation and availability-query latency change as the number of schedules, sessions, and bookings increases?

### Suggested method

1. Define a representative college dataset: departments, streams, study years, semesters, staff, classrooms/labs, assignments, schedules, and bookings.
2. Create a baseline process that reflects the institution's existing manual or spreadsheet workflow.
3. Give participants equivalent tasks in the baseline process and in the application, such as finding a free room, creating a weekly schedule, identifying a conflict, and releasing a future session.
4. Record task completion time, successful completion, invalid submissions, and user-reported usability.
5. Run repeatable performance tests using increasing numbers of dated sessions and bookings.
6. Document test environment, dataset, participant roles/count, task scripts, measurement definitions, and analysis method.
7. Report limitations and avoid generalizing results beyond the tested context.

### Useful measures

| Measure | Example operational definition |
|---|---|
| Task completion time | Time from task start to correct completion, in seconds. |
| Task success rate | Successfully completed attempts divided by total attempts. |
| Conflict rejection accuracy | Correctly rejected known conflicting submissions divided by all known conflicting submissions. |
| False rejection rate | Non-conflicting submissions rejected divided by all known non-conflicting submissions. |
| Availability latency | Time from API request to complete response, summarized with median and percentile values. |
| Generation latency | Time required to generate sessions for a defined semester/template dataset. |
| Usability | A named and consistently administered usability instrument; include scoring and participant details. |

## 16. Suggested research-paper structure

1. **Title:** A Web-Based College Timetable and Classroom/Laboratory Booking System with Conflict Validation.
2. **Abstract:** Summarize the problem, objectives, implementation approach, evaluation method, and measured results. Add results only after evaluation.
3. **Introduction:** Explain college scheduling/resource challenges and the motivation for the system.
4. **Related Work:** Review timetable scheduling, room allocation, resource reservation, and role-based academic systems using verified scholarly sources.
5. **Problem Definition and Objectives:** State the coordination problem, constraints, users, and project objectives.
6. **System Analysis and Design:** Present requirements, architecture, data model, role permissions, and workflow diagrams.
7. **Implementation:** Explain the Spring Boot API, React client, MySQL persistence, JWT security, session generation, booking, and conflict validation.
8. **Testing and Evaluation:** Describe unit/integration tests and any user/performance studies, including environment and methodology.
9. **Results and Discussion:** Present collected measurements, interpret them, compare with baseline, and discuss threats to validity.
10. **Limitations and Future Work:** Use the limitations listed above and add findings from evaluation.
11. **Conclusion:** Summarize only what the implementation and collected evidence support.
12. **References:** Cite verified academic and technical sources using the publication's required citation style.

## 17. Implementation reference map

| Concern | Source location |
|---|---|
| Backend dependencies and Java version | `backend/classroom-management/pom.xml` |
| Security filter chain and endpoint policy | `backend/classroom-management/src/main/java/com/classroom/management/config/SecurityConfig.java` |
| JWT validation and active-status enforcement | `backend/classroom-management/src/main/java/com/classroom/management/security/JwtAuthenticationFilter.java` |
| Staff registration and login controllers | `backend/classroom-management/src/main/java/com/classroom/management/controller/AuthController.java` |
| Weekly schedule/session generation | `backend/classroom-management/src/main/java/com/classroom/management/service/WeeklyScheduleServiceImpl.java` |
| Practical schedule/session generation | `backend/classroom-management/src/main/java/com/classroom/management/service/PracticalScheduleServiceImpl.java` |
| Booking conflicts and lifecycle | `backend/classroom-management/src/main/java/com/classroom/management/service/BookingServiceImpl.java` |
| Room/lab availability | `backend/classroom-management/src/main/java/com/classroom/management/service/AvailabilityService.java` |
| Teacher lecture detail response | `backend/classroom-management/src/main/java/com/classroom/management/service/TeacherScheduleService.java` |
| Frontend routes | `frontend/classroom-frontend/src/App.jsx` |
| Teacher dashboard and cards | `frontend/classroom-frontend/src/pages/teacher/TeacherDashboard.jsx` |
| Teacher booking and availability flow | `frontend/classroom-frontend/src/pages/teacher/BookingForm.jsx` |
