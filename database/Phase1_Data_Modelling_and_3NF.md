# 📘 Phase 1: Data Modelling and Relational Schema Design
**Course:** 26MCD1L211: Advanced Database Management System Practical  
**Topic:** Student Complaint Management System (Campus Grievance Redressal)  
**Evaluation:** Phase 1 (5 Marks) — CLO1 Addressed

---

## 1. Domain & Real-World Dataset Identification
The **Student Complaint Management System** is designed for university campus grievance redressal. It tracks student grievances across various administrative and academic domains (hostels, labs, network/WiFi, mess/cafeteria, exam cell, and accounts).

### Identified Entities & Primary Attributes
1. **`students`**: Represents enrolled students filing grievances.
   - `student_id` (PK), `roll_no` (Unique), `first_name`, `last_name`, `email`, `phone`, `department_id` (FK), `semester`, `hostel_resident`, `hostel_block`, `room_no`.
2. **`departments`**: Administrative and academic faculties handling issues.
   - `department_id` (PK), `dept_code` (Unique), `dept_name`, `head_of_dept`, `contact_email`, `office_location`.
3. **`categories`**: Classification of grievances with Service Level Agreements (SLA).
   - `category_id` (PK), `category_name`, `default_department_id` (FK), `sla_hours`, `priority_level`.
4. **`staff`**: Grievance redressal officers, technicians, and administrators.
   - `staff_id` (PK), `full_name`, `email`, `phone`, `department_id` (FK), `role`.
5. **`complaints`**: Core grievance tickets.
   - `complaint_id` (PK), `tracking_id` (Unique), `student_id` (FK), `category_id` (FK), `department_id` (FK), `title`, `description`, `status`, `priority`, `assigned_staff_id` (FK), `created_at`, `expected_resolution_date`.
6. **`resolutions`**: Redressal records and student satisfaction ratings.
   - `resolution_id` (PK), `complaint_id` (FK, Unique 1:1), `resolved_by_staff_id` (FK), `resolution_summary`, `resolved_at`, `student_rating` (1–5), `student_feedback`.
7. **`audit_logs`**: Immutable transaction & status transition history.
   - `log_id` (PK), `complaint_id` (FK), `action_type`, `previous_status`, `new_status`, `performed_by`, `timestamp`.

---

## 2. Entity-Relationship (ER) Design & Cardinalities

```
[students] (1) <--- (M) [complaints] (M) ---> (1) [categories]
   |                           |
   | (M:1)                     | (M:1)
   v                           v
[departments] (1) <------- [departments]
   ^
   | (1:M)
[staff] (1) <---------- (M) [complaints] (Assigned Officer)
   ^
   | (1:M)
[resolutions] (1) <---- (1:1) [complaints]
   |
   | (1:M)
[audit_logs] (M) <----- (1) [complaints]
```

### Cardinality Summary
- **Student to Complaint**: `1 : N` (One student can log multiple complaints).
- **Category to Complaint**: `1 : N` (One category can be linked to multiple complaints).
- **Department to Complaint**: `1 : N` (Each department manages multiple complaints).
- **Staff to Complaint**: `1 : N` (A staff member can be assigned multiple complaints).
- **Complaint to Resolution**: `1 : 1` (A complaint has exactly one final resolution).
- **Complaint to Audit Log**: `1 : N` (A complaint generates multiple lifecycle audit events).

---

## 3. Normalization Analysis (Up to 3NF)

### Unnormalized Form (UNF) Flaws
In an unnormalized flat record, student details, department contacts, category SLAs, and multiple updates are bundled together in a single table:
`Grievance(complaint_id, student_roll, student_name, student_dept, dept_hod, dept_email, category, sla_hours, title, status, officer_name, resolution, rating)`
- **Redundancy:** Every complaint duplicates department HOD and category SLA data.
- **Insertion Anomaly:** Cannot add a new department without having an active complaint.
- **Deletion Anomaly:** Deleting a student's only complaint deletes department records.
- **Update Anomaly:** Changing an officer's phone number requires updating hundreds of rows.

### First Normal Form (1NF)
- **Rule:** Every column contains atomic (indivisible) values; each record is uniquely identifiable by a primary key.
- **Application:** Separate multi-valued fields; composite attributes like name split into `first_name` and `last_name`. Defined explicit primary keys on all tables.

### Second Normal Form (2NF)
- **Rule:** Relation is in 1NF and contains **NO partial dependencies** (every non-prime attribute must depend on the whole candidate key).
- **Application:** Since all tables employ single-column surrogate primary keys (`complaint_id`, `student_id`, etc.), no composite key exists; therefore, **all partial functional dependencies are naturally eliminated**.

### Third Normal Form (3NF)
- **Rule:** Relation is in 2NF and contains **NO transitive functional dependencies** ($X \rightarrow Y$ and $Y \rightarrow Z$, where $Y$ is not a superkey).
- **Application:**
  - *Transitive Dependency 1:* `complaint_id -> category_id -> sla_hours`.
    *Solution:* Extracted `categories(category_id, category_name, sla_hours)` into a dedicated relation.
  - *Transitive Dependency 2:* `complaint_id -> department_id -> head_of_dept, contact_email`.
    *Solution:* Extracted `departments(department_id, dept_code, dept_name, head_of_dept, contact_email)`.
  - *Transitive Dependency 3:* `complaint_id -> resolution_id -> student_rating, student_feedback`.
    *Solution:* Decoupled into `resolutions` table.

**Conclusion:** The database is fully normalized up to **3NF**, ensuring zero data redundancy, complete referential integrity, and optimal transactional throughput.
