-- =====================================================================
-- NextStep — Campus Recruitment System
-- Sample Test Data (Phase 1 / Phase 2 Idempotent)
-- Fictional companies, jobs, eligible branches, and required skills.
-- Safe to execute repeatedly without generating duplicate records.
-- =====================================================================

USE nextstep_db;

-- 1. Fictional Hiring Companies (Idempotent via UNIQUE name)
INSERT INTO companies (name, industry, email, location, website) VALUES
('Nexis Cloud Technologies', 'Cloud & DevOps', 'careers@nexiscloud.example.com', 'Bengaluru, KA', 'https://nexiscloud.example.com'),
('Apex Financial Software', 'FinTech & Banking', 'campus@apexfin.example.com', 'Mumbai, MH', 'https://apexfin.example.com'),
('Quantum Robotics Labs', 'Embedded Systems & AI', 'recruitment@quantumrobotics.example.com', 'Hyderabad, TS', 'https://quantumrobotics.example.com')
ON DUPLICATE KEY UPDATE name=name;

-- 2. Fictional Job Openings (Idempotent via NOT EXISTS guard)
-- Job 1: Junior Backend Engineer at Nexis Cloud Technologies (Requires CSE/IT, Min CGPA 7.50, 0 Backlogs, 12.00 LPA)
INSERT INTO jobs (company_id, title, description, ctc_lpa, location, min_cgpa, max_backlogs, graduation_year, status)
SELECT c.id, 'Junior Backend Engineer', 'Develop and maintain scalable REST APIs and microservices using Core Java and SQL databases.', 12.00, 'Bengaluru, KA', 7.50, 0, 2026, 'OPEN'
FROM companies c
WHERE c.name = 'Nexis Cloud Technologies'
  AND NOT EXISTS (
      SELECT 1 FROM jobs j WHERE j.company_id = c.id AND j.title = 'Junior Backend Engineer'
  )
LIMIT 1;

-- Job 2: FinTech Software Associate at Apex Financial Software (Allows CSE/IT/ECE, Min CGPA 7.00, Max 1 Backlog, 9.50 LPA)
INSERT INTO jobs (company_id, title, description, ctc_lpa, location, min_cgpa, max_backlogs, graduation_year, status)
SELECT c.id, 'Software Development Associate', 'Design high-throughput transaction processing workflows, database scripts, and financial reporting modules.', 9.50, 'Mumbai, MH', 7.00, 1, 2026, 'OPEN'
FROM companies c
WHERE c.name = 'Apex Financial Software'
  AND NOT EXISTS (
      SELECT 1 FROM jobs j WHERE j.company_id = c.id AND j.title = 'Software Development Associate'
  )
LIMIT 1;

-- Job 3: Systems & Firmware Trainee at Quantum Robotics (Allows ECE/EEE/CSE, Min CGPA 6.50, Max 2 Backlogs, 8.00 LPA)
INSERT INTO jobs (company_id, title, description, ctc_lpa, location, min_cgpa, max_backlogs, graduation_year, status)
SELECT c.id, 'Firmware & Systems Trainee', 'Build low-level controllers, real-time telemetry processing, and embedded interfaces.', 8.00, 'Hyderabad, TS', 6.50, 2, 2026, 'OPEN'
FROM companies c
WHERE c.name = 'Quantum Robotics Labs'
  AND NOT EXISTS (
      SELECT 1 FROM jobs j WHERE j.company_id = c.id AND j.title = 'Firmware & Systems Trainee'
  )
LIMIT 1;

-- 3. Normalized Eligible Branches for Jobs (Idempotent via INSERT IGNORE & UNIQUE uq_job_branch)
-- Job 1 (Nexis): CSE, IT
INSERT IGNORE INTO job_eligible_branches (job_id, branch_name)
SELECT j.id, 'Computer Science' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer'
UNION ALL
SELECT j.id, 'Information Technology' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer';

-- Job 2 (Apex): CSE, IT, ECE
INSERT IGNORE INTO job_eligible_branches (job_id, branch_name)
SELECT j.id, 'Computer Science' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate'
UNION ALL
SELECT j.id, 'Information Technology' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate'
UNION ALL
SELECT j.id, 'Electronics and Communication' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate';

-- Job 3 (Quantum): ECE, EEE, CSE
INSERT IGNORE INTO job_eligible_branches (job_id, branch_name)
SELECT j.id, 'Electronics and Communication' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee'
UNION ALL
SELECT j.id, 'Electrical and Electronics' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee'
UNION ALL
SELECT j.id, 'Computer Science' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee';

-- 4. Normalized Required Skills for Jobs (Idempotent via INSERT IGNORE & UNIQUE uq_job_skill)
-- Job 1 (Nexis Backend): Java, SQL, OOP, Git
INSERT IGNORE INTO job_required_skills (job_id, skill_name)
SELECT j.id, 'Java' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer'
UNION ALL
SELECT j.id, 'SQL' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer'
UNION ALL
SELECT j.id, 'OOP' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer'
UNION ALL
SELECT j.id, 'Git' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Nexis Cloud Technologies' AND j.title = 'Junior Backend Engineer';

-- Job 2 (Apex FinTech): Java, SQL, Problem Solving
INSERT IGNORE INTO job_required_skills (job_id, skill_name)
SELECT j.id, 'Java' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate'
UNION ALL
SELECT j.id, 'SQL' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate'
UNION ALL
SELECT j.id, 'Problem Solving' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Apex Financial Software' AND j.title = 'Software Development Associate';

-- Job 3 (Quantum Firmware): C, Java, Embedded C, Problem Solving
INSERT IGNORE INTO job_required_skills (job_id, skill_name)
SELECT j.id, 'C' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee'
UNION ALL
SELECT j.id, 'Java' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee'
UNION ALL
SELECT j.id, 'Problem Solving' FROM jobs j JOIN companies c ON j.company_id = c.id WHERE c.name = 'Quantum Robotics Labs' AND j.title = 'Firmware & Systems Trainee';

-- 5. Sample Company Events & Learning Workshops (Idempotent, open to all students)
INSERT INTO events (company_id, title, event_type, description, event_date, event_time, venue, mode, speaker, max_seats, status)
SELECT c.id, 'Cloud Native & Kubernetes Bootcamp', 'BOOTCAMP', 'Hands-on session building containerized microservices and CI/CD workflows.', '2026-12-22', '10:00 AM - 03:00 PM', 'Main Auditorium, Block A', 'ON_CAMPUS', 'Ananya Rao (Principal Cloud Architect)', 120, 'OPEN'
FROM companies c
WHERE c.name = 'Nexis Cloud Technologies'
  AND NOT EXISTS (
      SELECT 1 FROM events e WHERE e.company_id = c.id AND e.title = 'Cloud Native & Kubernetes Bootcamp'
  )
LIMIT 1;

INSERT INTO events (company_id, title, event_type, description, event_date, event_time, venue, mode, speaker, max_seats, status)
SELECT c.id, 'FinTech System Design Workshop', 'WORKSHOP', 'Learn distributed payments architecture, caching, and database indexing.', '2026-12-26', '02:00 PM - 05:00 PM', 'Seminar Hall 2 / Zoom Hybrid', 'HYBRID', 'Rohan Kulkarni (VP Engineering)', 150, 'OPEN'
FROM companies c
WHERE c.name = 'Apex Financial Software'
  AND NOT EXISTS (
      SELECT 1 FROM events e WHERE e.company_id = c.id AND e.title = 'FinTech System Design Workshop'
  )
LIMIT 1;

INSERT INTO events (company_id, title, event_type, description, event_date, event_time, venue, mode, speaker, max_seats, status)
SELECT c.id, 'AI & Edge Robotics Mini Hackathon', 'HACKATHON', '24-hour beginner-friendly hackathon on Python, Edge AI, and telemetry.', '2027-01-05', '09:00 AM - 06:00 PM', 'Innovation Lab, Ground Floor', 'ON_CAMPUS', 'Dr. Siddharth Nair (AI Lead)', 80, 'OPEN'
FROM companies c
WHERE c.name = 'Quantum Robotics Labs'
  AND NOT EXISTS (
      SELECT 1 FROM events e WHERE e.company_id = c.id AND e.title = 'AI & Edge Robotics Mini Hackathon'
  )
LIMIT 1;

INSERT IGNORE INTO event_skills (event_id, skill_name)
SELECT e.id, 'Docker' FROM events e WHERE e.title = 'Cloud Native & Kubernetes Bootcamp'
UNION ALL
SELECT e.id, 'Kubernetes' FROM events e WHERE e.title = 'Cloud Native & Kubernetes Bootcamp'
UNION ALL
SELECT e.id, 'Linux' FROM events e WHERE e.title = 'Cloud Native & Kubernetes Bootcamp';

INSERT IGNORE INTO event_skills (event_id, skill_name)
SELECT e.id, 'System Design' FROM events e WHERE e.title = 'FinTech System Design Workshop'
UNION ALL
SELECT e.id, 'Spring Boot' FROM events e WHERE e.title = 'FinTech System Design Workshop'
UNION ALL
SELECT e.id, 'SQL' FROM events e WHERE e.title = 'FinTech System Design Workshop';

INSERT IGNORE INTO event_skills (event_id, skill_name)
SELECT e.id, 'Python' FROM events e WHERE e.title = 'AI & Edge Robotics Mini Hackathon'
UNION ALL
SELECT e.id, 'Machine Learning' FROM events e WHERE e.title = 'AI & Edge Robotics Mini Hackathon'
UNION ALL
SELECT e.id, 'Git' FROM events e WHERE e.title = 'AI & Edge Robotics Mini Hackathon';
