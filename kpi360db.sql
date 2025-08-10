CREATE database kpi360;

-- Department Table
CREATE TABLE department (
    kpi360_dept_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_dept_name VARCHAR(100) NOT NULL UNIQUE
);

-- Employee Table
CREATE TABLE employee (
    kpi360_emp_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_name VARCHAR(150) NOT NULL,
    kpi360_dept_id INT,
    kpi360_designation VARCHAR(100),
    kpi360_email VARCHAR(150) UNIQUE,
    kpi360_phone VARCHAR(20),
    kpi360_date_joined DATE DEFAULT CURRENT_DATE,
    kpi360_profile_photo BLOB,
    kpi360_password_hash VARCHAR(255) NOT NULL,
    kpi360_role ENUM('ADMIN', 'MANAGER', 'EMPLOYEE', 'HR'),
    CONSTRAINT fk_emp_dept FOREIGN KEY (kpi360_dept_id) REFERENCES department(kpi360_dept_id)
);

-- KPI Master Table
CREATE TABLE kpi_master (
    kpi_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi_name VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    weightage DECIMAL(5,2) CHECK (weightage BETWEEN 0 AND 100)
);

-- Employee KPI Assignments
CREATE TABLE employee_kpi (
    kpi360_emp_kpi_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_id INT NOT NULL,
    kpi_id INT NOT NULL,
    kpi360_target_value DECIMAL(10,2) NOT NULL,
    kpi360_achieved_value DECIMAL(10,2) DEFAULT 0,
    kpi360_period_start DATE,
    kpi360_period_end DATE,
    kpi360_last_updated DATE DEFAULT CURRENT_DATE,
    CONSTRAINT fk_ekpi_emp FOREIGN KEY (kpi360_emp_id) REFERENCES employee(kpi360_emp_id),
    CONSTRAINT fk_ekpi_kpi FOREIGN KEY (kpi_id) REFERENCES kpi_master(kpi_id)
);

-- Performance Review Table
CREATE TABLE performance_review (
    kpi360_review_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_id INT NOT NULL,
    kpi360_reviewer_id INT,
    kpi360_review_date DATE DEFAULT CURRENT_DATE,
    kpi360_comments VARCHAR(1000),
    kpi360_score DECIMAL(5,2),
    CONSTRAINT fk_pr_emp FOREIGN KEY (kpi360_emp_id) REFERENCES employee(kpi360_emp_id),
    CONSTRAINT fk_pr_reviewer FOREIGN KEY (kpi360_reviewer_id) REFERENCES employee(kpi360_emp_id)
);

-- Training & Certification Table
CREATE TABLE training (
    kpi360_training_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_id INT NOT NULL,
    kpi360_course_name VARCHAR(200) NOT NULL,
    kpi360_completion_date DATE,
    kpi360_certificate_file BLOB,
    kpi360_feedback VARCHAR(500),
    CONSTRAINT fk_training_emp FOREIGN KEY (kpi360_emp_id) REFERENCES employee(kpi360_emp_id)
);

-- Leave Tracking Table
CREATE TABLE leave_request (
    kpi360_leave_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_id INT NOT NULL,
    kpi360_leave_type ENUM('Annual', 'Sick', 'Casual'),
    kpi360_start_date DATE,
    kpi360_end_date DATE,
    kpi360_status ENUM('PENDING', 'APPROVED', 'REJECTED'),
    kpi360_applied_on DATE DEFAULT CURRENT_DATE,
    kpi360_approved_by INT,
    CONSTRAINT fk_leave_emp FOREIGN KEY (kpi360_emp_id) REFERENCES employee(kpi360_emp_id),
    CONSTRAINT fk_leave_approver FOREIGN KEY (kpi360_approved_by) REFERENCES employee(kpi360_emp_id)
);

-- Notifications Table
CREATE TABLE notification (
    kpi360_notif_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_emp_id INT NOT NULL,
    kpi360_message VARCHAR(500),
    kpi360_notif_type VARCHAR(50),
    kpi360_created_on DATE DEFAULT CURRENT_DATE,
    kpi360_is_read CHAR(1) DEFAULT 'N' CHECK (kpi360_is_read IN ('Y', 'N')),
    CONSTRAINT fk_notif_emp FOREIGN KEY (kpi360_emp_id) REFERENCES employee(kpi360_emp_id)
);

-- Audit Log Table
CREATE TABLE audit_log (
    kpi360_log_id INT AUTO_INCREMENT PRIMARY KEY,
    kpi360_action_type VARCHAR(50) NOT NULL,
    kpi360_affected_table VARCHAR(50) NOT NULL,
    kpi360_record_id INT NOT NULL,
    kpi360_changed_by INT NOT NULL,
    kpi360_change_date DATE DEFAULT CURRENT_DATE NOT NULL,
    kpi360_old_value TEXT,
    kpi360_new_value TEXT,
    CONSTRAINT fk_audit_user FOREIGN KEY (kpi360_changed_by) REFERENCES employee(kpi360_emp_id)
);


-- Department table index
CREATE INDEX idx_department_name 
    ON department (kpi360_dept_name);

-- Employee table indexes
CREATE INDEX idx_emp_dept 
    ON employee (kpi360_dept_id);
CREATE INDEX idx_emp_email 
    ON employee (kpi360_email);
CREATE INDEX idx_emp_role 
    ON employee (kpi360_role);

-- KPI Master index
CREATE INDEX idx_kpi_name 
    ON kpi_master (kpi_name);

-- Employee KPI table indexes
CREATE INDEX idx_ekpi_emp 
    ON employee_kpi (kpi360_emp_id);
CREATE INDEX idx_ekpi_kpi 
    ON employee_kpi (kpi_id);
CREATE INDEX idx_ekpi_period 
    ON employee_kpi (kpi360_period_start, kpi360_period_end);

-- Performance Review table indexes
CREATE INDEX idx_pr_emp 
    ON performance_review (kpi360_emp_id);
CREATE INDEX idx_pr_reviewer 
    ON performance_review (kpi360_reviewer_id);

-- Training table index
CREATE INDEX idx_training_emp 
    ON training (kpi360_emp_id);

-- Leave request table indexes
CREATE INDEX idx_leave_emp 
    ON leave_request (kpi360_emp_id);
CREATE INDEX idx_leave_status 
    ON leave_request (kpi360_status);

-- Notification table indexes
CREATE INDEX idx_notif_emp 
    ON notification (kpi360_emp_id);
CREATE INDEX idx_notif_read 
    ON notification (kpi360_is_read);

-- Audit log table indexes
CREATE INDEX idx_audit_table 
    ON audit_log (kpi360_affected_table);
CREATE INDEX idx_audit_record 
    ON audit_log (kpi360_record_id);
CREATE INDEX idx_audit_user 
    ON audit_log (kpi360_changed_by);
