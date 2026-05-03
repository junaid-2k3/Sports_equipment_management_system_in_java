# Sports Equipment Management System (SEMS)

A JavaFX desktop application for managing sports equipment inventory, equipment requests, approvals, issue/return tracking, and maintenance records. Built as an SDA (Software Development Assignment) project demonstrating core OOP principles.

## Project Overview

SEMS provides a complete workflow for sports equipment management in educational institutions:

- **Students/Teachers** browse available equipment and submit requests
- **Coaches** approve or reject equipment requests
- **Store Managers** issue and return equipment
- **Administrators** manage users, equipment, and generate reports
- **Maintenance** tracking for damaged or serviced equipment

### Key Features

| Module | Description |
|---|---|
| **Authentication** | Role-based login (Admin, Student, Teacher, Coach, Store Manager) |
| **Dashboard** | Overview with statistics and quick navigation |
| **Equipment Management** | CRUD operations for sports equipment inventory |
| **Equipment Requests** | Submit requests for available equipment |
| **Approval Workflow** | Coaches approve or reject pending requests |
| **Issue & Return** | Store managers issue approved equipment and process returns |
| **Maintenance** | Log and track equipment maintenance records |
| **Reports** | Generate usage, status, and maintenance reports |
| **User Management** | Admin panel for managing system users |
| **Activity Logging** | Automatic audit trail for all CRUD operations |

### OOP Design

- **Inheritance**: Abstract `User` class with 5 subclasses (`Student`, `Teacher`, `Coach`, `Admin`, `StoreManager`)
- **Composition**: `Equipment` contains a list of `MaintenanceRecord` objects
- **Association**: `EquipmentRequest` links to both `User` (requester/approver) and `Equipment`

### Architecture

- **Pattern**: MVC + DAO (Data Access Object)
- **Database**: SQLite (embedded, auto-created on first run)
- **UI**: JavaFX with FXML views and CSS styling
- **Build**: Maven

## Requirements

- **Java 17** or higher
- **Maven 3.6+**
- **JavaFX 21** (downloaded automatically by Maven)

## Compile & Run

### Option 1: Terminal (Recommended)

```bash
# Navigate to project directory
cd Rayan_project

# Clean and compile
mvn clean compile

# Run the application
mvn javafx:run
```

### Option 2: IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA
2. Open the **Maven** tool window (View → Tool Windows → Maven)
3. Expand `sports-equipment-management` → `Plugins` → `javafx`
4. Double-click `javafx:run`

Or create a Run Configuration:
- **Run** → **Edit Configurations** → **+** → **Maven**
- Working directory: `Rayan_project`
- Command line: `javafx:run`

### Option 3: Run Tests

```bash
mvn exec:java -Dexec.mainClass="com.sems.ModuleTester"
```

## Default Login Credentials

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Administrator |
| `store_usman` | `store123` | Store Manager |
| `coach_fahad` | `coach123` | Coach |
| `ahmed` | `student123` | Student |
| `sara` | `student123` | Student |

## Seed Data

On first run, the database is populated with sample data:

- **5 Equipment items**: Footballs, Cricket Bats, Basketballs, Tennis Rackets, Volleyballs
- **5 Users**: Admin, Store Manager, Coach, 2 Students
- **6 Equipment Requests** with varying statuses:
  - 3 **approved** requests (ready for issue/return testing)
  - 2 **pending** requests (ready for approval/rejection testing)
  - 1 **rejected** request

> Note: Seed data is only inserted on a fresh database. Delete `data/sems.db` to reset.

## Project Structure

```
src/main/java/com/sems/
├── Main.java                    # Application entry point
├── model/                       # Domain models (User, Equipment, etc.)
├── dao/                         # Data Access Objects
├── controller/                  # JavaFX FXML controllers
└── util/                        # Utilities (DB, Session, Alerts, Logging)

src/main/resources/
├── views/                       # FXML view files
└── styles/                      # CSS stylesheets
```

## Database

SQLite database is auto-created at `data/sems.db` on first launch. To reset all data:

```bash
rm data/sems.db
mvn javafx:run
```
