-- ============================================================
-- 数据库索引优化脚本
-- 基于 MyBatis Mapper 中的查询模式分析
-- ============================================================

-- users 表索引
CREATE INDEX IF NOT EXISTS idx_users_account ON users(account);
CREATE INDEX IF NOT EXISTS idx_users_stu_id ON users(stu_id);
CREATE INDEX IF NOT EXISTS idx_users_class_id ON users(class_id);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
-- 组合索引：模糊搜索常用 (role, class_id, gender)
CREATE INDEX IF NOT EXISTS idx_users_search ON users(role, class_id, gender);

-- course_selections 表索引
CREATE INDEX IF NOT EXISTS idx_cs_student ON course_selections(student_account);
CREATE INDEX IF NOT EXISTS idx_cs_course ON course_selections(course_id);
-- 唯一索引已在 (student_account, course_id) 上存在（由 INSERT ON DUPLICATE KEY 推断）
CREATE UNIQUE INDEX IF NOT EXISTS idx_cs_unique ON course_selections(student_account, course_id);

-- grades 表索引
CREATE INDEX IF NOT EXISTS idx_grades_exam ON grades(exam_id);
CREATE INDEX IF NOT EXISTS idx_grades_student ON grades(student_account);
CREATE INDEX IF NOT EXISTS idx_grades_exam_student ON grades(exam_id, student_account);

-- exams 表索引
CREATE INDEX IF NOT EXISTS idx_exams_class ON exams(class_id);
CREATE INDEX IF NOT EXISTS idx_exams_course ON exams(course_id);

-- attendance 表索引
CREATE INDEX IF NOT EXISTS idx_attendance_course ON attendance(course_id);
CREATE INDEX IF NOT EXISTS idx_attendance_student ON attendance(student_account);
CREATE INDEX IF NOT EXISTS idx_attendance_date ON attendance(date);

-- login_logs 表索引
CREATE INDEX IF NOT EXISTS idx_login_logs_account ON login_logs(account);
CREATE INDEX IF NOT EXISTS idx_login_logs_time ON login_logs(login_time);

-- announcements 表索引
CREATE INDEX IF NOT EXISTS idx_announcements_role ON announcements(target_role);

-- class_courses 表索引
CREATE INDEX IF NOT EXISTS idx_cc_class ON class_courses(class_id);
CREATE INDEX IF NOT EXISTS idx_cc_course ON class_courses(course_id);
CREATE INDEX IF NOT EXISTS idx_cc_teacher ON class_courses(teacher_account);

-- homework 表索引
CREATE INDEX IF NOT EXISTS idx_homework_course ON homework(course_id);
CREATE INDEX IF NOT EXISTS idx_homework_class ON homework(class_id);
CREATE INDEX IF NOT EXISTS idx_homework_teacher ON homework(teacher_account);

-- homework_submissions 表索引
CREATE INDEX IF NOT EXISTS idx_hs_homework ON homework_submissions(homework_id);
CREATE INDEX IF NOT EXISTS idx_hs_student ON homework_submissions(student_account);

-- audit_logs 表索引
CREATE INDEX IF NOT EXISTS idx_audit_logs_operator ON audit_logs(operator_account);
CREATE INDEX IF NOT EXISTS idx_audit_logs_time ON audit_logs(create_time);
