-- ============================================================================
-- ACTS QR Code-Based Event Attendance Monitoring & Records Management System
-- Database Schema for MySQL / MariaDB (XAMPP / phpMyAdmin)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS `acts_attendance`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `acts_attendance`;

-- ----------------------------------------------------------------------------
-- 1. Users Table (Login, Registration, Profile & Avatar)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `user_id`       INT          NOT NULL AUTO_INCREMENT,
  `username`      VARCHAR(100) NOT NULL,
  `full_name`     VARCHAR(150) NOT NULL,
  `password`      VARCHAR(255) NOT NULL,
  `profile_image` LONGBLOB     NULL DEFAULT NULL,
  `created_at`    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uq_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Students Table (Student Master List, QR Payload & Photo)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `students` (
  `student_id`    VARCHAR(50)  NOT NULL,
  `full_name`     VARCHAR(150) NOT NULL,
  `qr_content`    VARCHAR(255) NOT NULL,
  `strand`        VARCHAR(50)  NOT NULL,
  `grade_level`   VARCHAR(30)  NOT NULL,
  `section`       VARCHAR(50)  NOT NULL,
  `profile_image` LONGBLOB     NULL DEFAULT NULL,
  `created_at`    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`student_id`),
  KEY `idx_students_filter` (`strand`, `grade_level`, `section`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Events Table (Scheduled Events & Time In/Out Cutoff Windows)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `events` (
  `event_id`       INT          NOT NULL AUTO_INCREMENT,
  `event_name`     VARCHAR(150) NOT NULL,
  `start_date`     DATE         NOT NULL,
  `end_date`       DATE         NOT NULL,
  `time_in_limit`  VARCHAR(20)  NOT NULL DEFAULT '08:00 AM',
  `time_out_limit` VARCHAR(20)  NOT NULL DEFAULT '05:00 PM',
  `created_at`     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`event_id`),
  UNIQUE KEY `uq_events_name` (`event_name`),
  KEY `idx_events_dates` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Attendance Records Table (Enrolled Students per Event + Scan Timestamps)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `attendance_records` (
  `record_id`  INT         NOT NULL AUTO_INCREMENT,
  `student_id` VARCHAR(50) NOT NULL,
  `event_id`   INT         NOT NULL,
  `status`     VARCHAR(20) NOT NULL DEFAULT '',
  `time_in`    VARCHAR(20) NOT NULL DEFAULT '',
  `time_out`   VARCHAR(20) NOT NULL DEFAULT '',
  `scanned_at` DATETIME    NULL DEFAULT NULL,
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uq_student_event` (`student_id`, `event_id`),
  KEY `idx_attendance_event` (`event_id`),
  CONSTRAINT `fk_attendance_student`
    FOREIGN KEY (`student_id`) REFERENCES `students` (`student_id`)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_attendance_event`
    FOREIGN KEY (`event_id`) REFERENCES `events` (`event_id`)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Login Logs Table (Tracks Successful & Failed Login Attempts)
--    Note: No FK on username so failed logins with unknown usernames succeed.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `login_logs` (
  `log_id`    INT          NOT NULL AUTO_INCREMENT,
  `username`  VARCHAR(100) NOT NULL,
  `status`    VARCHAR(30)  NOT NULL,
  `logged_at` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`log_id`),
  KEY `idx_login_logs_user` (`username`, `log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Action Logs Table (Audit Trail for Account, Event, Student & QR Actions)
--    Note: No FK on username so post-delete action logs succeed.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `action_logs` (
  `action_id`   INT          NOT NULL AUTO_INCREMENT,
  `username`    VARCHAR(100) NOT NULL,
  `action_name` VARCHAR(100) NOT NULL,
  `details`     TEXT         NULL,
  `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`action_id`),
  KEY `idx_action_logs_user` (`username`, `action_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Default Admin Account (matches DashboardFrame defaults)
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO `users` (`username`, `full_name`, `password`)
VALUES ('admin', 'Administrator', 'admin1234');
