CREATE TABLE IF NOT EXISTS teach_attendance_session (
  Id bigint NOT NULL AUTO_INCREMENT,
  CourseId bigint NOT NULL,
  CourseName varchar(128) NOT NULL,
  CourseCode varchar(128) NOT NULL,
  Semester varchar(64) NOT NULL,
  ClassName varchar(100) NOT NULL,
  Title varchar(100) NOT NULL,
  JoinCode varchar(8) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  Status varchar(16) NOT NULL DEFAULT 'OPEN',
  StartedAt datetime NOT NULL,
  LateAt datetime NOT NULL,
  EndsAt datetime NOT NULL,
  ClosedAt datetime NULL,
  CreateBy varchar(128) NOT NULL,
  CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id),
  UNIQUE KEY uk_attendance_code (JoinCode),
  KEY idx_attendance_owner (CreateBy,Id),
  CONSTRAINT fk_attendance_course FOREIGN KEY (CourseId) REFERENCES teach_course(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课堂签到任务';

CREATE TABLE IF NOT EXISTS teach_attendance_record (
  Id bigint NOT NULL AUTO_INCREMENT,
  SessionId bigint NOT NULL,
  StudentId bigint NOT NULL,
  StudentNo varchar(32) NOT NULL,
  StudentName varchar(64) NOT NULL,
  ClassName varchar(100) NOT NULL,
  Status varchar(16) NOT NULL DEFAULT 'pending',
  SignedAt datetime NULL,
  Source varchar(16) NULL,
  Remark varchar(500) NULL,
  UpdatedBy varchar(128) NULL,
  UpdatedAt datetime NULL,
  PRIMARY KEY (Id),
  UNIQUE KEY uk_attendance_student (SessionId,StudentId),
  KEY idx_attendance_lookup (SessionId,StudentNo),
  CONSTRAINT fk_attendance_record_session FOREIGN KEY (SessionId) REFERENCES teach_attendance_session(Id),
  CONSTRAINT fk_attendance_record_student FOREIGN KEY (StudentId) REFERENCES teach_student(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应到学生快照及签到结果';

CREATE TABLE IF NOT EXISTS teach_attendance_audit (
  Id bigint NOT NULL AUTO_INCREMENT,
  RecordId bigint NOT NULL,
  OldStatus varchar(16) NOT NULL,
  NewStatus varchar(16) NOT NULL,
  Remark varchar(500) NOT NULL,
  Operator varchar(128) NOT NULL,
  CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id),
  KEY idx_attendance_audit_record (RecordId),
  CONSTRAINT fk_attendance_audit_record FOREIGN KEY (RecordId) REFERENCES teach_attendance_record(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教师出勤更正记录';
