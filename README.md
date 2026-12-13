# University-Enrollment-and-Billing-System
Refactored Java console simulation and management system for University registration, course enrollment and dropping, tuition/fee assessment, grants/stipends/discounts, payment processing, clearance checks, and role-specific administrative updates across five university roles. 

#What this Project Answers
- How does a centralized ‘UniversityRoles’ base class eliminate duplicated fields and workflows across different university roles?
- How do role-specific rules, like monthly stipends, flat research grants, active visa gates, unit load caps, and corporate discounts for each course, function smoothly under a single polymorphic interface? 
- How can runtime crashes and invalid entries be avoided by separating administrative updates into ‘Records.java’ with type-safe checks and input validation?  
- How can unit counts and billing be kept accurate by implementing a dedicated ‘Drop course’ workflow and instantaneous balance recalculation?

#Features of the System
- Polymorphic entity management: Stores RegularUndergrad, GraduateStudent, InternationalExchangeStudent, TeachingAssistant, and ExternalAuditor in a shared list typed by UniversityEntityOperations. 
- Template and hook methods in UniversityRoles: Centralizes shared identity, courses (ArrayList<Course>), totalUnits, balance, totalPaid, and cleared state while letting subclasses customize limits, eligibility, displays, and clearance rules. 
- Role-specific billing and adjustments: 
    - RegularUndergrad: 24.0-unit cap, per-unit tuition + flat miscellaneous fee, percentage discount rate (0.0 to 1.0), and clearance check.
    - GraduateStudent: 12.0-unit cap, per-unit grand tuition + lab/library fee, flat PHP research grant, and title-cased thesis topic.
    - InternationalExchangeStudent: ACTIVE / EXPIRED visa validation, enrollment and clearance gates tied to an active visa, fixed admin fee + discounted foreign surcharge (7500.0 * (1.0 - surchargeDiscountRate)), and wire/cash payment logs. 
    - TeachingAssistant: Stipend offset against gross tuition, stipend percentage increase, and non-negative monthly stipend updates. 
    - ExternalAuditor: Up to 4 units per audit course, per-course corporate discount tracking (discountedCourses) with paymentStarted lock-in, immediate recalculation on add/drop, and a non-credit Certificate of Attendance.
- Input and format validation: Enforces valid numeric bounds, course code format ([A-Z]{2,6}[0-9]{3}), ID format (\\d{4}-\\d{3,4}), and handling of NumberFormatException. 
- Menu-driven CLI: List records, register new users, enroll in and drop courses, evaluate tuition and grants, process payments, view records and clearance, and perform special administrative updates. 


#Project Structure
src/
├── UniversityLegacySystem.java       # CLI entry point, menu loop, seed data, and action handlers
├── contract/
│   └── UniversityEntityOperations.java # Polymorphic interface for registration, courses, billing, records, and clearance
├── model/
│   ├── UniversityRoles.java            # Abstract base class with shared state, hooks, enrollment, payment, and clearance flow
│   ├── RegularUndergrad.java           # Undergrad role (program, 24.0 unit cap, percentage discount)
│   ├── GraduateStudent.java            # Grad role (thesisTopic, 12.0 unit cap, flat research grant)
│   ├── InternationalExchangeStudent.java # Exchange role (homeUniversity, visaStatus, surcharge discount, visa gates)
│   ├── TeachingAssistant.java          # TA role (assignedCourse, monthlyStipend tuition offset)
│   ├── ExternalAuditor.java            # Auditor role (organization, audit courses, per-course discount, attendance record)
│   └── Course.java                     # Value object pairing courseCode and double units
└── admin/
    └── Records.java                    # Role-specific admin updates (thesis, visa, stipend) and title-case formatting

#Project Development
Phase 1: Executed the original UniversityLegacySystem and examined how each menu choice and role logic operated. Reviewed each entity type (UniversityLegacySystem, RegularUndergrad, GraduateStudent, InternationalExchangeStudent, TeachingAssistant, and ExternalAuditor) and checked how registration, course enrollment, billing, grants/stipends, and clearance worked in the legacy code. 

Phase 2: Broke down the interface by entity type, focusing on role responsibilities, thus separating the main controller flow (UniversityLegacySystem) from individual entity types (RegularUndergrad, GraduateStudent, InternationalExchangeStudent, TeachingAssistant, and ExternalAuditor). Then implemented UniversityRoles, an abstract base class with shared data and default behavior. 

Phase 3: Recorded all errors, flaws, and edge cases in the spaghetti code, including weak input validation, exposed public fields, duplicated code, rigid conditionals, unsafe casts, and missing course-drop functionality. 

Phase 4: Divided team tasks across coding, manuscript writing, and PPT creation so each part of the deliverable progressed smoothly. 

Phase 5: Core console operations like listing records, registering entities, enrolling and dropping courses, assessing billing/grants/stipends, checking clearance, and updating unique fields, along with edge cases, were all tested. The LaTeX document was also updated along with the GitHub repository. 

#Object-Oriented  Design
| Pillar | Where it is used |
| Abstraction | UniversityEntityOperations defines the operational contract, and UniversityRoles is an abstract base class providing shared workflows and customizable hooks (getMaxUnits(), canEnroll(), canClear(), getHoldMessage(), etc.). |
|  Inheritance | RegularUndergrad, GraduateStudent, InternationalExchangeStudent, TeachingAssistant, and ExternalAuditor extend UniversityRoles to inherit shared state and standard operations. |
| Polymorphism | Menu actions operate on UniversityEntityOperations references, invoking role-specific calculateTuitionOrStipend(), applyScholarshipOrGrant(), issueTranscriptOrRecord(), approveClearance(), and getListSummary(...) implementations at runtime. |
| Encapsulation | Fields in UniversityRoles and role subclasses are protected or private and accessed or updated through getters,  setters, and validation checks rather than direct public mutation. | 

#Requirements
JDK 17 or newer
No external libraries

#How to Build and Run
Run these from the folder that contains src/.

Linux / macOS / Git Bash

javac -d out $(find src -name ".java")
java -cp out UniversityLegacySystem

Windows PowerShell

javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out UniversityLegacySystem

#Expected Output and Seeded Records
Starting the program pre-loads five sample records (indices 0 to 4) and opens an interactive console menu:
- 0: Regular Undergrad (2026-001, Maria Santos, BS Information Technology)
- 1: Graduate Student (2026-002, Juan Dela Cruz, AI in Distributed Systems)
- 2: International Exchange Student (2026-003, Kenji Takahashi, Tokyo Tech, ACTIVE)
- 3: Teaching Assistant (2026-004, Elena Reyes, CS101 Intro to Programming)
- 4: External Auditor (2026-005, Carlos Mendoza, Department of Science and Tech)

Menu actions print [REG], [ENROLL], [DROP], [AUDIT], [ASSESSMENT], [GRANT], [PAYROLL], [BILLING], and [CLEARANCE] status logs directly to the console, along with [ERROR] or [WARN] messages when validation rules or bounds are triggered.

#Role Rates and Rules Summary
| Role | Unit Cap / Rule | Fee / Stipend / Discount Rule | Clearance Rule |
| Regular Undergrad | Max 24.0 units | (totalUnits * 1500.0) + 4500.0, percentage discount (0.0–1.0), minus totalPaid (clamped at 0.0) | Cleared for exams when balance <= 0 |
| Graduate Student | Max 12.0 units | (totalUnits * 2800.0) + 6000.0, minus flat PHP research grant and totalPaid (clamped at 0.0) | Cleared when balance <= 0 |
| International Exchange | Requires ACTIVE visa to enroll | 5000.0 admin fee + 7500.0 * (1.0 - surchargeDiscountRate) minus totalPaid (clamped at 0.0) | Cleared for departure/exams when balance <= 0 and visa is ACTIVE |
| Teaching Assistant | Enrolled via UniversityRoles | (totalUnits * 2800.0) + 6000.0 minus monthlyStipend (default 18000.0, percentage increase supported) and totalPaid | Cleared when balance <= 0 |
| External Auditor | 0 < units <= 4 per audit course | units * 2000.0 per course, corporate discount tracked per course (paymentStarted locks future courses), minus totalPaid | Library/Campus pass ACTIVE when balance <= 0, else SUSPENDED |

#Scope
- In Scope: Console-based registration, course enrollment and dropping, role-based tuition/fee/stipend/discount calculations, payment tracking, clearance evaluation, input validation, and special administrative updates. 
- Out of scope: Graphical user interface (GUI), database/file persistence outside of in-memory runtime records, multi-user authentication, and automated unit tests.