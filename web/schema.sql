-- =============================================================================
-- ADBMS PRACTICAL PROJECT: STUDENT COMPLAINT MANAGEMENT SYSTEM
-- Course: 26MCD1L211 - Advanced Database Management System Practical
-- Database Script: Complete DDL, DML, Views, Procedures & Transactions
-- =============================================================================

CREATE DATABASE IF NOT EXISTS student_complaint_db;
USE student_complaint_db;

-- =============================================================================
-- PHASE 1 & 2: DDL (DATA DEFINITION LANGUAGE & CONSTRAINTS)
-- Relational Schema normalized up to 3NF
-- =============================================================================

-- Drop tables in reverse dependency order for clean recreation if needed
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS resolutions;
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS departments;

-- 1. Departments Table
CREATE TABLE departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_code VARCHAR(10) NOT NULL UNIQUE,
    dept_name VARCHAR(100) NOT NULL,
    head_of_dept VARCHAR(100) NOT NULL,
    contact_email VARCHAR(100) NOT NULL UNIQUE,
    office_location VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Complaint Categories Table
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(80) NOT NULL UNIQUE,
    default_department_id INT NOT NULL,
    sla_hours INT NOT NULL DEFAULT 48,
    priority_level ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    description TEXT,
    CONSTRAINT fk_cat_dept FOREIGN KEY (default_department_id) 
        REFERENCES departments(department_id) ON DELETE CASCADE,
    CONSTRAINT chk_sla_positive CHECK (sla_hours > 0)
) ENGINE=InnoDB;

-- 3. Students Table
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    department_id INT NOT NULL,
    semester INT NOT NULL,
    hostel_resident BOOLEAN DEFAULT FALSE,
    hostel_block VARCHAR(20) DEFAULT NULL,
    room_no VARCHAR(10) DEFAULT NULL,
    account_password VARCHAR(100) NOT NULL DEFAULT 'student123',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stud_dept FOREIGN KEY (department_id) 
        REFERENCES departments(department_id) ON DELETE RESTRICT,
    CONSTRAINT chk_sem_range CHECK (semester BETWEEN 1 AND 8)
) ENGINE=InnoDB;

-- 4. Staff / Grievance Redressal Officers Table
CREATE TABLE staff (
    staff_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    department_id INT NOT NULL,
    role ENUM('ADMIN', 'GRIEVANCE_OFFICER', 'TECHNICIAN', 'DEAN') DEFAULT 'GRIEVANCE_OFFICER',
    account_password VARCHAR(100) NOT NULL DEFAULT 'officer123',
    is_active BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_staff_dept FOREIGN KEY (department_id) 
        REFERENCES departments(department_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Complaints Table (Core Entity)
CREATE TABLE complaints (
    complaint_id INT AUTO_INCREMENT PRIMARY KEY,
    tracking_id VARCHAR(30) NOT NULL UNIQUE,
    student_id INT NOT NULL,
    category_id INT NOT NULL,
    department_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    status ENUM('PENDING', 'IN_PROGRESS', 'RESOLVED', 'REJECTED') DEFAULT 'PENDING',
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    assigned_staff_id INT DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expected_resolution_date DATETIME,
    CONSTRAINT fk_comp_student FOREIGN KEY (student_id) 
        REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_comp_category FOREIGN KEY (category_id) 
        REFERENCES categories(category_id) ON DELETE RESTRICT,
    CONSTRAINT fk_comp_department FOREIGN KEY (department_id) 
        REFERENCES departments(department_id) ON DELETE RESTRICT,
    CONSTRAINT fk_comp_staff FOREIGN KEY (assigned_staff_id) 
        REFERENCES staff(staff_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Resolutions Table
CREATE TABLE resolutions (
    resolution_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL UNIQUE,
    resolved_by_staff_id INT NOT NULL,
    resolution_summary TEXT NOT NULL,
    resolved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    student_rating INT DEFAULT NULL,
    student_feedback TEXT,
    rated_at TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT fk_res_complaint FOREIGN KEY (complaint_id) 
        REFERENCES complaints(complaint_id) ON DELETE CASCADE,
    CONSTRAINT fk_res_staff FOREIGN KEY (resolved_by_staff_id) 
        REFERENCES staff(staff_id) ON DELETE RESTRICT,
    CONSTRAINT chk_rating_range CHECK (student_rating IS NULL OR (student_rating BETWEEN 1 AND 5))
) ENGINE=InnoDB;

-- 7. Audit & Transaction Logs Table (Phase 4 Data Integrity)
CREATE TABLE audit_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30),
    performed_by VARCHAR(100) NOT NULL,
    log_details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_comp FOREIGN KEY (complaint_id) 
        REFERENCES complaints(complaint_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =============================================================================
-- PHASE 2: DML (DATA PREPARATION & REAL-WORLD DATASETS)
-- =============================================================================

-- Departments
INSERT INTO departments (dept_code, dept_name, head_of_dept, contact_email, office_location) VALUES
('CSIT', 'Computer Science & Information Technology', 'Dr. Ramesh Sharma', 'hod.cs@university.edu', 'Block A, 3rd Floor'),
('MECH', 'Mechanical & Civil Engineering', 'Dr. Suresh Verma', 'hod.mech@university.edu', 'Block B, 1st Floor'),
('HOST', 'Hostel & Residential Facilities', 'Col. Rajiv Mathur (Chief Warden)', 'warden@university.edu', 'Hostel Admin Complex'),
('FIN', 'Accounts, Fees & Financial Aid', 'Ms. Priya Nambiar (Finance Officer)', 'accounts@university.edu', 'Admin Building, Ground Floor'),
('NETW', 'IT Infrastructure & Campus Network', 'Mr. Amit Saxena (Network Admin)', 'ithelpdesk@university.edu', 'Central Library, Server Wing'),
('EXAM', 'Examination Cell & Academic Records', 'Dr. K. S. Venkatesh (Controller of Exams)', 'examcell@university.edu', 'Admin Building, 2nd Floor');

-- Categories
INSERT INTO categories (category_name, default_department_id, sla_hours, priority_level, description) VALUES
('Hostel Room Maintenance', 3, 24, 'HIGH', 'Electrical, plumbing, bed, fan, or water supply complaints in hostel rooms'),
('Mess & Cafeteria Food Quality', 3, 12, 'CRITICAL', 'Hygiene, uncooked food, delayed service, or drinking water issues'),
('Lab Equipment & PC Fault', 1, 48, 'MEDIUM', 'Hardware malfunction, monitor failure, OS crash, or projector issues in labs'),
('Campus WiFi & Internet Outage', 5, 24, 'HIGH', 'WiFi disconnected, slow bandwidth, portal login errors, or LAN socket damage'),
('Fee Receipt & Scholarship Discrepancy', 4, 72, 'MEDIUM', 'Fee receipt not generated, payment gateway deduplication, scholarship delay'),
('Exam Hall Ticket & Marksheet Correction', 6, 48, 'CRITICAL', 'Name misspelling on hall ticket, grade discrepancy, or re-evaluation delay'),
('Library & Course Material Access', 1, 48, 'LOW', 'Digital library credentials, missing reference books, e-journal access');

-- Staff Members
INSERT INTO staff (full_name, email, phone, department_id, role, account_password) VALUES
('Dr. Rajiv Mathur', 'warden@university.edu', '+919876500001', 3, 'GRIEVANCE_OFFICER', 'officer123'),
('Mr. Amit Saxena', 'amit.it@university.edu', '+919876500002', 5, 'TECHNICIAN', 'officer123'),
('Dr. Ramesh Sharma', 'admin@university.edu', '+919876500003', 1, 'ADMIN', 'admin123'),
('Ms. Priya Nambiar', 'priya.fin@university.edu', '+919876500004', 4, 'GRIEVANCE_OFFICER', 'officer123'),
('Dr. K. S. Venkatesh', 'exam.coe@university.edu', '+919876500005', 6, 'GRIEVANCE_OFFICER', 'officer123'),
('Dean Dr. Aruna Menon', 'dean.student@university.edu', '+919876500006', 1, 'DEAN', 'dean123');

-- Students
INSERT INTO students (roll_no, first_name, last_name, email, phone, department_id, semester, hostel_resident, hostel_block, room_no, account_password) VALUES
('26MCA001', 'Rahul', 'Sharma', 'rahul.26mca@univ.edu', '+919811223344', 1, 1, TRUE, 'Cauvery Block', 'C-304', 'student123'),
('26MCA014', 'Ananya', 'Iyer', 'ananya.26mca@univ.edu', '+919822334455', 1, 1, FALSE, NULL, NULL, 'student123'),
('26MDS008', 'Karthik', 'Nair', 'karthik.26mds@univ.edu', '+919833445566', 1, 1, TRUE, 'Ganga Block', 'G-112', 'student123'),
('25MEC042', 'Rohan', 'Patil', 'rohan.mech@univ.edu', '+919844556677', 2, 3, TRUE, 'Cauvery Block', 'C-210', 'student123'),
('24CS089', 'Sneha', 'Mukherjee', 'sneha.cs@univ.edu', '+919855667788', 1, 5, FALSE, NULL, NULL, 'student123');

-- Complaints Dataset (Varied Priorities, Categories & Statuses)
INSERT INTO complaints (tracking_id, student_id, category_id, department_id, title, description, status, priority, assigned_staff_id, created_at, expected_resolution_date) VALUES
('GRV-2026-1001', 1, 1, 3, 'Water heater and tap leakage in room C-304', 'The geyser in bathroom 304 Cauvery block has stopped heating since 2 days, and bathroom tap is constantly dripping.', 'RESOLVED', 'HIGH', 1, '2026-10-10 09:30:00', '2026-10-11 09:30:00'),
('GRV-2026-1002', 3, 4, 5, 'Campus WiFi unreachable in Ganga Block 1st Floor', 'Students in Ganga Block 1st floor are unable to authenticate to the campus eduroam/hostel WiFi access point AP-G1.', 'IN_PROGRESS', 'HIGH', 2, '2026-10-12 11:15:00', '2026-10-13 11:15:00'),
('GRV-2026-1003', 2, 5, 4, 'Semester fee receipt double debit issue', 'Payment of Rs. 45,000 was debited twice via NetBanking on 08-Oct. The portal still shows pending status.', 'IN_PROGRESS', 'CRITICAL', 4, '2026-10-12 14:00:00', '2026-10-15 14:00:00'),
('GRV-2026-1004', 1, 3, 1, 'Desktop PC 18 in ADBMS Lab 4 monitor flicker', 'The display in Lab 4 System 18 goes blank every 3 minutes making query execution practical work impossible.', 'PENDING', 'MEDIUM', NULL, '2026-10-13 10:00:00', '2026-10-15 10:00:00'),
('GRV-2026-1005', 4, 2, 3, 'Unhygienic food serving in Hostel Mess 2', 'Dinner food was cold and serving staff were not wearing gloves or hairnets on Monday night.', 'RESOLVED', 'CRITICAL', 1, '2026-10-09 20:30:00', '2026-10-10 08:30:00'),
('GRV-2026-1006', 5, 6, 6, 'Spelling mistake in Mid-Term Hall Ticket name', 'My surname is printed as Mukerji instead of Mukherjee on the official university portal hall ticket.', 'PENDING', 'CRITICAL', 5, '2026-10-13 08:45:00', '2026-10-15 08:45:00');

-- Resolutions
INSERT INTO resolutions (complaint_id, resolved_by_staff_id, resolution_summary, resolved_at, student_rating, student_feedback, rated_at) VALUES
(1, 1, 'Plumber and electrician inspected C-304. Replaced thermostat coil in geyser and replaced rubber washer in tap.', '2026-10-10 16:45:00', 5, 'Quick fix! Both geyser and tap are working properly now.', '2026-10-10 18:00:00'),
(5, 1, 'Chief Warden conducted surprise inspection of Mess 2. Vendor issued strict memo, penalized Rs. 5000, and required mandatory hairnets and heat warmers.', '2026-10-10 10:00:00', 4, 'Satisfied with warden immediate response and penalty.', '2026-10-10 11:30:00');

-- Audit Logs
INSERT INTO audit_logs (complaint_id, action_type, previous_status, new_status, performed_by, log_details) VALUES
(1, 'SUBMISSION', NULL, 'PENDING', 'Rahul Sharma (Student)', 'Initial complaint ticket created via Student Portal.'),
(1, 'ASSIGNMENT', 'PENDING', 'IN_PROGRESS', 'System Auto-Router', 'Assigned to Dr. Rajiv Mathur based on Hostel category.'),
(1, 'RESOLUTION', 'IN_PROGRESS', 'RESOLVED', 'Dr. Rajiv Mathur (Warden)', 'Issue resolved and verified by hostel technician.'),
(2, 'SUBMISSION', NULL, 'PENDING', 'Karthik Nair (Student)', 'Initial complaint ticket created via Student Portal.'),
(2, 'ASSIGNMENT', 'PENDING', 'IN_PROGRESS', 'Dr. Ramesh Sharma (Admin)', 'Assigned to Mr. Amit Saxena for AP hardware check.'),
(3, 'SUBMISSION', NULL, 'PENDING', 'Ananya Iyer (Student)', 'Initial complaint ticket created with bank transaction ID.');

-- =============================================================================
-- PHASE 3: ADVANCED DATA QUERYING, VIEWS & STORED PROCEDURES
-- =============================================================================

-- View 1: Complete Active Complaints Dashboard (Joins 5 Tables)
CREATE OR REPLACE VIEW vw_active_complaints AS
SELECT 
    c.complaint_id,
    c.tracking_id,
    c.title,
    c.priority,
    c.status,
    c.created_at,
    c.expected_resolution_date,
    CONCAT(s.first_name, ' ', s.last_name) AS student_name,
    s.roll_no,
    s.email AS student_email,
    cat.category_name,
    d.dept_name AS target_department,
    COALESCE(st.full_name, 'Unassigned') AS assigned_officer,
    CASE 
        WHEN c.status = 'RESOLVED' THEN 'COMPLETED'
        WHEN NOW() > c.expected_resolution_date THEN 'BREACHED (OVERDUE)'
        ELSE 'WITHIN_SLA'
    END AS sla_status
FROM complaints c
INNER JOIN students s ON c.student_id = s.student_id
INNER JOIN categories cat ON c.category_id = cat.category_id
INNER JOIN departments d ON c.department_id = d.department_id
LEFT JOIN staff st ON c.assigned_staff_id = st.staff_id;

-- View 2: Department-wise SLA & Performance Analytics
CREATE OR REPLACE VIEW vw_department_performance AS
SELECT 
    d.department_id,
    d.dept_code,
    d.dept_name,
    COUNT(c.complaint_id) AS total_complaints,
    SUM(CASE WHEN c.status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN c.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) AS in_progress_count,
    SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_count,
    SUM(CASE WHEN c.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_count,
    ROUND(AVG(r.student_rating), 2) AS avg_satisfaction_rating,
    ROUND((SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) / NULLIF(COUNT(c.complaint_id), 0)) * 100, 1) AS resolution_rate_pct
FROM departments d
LEFT JOIN complaints c ON d.department_id = c.department_id
LEFT JOIN resolutions r ON c.complaint_id = r.complaint_id
GROUP BY d.department_id, d.dept_code, d.dept_name;

-- Stored Procedure 1: Safe Complaint Registration with Audit Logging
DELIMITER //
CREATE PROCEDURE sp_register_complaint(
    IN p_student_id INT,
    IN p_category_id INT,
    IN p_title VARCHAR(150),
    IN p_description TEXT,
    IN p_priority VARCHAR(20),
    OUT p_tracking_id VARCHAR(30)
)
BEGIN
    DECLARE v_dept_id INT;
    DECLARE v_sla_hours INT;
    DECLARE v_exp_date DATETIME;
    DECLARE v_new_id INT;
    DECLARE v_track VARCHAR(30);

    -- Get target department and SLA from category
    SELECT default_department_id, sla_hours 
    INTO v_dept_id, v_sla_hours
    FROM categories 
    WHERE category_id = p_category_id;

    SET v_exp_date = DATE_ADD(NOW(), INTERVAL v_sla_hours HOUR);
    SET v_track = CONCAT('GRV-', YEAR(NOW()), '-', LPAD(FLOOR(RAND() * 8999 + 1000), 4, '0'));
    SET p_tracking_id = v_track;

    -- Insert complaint
    INSERT INTO complaints (tracking_id, student_id, category_id, department_id, title, description, priority, expected_resolution_date)
    VALUES (v_track, p_student_id, p_category_id, v_dept_id, p_title, p_description, p_priority, v_exp_date);

    SET v_new_id = LAST_INSERT_ID();

    -- Write to audit log
    INSERT INTO audit_logs (complaint_id, action_type, previous_status, new_status, performed_by, log_details)
    VALUES (v_new_id, 'SUBMISSION', NULL, 'PENDING', 'Student', CONCAT('Grievance registered with tracking ID: ', v_track));
END //
DELIMITER ;

-- Stored Procedure 2: Resolve Complaint with ACID Transaction
DELIMITER //
CREATE PROCEDURE sp_resolve_complaint(
    IN p_complaint_id INT,
    IN p_staff_id INT,
    IN p_summary TEXT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        -- Rollback on any failure
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- 1. Update Complaint Status
    UPDATE complaints 
    SET status = 'RESOLVED', updated_at = NOW() 
    WHERE complaint_id = p_complaint_id;

    -- 2. Insert into Resolutions Table
    INSERT INTO resolutions (complaint_id, resolved_by_staff_id, resolution_summary, resolved_at)
    VALUES (p_complaint_id, p_staff_id, p_summary, NOW())
    ON DUPLICATE KEY UPDATE 
        resolved_by_staff_id = p_staff_id,
        resolution_summary = p_summary,
        resolved_at = NOW();

    -- 3. Record Audit Trail
    INSERT INTO audit_logs (complaint_id, action_type, previous_status, new_status, performed_by, log_details)
    VALUES (p_complaint_id, 'RESOLUTION', 'IN_PROGRESS', 'RESOLVED', 'Staff Officer', p_summary);

    COMMIT;
END //
DELIMITER ;

-- =============================================================================
-- PHASE 4: TRANSACTION & ATOMICITY DEMONSTRATION SCENARIO
-- =============================================================================

-- Scenario: Reassign complaint with Savepoint & Rollback verification
DELIMITER //
CREATE PROCEDURE sp_reassign_with_savepoint(
    IN p_complaint_id INT,
    IN p_new_staff_id INT,
    IN p_should_fail BOOLEAN
)
BEGIN
    START TRANSACTION;
    
    -- Step 1: Update Assignee
    UPDATE complaints 
    SET assigned_staff_id = p_new_staff_id, status = 'IN_PROGRESS' 
    WHERE complaint_id = p_complaint_id;

    SAVEPOINT before_audit;

    -- Step 2: Attempt Audit write
    IF p_should_fail THEN
        -- Force rollback to savepoint if error simulated
        ROLLBACK TO SAVEPOINT before_audit;
        -- Log failure rollback
        ROLLBACK;
    ELSE
        INSERT INTO audit_logs (complaint_id, action_type, previous_status, new_status, performed_by, log_details)
        VALUES (p_complaint_id, 'REASSIGNMENT', 'PENDING', 'IN_PROGRESS', 'System Admin', 'Officer reassigned successfully');
        COMMIT;
    END IF;
END //
DELIMITER ;
