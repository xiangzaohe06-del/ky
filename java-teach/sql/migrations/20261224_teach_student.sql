-- 学生档案与系统登录账号分开管理。重复执行不会改写现有表和记录。
CREATE TABLE IF NOT EXISTS teach_student (
  Id bigint NOT NULL AUTO_INCREMENT,
  StudentNo varchar(32) NOT NULL COMMENT '学号，保留前导零',
  StudentName varchar(64) NOT NULL COMMENT '姓名',
  Gender varchar(16) NOT NULL DEFAULT '未填写',
  College varchar(100) NULL COMMENT '院系',
  Major varchar(100) NOT NULL COMMENT '专业',
  ClassName varchar(100) NOT NULL COMMENT '班级',
  Grade varchar(4) NOT NULL COMMENT '入学年级',
  EnrollmentDate date NULL,
  Phone varchar(25) NULL,
  Email varchar(128) NULL,
  Status varchar(16) NOT NULL DEFAULT '在读',
  Remark varchar(1000) NULL,
  CreateBy varchar(128) NOT NULL,
  UpdateBy varchar(128) NOT NULL,
  CreateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UpdateTime datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  DeleteTime datetime NULL,
  ActiveStudentNo varchar(32) GENERATED ALWAYS AS
    (CASE WHEN DeleteTime IS NULL THEN StudentNo ELSE NULL END) STORED,
  PRIMARY KEY (Id),
  UNIQUE KEY uk_teach_student_active_no (ActiveStudentNo),
  KEY idx_teach_student_owner (CreateBy, DeleteTime),
  KEY idx_teach_student_class (ClassName, Grade, Status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生档案';
