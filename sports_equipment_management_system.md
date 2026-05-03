# Sports Equipment Management System

## Project Title
**Sports Equipment Management System**

---

## Stakeholders
The stakeholders of the Sports Equipment Management System are:
- Sports Administrator / Sports Head
- Store Manager
- Students
- Teachers
- Coaches
- Equipment Maintenance Staff
- University Administration
- System Administrator (IT Staff)

---

## System Scope
The Sports Equipment Management System will manage:
- Sports equipment inventory
- Student and teacher equipment requests
- Equipment issuing and returning
- Equipment availability tracking
- Equipment maintenance records
- Reports on equipment usage
- User management and system access

---

# Functional Requirements
1. The system shall allow admin to add new sports equipment to the inventory.
2. The system shall allow admin to update equipment information.
3. The system shall allow admin to remove damaged or obsolete equipment.
4. The system shall allow students and teachers to view available equipment.
5. The system shall allow students to request sports equipment.
6. The system shall allow teachers or coaches to request equipment for teams.
7. The system shall allow sports head or store manager to approve or reject equipment requests.
8. The system shall allow store manager to issue equipment to users.
9. The system shall allow users to return issued equipment.
10. The system shall automatically update equipment availability after issuing or returning.
11. The system shall allow store manager to record damaged equipment.
12. The system shall allow maintenance staff to update repair status of equipment.
13. The system shall allow admin to search equipment records.
14. The system shall allow admin to search user borrowing history.
15. The system shall generate reports of equipment usage.
16. The system shall track overdue equipment returns.
17. The system shall notify users about return deadlines.
18. The system shall allow admin to manage system users.
19. The system shall allow admin to assign roles (student, teacher, store manager, etc.).
20. The system shall maintain activity logs.

---

# Non-Functional Requirements
1. The system shall be secure using authentication and authorization.
2. The system shall respond to user requests within 2 seconds.
3. The system shall be available during university working hours.
4. The system shall support at least 150 concurrent users.
5. The system shall ensure data integrity and consistency.
6. The system shall be scalable to support additional sports facilities.
7. The system shall provide data backup and recovery.
8. The system shall have a user-friendly interface.
9. The system shall maintain system error logs.
10. The system shall protect equipment records from unauthorized access.

---

# UML Specifications

## 1. Use Case: View Equipment Availability
- **Actor:** Student / Teacher
- **Precondition:** User is logged in.
- **Postcondition:** User can see list of available equipment.
- **Main Flow:**
  1. User logs into the system.
  2. User selects **View Equipment**.
  3. System displays available sports equipment.

## 2. Use Case: Request Equipment
- **Actor:** Student / Teacher
- **Precondition:** User is registered and logged in.
- **Postcondition:** Equipment request is stored in the system.
- **Includes:** Login
- **Main Flow:**
  1. User selects equipment.
  2. User submits request.
  3. System stores request.
  4. System sends request to Sports Head / Store Manager.

## 3. Use Case: Approve Equipment Request
- **Actor:** Sports Head / Store Manager
- **Precondition:** Equipment request exists.
- **Postcondition:** Request is approved or rejected.
- **Main Flow:**
  1. Admin views pending requests.
  2. Admin approves or rejects request.
  3. System updates request status.

## 4. Use Case: Issue Equipment
- **Actor:** Store Manager
- **Precondition:** Equipment request is approved.
- **Postcondition:** Equipment is issued and inventory updated.
- **Includes:** Approve Equipment Request
- **Main Flow:**
  1. Store manager selects approved request.
  2. Store manager issues equipment.
  3. System updates inventory.

## 5. Use Case: Return Equipment
- **Actor:** Student / Teacher
- **Precondition:** Equipment is issued.
- **Postcondition:** Equipment returned and availability updated.
- **Includes:** Issue Equipment
- **Main Flow:**
  1. User returns equipment.
  2. Store manager confirms return.
  3. System updates equipment availability.

## 6. Use Case: Record Damaged Equipment
- **Actor:** Store Manager
- **Precondition:** Equipment exists in inventory.
- **Postcondition:** Damage record is stored.
- **Main Flow:**
  1. Store manager selects equipment.
  2. Store manager records damage details.
  3. System updates equipment status.

## 7. Use Case: Generate Report
- **Actor:** Admin
- **Precondition:** Equipment data exists.
- **Postcondition:** Usage report generated.
- **Main Flow:**
  1. Admin selects report type.
  2. System generates equipment usage report.

## 8. Use Case: Manage Users
- **Actor:** Admin
- **Precondition:** Admin is logged in.
- **Postcondition:** Users are updated.
- **Extends:** Assign Roles
- **Main Flow:**
  1. Admin adds / updates / deletes users.
  2. Admin assigns roles.

## 9. Use Case: Backup Data
- **Actor:** System
- **Precondition:** System running.
- **Postcondition:** Backup created.
- **Extends:** System Maintenance
- **Main Flow:**
  1. System copies data.
  2. Backup stored securely.

