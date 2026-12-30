-- 学生管理演示数据：姓名均为虚构，邮箱使用不可投递的 example.invalid 域名。
-- 仅新增未占用的演示学号，不修改已有学生；可重复执行。
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE student_demo_seed (
  StudentNo varchar(32), StudentName varchar(64), Gender varchar(16),
  College varchar(100), Major varchar(100), ClassName varchar(100),
  Grade varchar(4), EnrollmentDate date, Status varchar(16)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
INSERT INTO student_demo_seed VALUES
('DEMO2022001','张晨','男','计算机学院','软件工程','软件2201班','2022','2022-09-01','毕业'),
('DEMO2022002','李悦','女','计算机学院','软件工程','软件2201班','2022','2022-09-01','毕业'),
('DEMO2022003','王浩','男','计算机学院','软件工程','软件2201班','2022','2022-09-01','结业'),
('DEMO2022004','陈曦','女','计算机学院','软件工程','软件2201班','2022','2022-09-01','在读'),
('DEMO2024001','刘宇','男','计算机学院','计算机科学与技术','计科2401班','2024','2024-09-01','在读'),
('DEMO2024002','赵欣','女','计算机学院','计算机科学与技术','计科2401班','2024','2024-09-01','在读'),
('DEMO2024003','周航','男','计算机学院','计算机科学与技术','计科2401班','2024','2024-09-01','休学'),
('DEMO2024004','吴桐','女','计算机学院','计算机科学与技术','计科2401班','2024','2024-09-01','在读'),
('DEMO2024011','徐睿','男','计算机学院','计算机科学与技术','计科2402班','2024','2024-09-01','在读'),
('DEMO2024012','孙宁','女','计算机学院','计算机科学与技术','计科2402班','2024','2024-09-01','在读'),
('DEMO2024013','胡博','男','计算机学院','计算机科学与技术','计科2402班','2024','2024-09-01','退学'),
('DEMO2024014','朱妍','女','计算机学院','计算机科学与技术','计科2402班','2024','2024-09-01','在读'),
('DEMO2025001','高远','男','信息工程学院','软件工程','软件2501班','2025','2025-09-01','在读'),
('DEMO2025002','林雪','女','信息工程学院','软件工程','软件2501班','2025','2025-09-01','在读'),
('DEMO2025003','何川','男','信息工程学院','软件工程','软件2501班','2025','2025-09-01','在读'),
('DEMO2025004','郑雨','女','信息工程学院','软件工程','软件2501班','2025','2025-09-01','在读'),
('DEMO2026001','罗辰','男','计算机学院','计算机科学与技术','计科2601班','2026','2026-09-01','在读'),
('DEMO2026002','梁雅','女','计算机学院','计算机科学与技术','计科2601班','2026','2026-09-01','在读'),
('DEMO2026003','宋泽','男','计算机学院','计算机科学与技术','计科2601班','2026','2026-09-01','在读'),
('DEMO2026004','唐音','女','计算机学院','计算机科学与技术','计科2601班','2026','2026-09-01','在读');
INSERT INTO teach_student
(StudentNo,StudentName,Gender,College,Major,ClassName,Grade,EnrollmentDate,Phone,Email,Status,Remark,CreateBy,UpdateBy)
SELECT s.StudentNo,s.StudentName,s.Gender,s.College,s.Major,s.ClassName,s.Grade,s.EnrollmentDate,
NULL,CONCAT(LOWER(s.StudentNo),'@example.invalid'),s.Status,
'学生管理演示数据（20261224）：虚构学生，用于列表、分页、搜索和学籍状态筛选；联系电话未填写。','admin','admin'
FROM student_demo_seed s
WHERE NOT EXISTS (SELECT 1 FROM teach_student t WHERE t.StudentNo=s.StudentNo AND t.DeleteTime IS NULL);
SELECT ROW_COUNT() AS added_students;
COMMIT;
DROP TEMPORARY TABLE student_demo_seed;
