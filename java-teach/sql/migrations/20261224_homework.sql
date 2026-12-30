CREATE TABLE IF NOT EXISTS teach_homework (
  Id bigint NOT NULL AUTO_INCREMENT,
  CourseId bigint NOT NULL,
  CourseName varchar(128) NOT NULL,
  CourseCode varchar(128) NOT NULL,
  Semester varchar(64) NOT NULL,
  ClassName varchar(100) NOT NULL,
  Title varchar(150) NOT NULL,
  Description text NOT NULL,
  JoinCode varchar(8) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  DueAt datetime NOT NULL,
  AllowLate tinyint NOT NULL DEFAULT 0,
  MaxScore decimal(5,2) NOT NULL DEFAULT 100,
  AttachmentIds text NULL,
  Status varchar(16) NOT NULL DEFAULT 'OPEN',
  CreateBy varchar(128) NOT NULL,
  CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UpdateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id), UNIQUE KEY uk_homework_code (JoinCode), KEY idx_homework_owner (CreateBy,Id),
  CONSTRAINT fk_homework_course FOREIGN KEY (CourseId) REFERENCES teach_course(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业发布';

CREATE TABLE IF NOT EXISTS teach_homework_submission (
  Id bigint NOT NULL AUTO_INCREMENT, TaskId bigint NOT NULL, StudentId bigint NOT NULL,
  StudentNo varchar(32) NOT NULL, StudentName varchar(64) NOT NULL, ClassName varchar(100) NOT NULL,
  ReceiptToken varchar(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
  State varchar(16) NOT NULL DEFAULT 'pending', Content mediumtext NULL, AttachmentIds text NULL,
  Version int NOT NULL DEFAULT 0, SubmittedAt datetime NULL, IsLate tinyint NOT NULL DEFAULT 0,
  Score decimal(5,2) NULL, Feedback varchar(2000) NULL, ReviewedAt datetime NULL,
  ReturnUntil datetime NULL, ReturnReason varchar(2000) NULL,
  PRIMARY KEY (Id), UNIQUE KEY uk_homework_student (TaskId,StudentId), UNIQUE KEY uk_homework_receipt (ReceiptToken),
  CONSTRAINT fk_homework_submission_task FOREIGN KEY (TaskId) REFERENCES teach_homework(Id),
  CONSTRAINT fk_homework_submission_student FOREIGN KEY (StudentId) REFERENCES teach_student(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业名单及最新提交';

CREATE TABLE IF NOT EXISTS teach_homework_version (
  Id bigint NOT NULL AUTO_INCREMENT, SubmissionId bigint NOT NULL, Version int NOT NULL,
  Content mediumtext NULL, AttachmentIds text NULL, IsLate tinyint NOT NULL, SubmittedAt datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id), UNIQUE KEY uk_homework_version (SubmissionId,Version),
  CONSTRAINT fk_homework_version_submission FOREIGN KEY (SubmissionId) REFERENCES teach_homework_submission(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生提交历史';

CREATE TABLE IF NOT EXISTS teach_homework_review (
  Id bigint NOT NULL AUTO_INCREMENT, SubmissionId bigint NOT NULL, Version int NOT NULL,
  Action varchar(20) NOT NULL, Score decimal(5,2) NULL, Feedback varchar(2000) NOT NULL,
  Operator varchar(128) NOT NULL, CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (Id), KEY idx_homework_review (SubmissionId,Id),
  CONSTRAINT fk_homework_review_submission FOREIGN KEY (SubmissionId) REFERENCES teach_homework_submission(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='批改、退回及回执重置历史';

CREATE TABLE IF NOT EXISTS teach_homework_file (
  FileId char(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  TaskId bigint NULL, SubmissionId bigint NULL, OwnerUsername varchar(128) NULL,
  Kind varchar(16) NOT NULL, OriginalName varchar(255) NOT NULL, StorageName varchar(64) NOT NULL,
  Extension varchar(16) NOT NULL, Size bigint NOT NULL, Attached tinyint NOT NULL DEFAULT 0,
  CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (FileId), KEY idx_homework_file_task (TaskId), KEY idx_homework_file_submission (SubmissionId),
  CONSTRAINT fk_homework_file_task FOREIGN KEY (TaskId) REFERENCES teach_homework(Id),
  CONSTRAINT fk_homework_file_submission FOREIGN KEY (SubmissionId) REFERENCES teach_homework_submission(Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='受控私有作业附件';
