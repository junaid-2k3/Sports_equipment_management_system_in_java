# Sports Equipment Management System (SEMS) — Project Documentation

---

## 1. General Overview

### What is SEMS?

SEMS is a desktop application designed for schools, colleges, and sports departments to manage their sports equipment inventory end-to-end. It replaces manual paper-based or spreadsheet-driven tracking with a structured digital workflow.

### Who Uses It?

| Role | What They Do |
|---|---|
| **Student** | Browse available equipment and submit borrowing requests |
| **Teacher** | Same as students — browse equipment and request items |
| **Coach** | Review, approve, or reject incoming equipment requests |
| **Store Manager** | Issue approved equipment to users and process returns |
| **Administrator** | Full system access — manage users, equipment, reports, and settings |

### Real-World Workflow

```
Student/Teacher submits request
        ↓
Coach reviews and approves/rejects
        ↓
Store Manager issues the equipment
        ↓
Student/Teacher returns the equipment
        ↓
Store Manager marks as returned
```

Equipment that becomes damaged can be sent for maintenance, and a full maintenance history is tracked per item.

### Key Features

- Role-based authentication with session management
- Equipment catalog with search, filter, and CRUD operations
- Equipment request submission with validation
- Approval/rejection workflow for coaches
- Issue and return tracking for store managers
- Maintenance logging with cost and notes
- Reports on equipment usage, status, and maintenance costs
- Activity audit trail for compliance
- Responsive JavaFX desktop UI with CSS styling

---

## 2. Technical Overview

### Architecture

SEMS follows a **layered architecture** combining **MVC** (Model-View-Controller) for the UI and **DAO** (Data Access Object) for data persistence:

```
┌─────────────────────────────────────────────┐
│                 View Layer                  │
│         (FXML files + CSS styling)          │
├─────────────────────────────────────────────┤
│               Controller Layer              │
│     (JavaFX controllers handle UI logic)    │
├─────────────────────────────────────────────┤
│                 Model Layer                 │
│    (Domain objects: User, Equipment, etc.)  │
├─────────────────────────────────────────────┤
│                 DAO Layer                   │
│    (SQL queries, CRUD operations on SQLite)  │
├─────────────────────────────────────────────┤
│              Utility Layer                  │
│    (DB connection, session, alerts, logger) │
└─────────────────────────────────────────────┘
```

### OOP Principles Demonstrated

| Principle | Implementation |
|---|---|
| **Inheritance** | Abstract `User` class with 5 subclasses: `Student`, `Teacher`, `Coach`, `Admin`, `StoreManager`. Each subclass sets its own role and display format. |
| **Composition** | `Equipment` owns a `List<MaintenanceRecord>` — maintenance records cannot exist without equipment. The `getMaintenanceRecords()` method lazily loads them via the DAO. |
| **Association** | `EquipmentRequest` holds `userId`, `equipmentId`, and `approvedBy` — linking requests to users and equipment through foreign keys. |
| **Encapsulation** | All model fields are private with getters/setters. DAO methods handle all SQL access — no raw queries leak into controllers. |
| **Polymorphism** | The `User.getDisplayName()` method is overridden in subclasses to format names differently per role. `UserDAO.toUser()` uses a switch on role to instantiate the correct subclass. |

### Design Patterns Used

- **MVC** — FXML views, controllers, and models are strictly separated
- **DAO** — Each entity has a dedicated DAO class that encapsulates all database operations
- **Singleton** — `SessionManager` and `DatabaseUtil` use singleton patterns for shared state
- **Observer** — JavaFX `PropertyChangeListener` and table selection listeners for reactive UI updates

### Database Schema

```
users ────────────────< equipment_requests >─────────── equipment
  │                        │                              │
  │                        │                              │
  │                        v                              v
  └────────────── activity_logs                  maintenance_records
```

**Tables:**
- `users` — id, username, password, full_name, role, email, phone, created_at, is_active
- `equipment` — id, name, category, description, total_quantity, available_quantity, condition, location, created_at
- `equipment_requests` — id, user_id, equipment_id, quantity, purpose, request_date, return_date, status, approved_by
- `maintenance_records` — id, equipment_id, reported_by, issue_description, status, reported_date, completed_date, cost, notes
- `activity_logs` — id, user_id, action, entity_type, entity_id, details, timestamp

---

## 3. Technology Stack — Justification, Pros & Cons

### Java 17 (LTS)

**Why:** Long-term support release with modern features (text blocks, records, sealed classes). The SDA assignment specifies Java, and 17 is the current stable LTS.

| Pros | Cons |
|---|---|
| Strong typing catches errors at compile time | Verbose compared to dynamically typed languages |
| Excellent IDE support (IntelliJ, Eclipse) | Larger memory footprint than Python/Node.js |
| Rich standard library | Slower development cycle (compile → run) |
| Cross-platform (write once, run anywhere) | Boilerplate-heavy for simple tasks |
| LTS means years of security updates | Requires JDK installation on end-user machines |

### JavaFX 21

**Why:** The official successor to Swing for Java desktop GUIs. Supports FXML (declarative UI), CSS styling, and hardware-accelerated rendering. Required by the assignment spec.

| Pros | Cons |
|---|---|
| FXML separates UI layout from logic | Steeper learning curve than web frameworks |
| CSS support for custom theming | Smaller community than web UI frameworks |
| Hardware-accelerated graphics | Not ideal for web/mobile deployment |
| Native desktop performance | Requires platform-specific native libraries |
| Built-in components (TableView, DatePicker, etc.) | Module system (JPMS) adds configuration complexity |

### SQLite

**Why:** Embedded, zero-configuration SQL database. Perfect for a desktop app — no separate database server needed. The entire database is a single file (`data/sems.db`).

| Pros | Cons |
|---|---|
| Zero setup — no server to install/configure | Not suited for high-concurrency multi-user scenarios |
| Single file database (easy backup/transfer) | Limited concurrent write support |
| ACID compliant | No user-level access control |
| Excellent JDBC driver support | No stored procedures or advanced SQL features |
| Tiny footprint (~500KB) | Scaling beyond single-machine is difficult |
| Ideal for desktop/single-user apps | Schema migrations must be handled manually |

### Maven

**Why:** Industry-standard build tool for Java. Handles dependency management (JavaFX, SQLite JDBC), compilation, and plugin execution (JavaFX runtime, test execution).

| Pros | Cons |
|---|---|
| Declarative dependency management | XML-based POM can be verbose |
| Convention over configuration | Less flexible than Gradle for custom builds |
| Huge ecosystem of plugins | Slow initial dependency resolution |
| Reproducible builds | Steeper learning curve for beginners |
| IDE integration (IntelliJ, Eclipse, VS Code) | Can feel heavy for small projects |

### Why This Stack as a Whole?

This combination is **optimal for a desktop assignment project** because:

1. **Zero infrastructure** — No web server, no database server, no cloud services. Everything runs locally from a single `mvn javafx:run` command.
2. **Assignment compliance** — The SDA spec requires Java, OOP principles (inheritance, composition, association), and a GUI — all satisfied natively.
3. **Self-contained distribution** — The app, database, and all dependencies can be packaged into a single runnable artifact.
4. **Type safety** — Java's strong typing prevents runtime errors that would be common in dynamic languages, making the project more robust for grading.
5. **Educational value** — Demonstrates enterprise patterns (MVC, DAO, Singleton) in a manageable scope.

### What Was NOT Used (and Why)

| Alternative | Why Not Used |
|---|---|
| **Spring Boot + Web UI** | Overkill for a desktop assignment. Requires server setup, HTTP layer, and browser. |
| **MySQL/PostgreSQL** | Requires external server installation. SQLite is embedded and zero-config. |
| **Swing** | Legacy UI toolkit. No CSS, no FXML, harder to build modern-looking interfaces. |
| **Gradle** | More flexible but unnecessary complexity. Maven is sufficient and simpler for this scope. |
| **Hibernate/JPA** | Adds ORM complexity. Direct JDBC with DAO pattern is simpler and more transparent for grading. |

---

## 4. Code Modules

### 4.1 Model Layer (`com.sems.model/`)

Domain objects that represent business entities. All use private fields with getters/setters.

| File | Purpose |
|---|---|
| `User.java` | **Abstract base class** for all user types. Contains id, username, password, fullName, email, phone, role. Abstract method `getDisplayName()` enforced on subclasses. |
| `Student.java` | Extends `User`. Sets role to `"student"`. Display format: `"Student: Name"`. |
| `Teacher.java` | Extends `User`. Sets role to `"teacher"`. Display format: `"Teacher: Name"`. |
| `Coach.java` | Extends `User`. Sets role to `"coach"`. Display format: `"Coach: Name"`. |
| `Admin.java` | Extends `User`. Sets role to `"admin"`. Display format: `"Administrator"`. |
| `StoreManager.java` | Extends `User`. Sets role to `"store_manager"`. Display format: `"Store Manager: Name"`. |
| `Equipment.java` | Represents a sports equipment item. Has id, name, category, description, total/available quantity, condition, location. Contains a `List<MaintenanceRecord>` (composition). |
| `MaintenanceRecord.java` | Tracks maintenance for a specific equipment item. Has id, equipmentId, reportedBy, issueDescription, status, dates, cost, notes. |
| `EquipmentRequest.java` | Represents a borrowing request. Links userId → equipmentId with quantity, purpose, dates, status. Has `approvedBy` foreign key. Contains computed `equipmentName` field for display. |
| `ActivityLog.java` | Audit trail entry. Records userId, action, entityType, entityId, details, timestamp. |

**OOP relationships illustrated:**

```
User (abstract)
  ├── Student
  ├── Teacher
  ├── Coach
  ├── Admin
  └── StoreManager

Equipment ◆── MaintenanceRecord   (composition: records belong to equipment)

EquipmentRequest ◇── User         (association: request belongs to a user)
EquipmentRequest ◇── Equipment    (association: request is for equipment)
```

### 4.2 DAO Layer (`com.sems.dao/`)

Each DAO class handles all database operations for one entity. Uses `DatabaseUtil.getConnection()` for connections and `PreparedStatement` to prevent SQL injection.

| File | Key Methods |
|---|---|
| `UserDAO.java` | `create()`, `findById()`, `findAll()`, `findByRole()`, `search()`, `update()`, `delete()`, `authenticate()`, `usernameExists()` |
| `EquipmentDAO.java` | `create()`, `findById()`, `findAll()`, `findAvailable()`, `search()`, `update()`, `updateAvailability()`, `delete()` |
| `RequestDAO.java` | `create()`, `findById()`, `findAll()`, `findByUserId()`, `findByEquipmentId()`, `findPending()`, `findApproved()`, `updateStatus()`, `approve()`, `reject()`, `countPending()`, `countByStatus()` |
| `MaintenanceDAO.java` | `create()`, `findById()`, `findAll()`, `findByEquipmentId()`, `findByStatus()`, `update()`, `delete()`, `getTotalCost()` |
| `LogDAO.java` | `create()`, `findAll()`, `findByUserId()`, `findByEntityType()`, `countByAction()` |
| `ReportDAO.java` | `getEquipmentUsageStats()`, `getEquipmentByStatus()`, `getMaintenanceSummary()`, `getUserActivityReport()` — aggregation queries for the Reports screen |

### 4.3 Controller Layer (`com.sems.controller/`)

JavaFX controllers that handle UI events, load data from DAOs, and update FXML views.

| File | Screen | Key Responsibilities |
|---|---|---|
| `LoginController.java` | Login screen | Authenticates user against `UserDAO`, stores session via `SessionManager`, navigates to dashboard on success |
| `DashboardController.java` | Main dashboard | Shows statistics (total equipment, pending requests, active users). Navigation hub to all other screens. Role-aware navigation buttons. |
| `EquipmentController.java` | Equipment management | Full CRUD table. Search bar. Add/Edit opens dialog. Deletes with confirmation. Auto-logs activity. |
| `EquipmentDialogController.java` | Add/Edit equipment dialog | Form validation (required fields, quantity >= 0). Create vs update mode. Called by `EquipmentController`. |
| `RequestController.java` | Submit equipment request | Two-panel layout: left shows available equipment table, right shows user's own requests. Validates quantity against availability. |
| `ApprovalController.java` | Approve/reject requests | Shows pending requests for coaches. Approve/reject buttons with confirmation dialogs. Updates request status via `RequestDAO`. |
| `IssueReturnController.java` | Issue & return equipment | Shows approved (not yet issued) and issued (pending return) requests. Issue button decrements available quantity. Return button increments it. |
| `MaintenanceController.java` | Maintenance tracking | Three-panel layout: create new record, list records, history view. Links equipment to maintenance records (composition). |
| `ReportController.java` | Reports & analytics | Usage stats table, equipment status pie data, maintenance cost summary, user activity report. Uses `ReportDAO` aggregation queries. |
| `UserManagementController.java` | User admin panel | CRUD table for all users. Add/Edit opens dialog. Role filter dropdown. Delete with confirmation. |
| `UserDialogController.java` | Add/Edit user dialog | Form with username, password, fullName, email, phone, role dropdown. Validation for duplicates and required fields. |

### 4.4 Utility Layer (`com.sems.util/`)

Shared infrastructure classes used across the application.

| File | Purpose |
|---|---|
| `DatabaseUtil.java` | Manages SQLite connection. Creates all tables on first run. Inserts seed data (default admin, demo users, equipment, sample requests). Singleton connection pattern. |
| `SessionManager.java` | Singleton that holds the currently logged-in `User`. Provides `login()`, `logout()`, `getCurrentUser()`, `isLoggedIn()` methods. |
| `AlertHelper.java` | Static helper for showing standardized JavaFX dialogs: success, error, warning, confirmation. |
| `ActivityLogger.java` | Static logger that writes to `activity_logs` table. Automatically called from controllers after CRUD operations. Methods: `logLogin()`, `logLogout()`, `logCreate()`, `logUpdate()`, `logDelete()`, `logAction()`. |

### 4.5 Entry Point & Testing

| File | Purpose |
|---|---|
| `Main.java` | JavaFX `Application` entry point. Calls `DatabaseUtil.initializeDatabase()`, loads `LoginView.fxml`, applies CSS, shows primary stage. |
| `ModuleTester.java` | Standalone test runner. 51 tests covering all DAOs, model relationships, and OOP principles. Run via `mvn exec:java -Dexec.mainClass="com.sems.ModuleTester"`. |

### 4.6 Resources

| Path | Purpose |
|---|---|
| `views/*.fxml` (11 files) | Declarative UI layouts for each screen. Each maps to a controller via `fx:controller`. |
| `styles/main.css` | Application-wide CSS theming. Styles buttons, tables, forms, dialogs, and navigation. |
| `module-info.java` | Java Platform Module System declaration. Exports packages, requires JavaFX and SQLite modules, opens packages for FXML reflection. |
| `pom.xml` | Maven build configuration. Declares JavaFX 21, SQLite JDBC 3.45.1.0, SLF4J, compiler plugin, and JavaFX Maven plugin. |

---

## 5. Important Files at a Glance

```
Rayan_project/
├── pom.xml                          # Maven build config — dependencies, plugins
├── README.md                        # Quick start guide (for users)
├── PROJECT_DOCUMENTATION.md         # ← You are here (for evaluators/reviewers)
│
├── src/main/java/
│   ├── module-info.java             # Java 9+ module declaration
│   └── com/sems/
│       ├── Main.java                # Application entry point
│       ├── ModuleTester.java        # 51 test cases
│       │
│       ├── model/                   # 10 domain model files
│       │   ├── User.java            # Abstract base — inheritance root
│       │   ├── {Student,Teacher,Coach,Admin,StoreManager}.java  # Subclasses
│       │   ├── Equipment.java       # Core entity — composition owner
│       │   ├── MaintenanceRecord.java  # Composition child
│       │   ├── EquipmentRequest.java   # Association hub
│       │   └── ActivityLog.java     # Audit trail entity
│       │
│       ├── dao/                     # 6 data access objects
│       │   ├── UserDAO.java         # User CRUD + authentication
│       │   ├── EquipmentDAO.java    # Equipment CRUD + availability
│       │   ├── RequestDAO.java      # Request workflow (approve/reject/issue)
│       │   ├── MaintenanceDAO.java  # Maintenance records
│       │   ├── LogDAO.java          # Activity logs
│       │   └── ReportDAO.java       # Aggregation/reporting queries
│       │
│       ├── controller/              # 11 FXML controllers
│       │   ├── LoginController.java        # Authentication
│       │   ├── DashboardController.java    # Hub/navigation
│       │   ├── EquipmentController.java    # Equipment CRUD
│       │   ├── EquipmentDialogController.java  # Equipment form
│       │   ├── RequestController.java      # Submit requests
│       │   ├── ApprovalController.java     # Approve/reject
│       │   ├── IssueReturnController.java  # Issue & return flow
│       │   ├── MaintenanceController.java  # Maintenance tracking
│       │   ├── ReportController.java       # Reports/analytics
│       │   ├── UserManagementController.java  # Admin user CRUD
│       │   └── UserDialogController.java   # User form
│       │
│       └── util/                    # 4 utility classes
│           ├── DatabaseUtil.java    # DB init + seed data
│           ├── SessionManager.java  # Login session (singleton)
│           ├── AlertHelper.java     # Dialog helper
│           └── ActivityLogger.java  # Audit logging
│
└── src/main/resources/
    ├── views/                       # 11 FXML view files
    │   ├── LoginView.fxml
    │   ├── DashboardView.fxml
    │   ├── EquipmentView.fxml
    │   ├── EquipmentDialogView.fxml
    │   ├── RequestView.fxml
    │   ├── ApprovalView.fxml
    │   ├── IssueReturnView.fxml
    │   ├── MaintenanceView.fxml
    │   ├── ReportView.fxml
    │   ├── UserManagementView.fxml
    │   └── UserDialogView.fxml
    └── styles/
        └── main.css                 # Global CSS theme
```

---

## 6. How to Navigate the Codebase

### For Grading / Evaluation

1. **OOP Inheritance** → Start at `model/User.java`, then review any subclass (e.g., `model/Student.java`)
2. **Composition** → Review `model/Equipment.java` and its `getMaintenanceRecords()` method, then `model/MaintenanceRecord.java`
3. **Association** → Review `model/EquipmentRequest.java` showing `userId`, `equipmentId`, `approvedBy` relationships
4. **DAO Pattern** → Pick any DAO file (e.g., `dao/RequestDAO.java`) to see encapsulated SQL operations
5. **MVC Pattern** → Compare any view (`views/EquipmentView.fxml`), controller (`controller/EquipmentController.java`), and model (`model/Equipment.java`)
6. **Activity Logging** → See `util/ActivityLogger.java` and its usage in controllers

### For Running

```bash
mvn clean compile          # Build
mvn javafx:run             # Launch app
mvn exec:java -Dexec.mainClass="com.sems.ModuleTester"  # Run tests
```
