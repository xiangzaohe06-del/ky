-- 仅为已有、在读的 DEMO 学号录入虚构演示成绩，不为真实学生生成分数。
-- 每人两门课程；平时30%、期末70%；跳过已存在的有效成绩，不覆盖手工录入。
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE score_demo_seed (
  StudentNo varchar(32), CourseCode1 varchar(128), CourseCode2 varchar(128),
  UsualScore decimal(5,2), ExamScore decimal(5,2)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
INSERT INTO score_demo_seed VALUES
('DEMO2022004','CS101','SE101',82,76),
('DEMO2024001','CS101','CS205',90,88),
('DEMO2024002','CS101','CS205',68,55),
('DEMO2024004','CS101','CS205',92,95),
('DEMO2024011','CS205','CS308',78,80),
('DEMO2024012','CS205','CS308',64,60),
('DEMO2024014','CS205','CS308',50,45),
('DEMO2025001','CS308','SE101',88,92),
('DEMO2025002','CS308','SE101',75,78),
('DEMO2025003','CS308','SE101',60,60),
('DEMO2025004','CS308','SE101',40,50),
('DEMO2026001','SE101','DS401',100,100),
('DEMO2026002','SE101','DS401',95,90),
('DEMO2026003','SE101','DS401',0,0),
('DEMO2026004','SE101','DS401',80,65);
INSERT INTO teach_score
(StudentId,CourseId,StudentNo,StudentName,ClassName,CourseCode,CourseName,Semester,
 UsualScore,ExamScore,UsualWeight,TotalScore,Remark,CreateBy,UpdateBy)
SELECT s.Id,c.Id,s.StudentNo,s.StudentName,s.ClassName,c.CourseCode,c.CourseName,c.Semester,
 d.UsualScore,IF(p.n=1,d.ExamScore,LEAST(100,d.ExamScore+5)),30,
 ROUND(d.UsualScore*0.30+IF(p.n=1,d.ExamScore,LEAST(100,d.ExamScore+5))*0.70,2),
 '成绩管理演示数据（20261224）：虚构分数，仅用于录入、分页、及格筛选和统计测试，不代表真实学业表现。','admin','admin'
FROM score_demo_seed d
CROSS JOIN (SELECT 1 AS n UNION ALL SELECT 2) p
JOIN teach_student s ON s.StudentNo=d.StudentNo AND s.DeleteTime IS NULL AND s.Status='在读'
JOIN teach_course c ON CONVERT(c.CourseCode USING utf8mb4) COLLATE utf8mb4_unicode_ci=IF(p.n=1,d.CourseCode1,d.CourseCode2)
 AND c.DeleteTime IS NULL AND c.Semester='2026-2027-1'
WHERE NOT EXISTS (
 SELECT 1 FROM teach_score g WHERE g.StudentId=s.Id AND g.CourseId=c.Id
 AND g.Semester=CONVERT(c.Semester USING utf8mb4) COLLATE utf8mb4_unicode_ci AND g.DeleteTime IS NULL
);
SELECT ROW_COUNT() AS added_scores;
COMMIT;
DROP TEMPORARY TABLE score_demo_seed;
