-- MySQL 8.0. Select the application database first. Safe to rerun.
-- Keeps yuan as the storage unit and does not delete existing project/paper data.
CREATE TABLE IF NOT EXISTS research_schema_version (version varchar(64) PRIMARY KEY, applied_at datetime NOT NULL);
DELIMITER $$
DROP PROCEDURE IF EXISTS research_add_column$$
CREATE PROCEDURE research_add_column(IN table_name_arg varchar(64), IN column_name_arg varchar(64), IN definition_arg varchar(1000))
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=table_name_arg AND column_name=column_name_arg) THEN
    SET @ddl=CONCAT('ALTER TABLE `',table_name_arg,'` ADD COLUMN `',column_name_arg,'` ',definition_arg);
    PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
  END IF;
END$$
DROP PROCEDURE IF EXISTS migrate_research_20261228$$
CREATE PROCEDURE migrate_research_20261228()
main: BEGIN
  IF EXISTS (SELECT 1 FROM research_schema_version WHERE version='20261228_research_acceptance') THEN LEAVE main; END IF;
  IF EXISTS (SELECT 1 FROM project_info WHERE NULLIF(TRIM(PrjCode),'') IS NOT NULL GROUP BY TRIM(PrjCode) HAVING COUNT(*)>1) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Duplicate project codes: resolve duplicates before migration';
  END IF;
  CREATE TABLE IF NOT EXISTS research_project_backup_20261228 AS SELECT * FROM project_info;
  CREATE TABLE IF NOT EXISTS research_paper_backup_20261228 AS SELECT * FROM research_paper;
  CALL research_add_column('project_info','LeaderId','bigint NULL');
  CALL research_add_column('project_info','Attachment','varchar(500) NULL');
  CALL research_add_column('research_paper','PaperTitle','varchar(200) NULL');
  CALL research_add_column('research_paper','Journal','varchar(200) NULL');
  CALL research_add_column('research_paper','PublishDate','date NULL');
  CALL research_add_column('research_paper','PaperAbstract','text NULL');
  CALL research_add_column('research_paper','Remark','varchar(1000) NULL');
  CALL research_add_column('research_paper','ProjectId','int unsigned NULL');
  CALL research_add_column('research_paper','FileUrl','varchar(500) NULL');
  CALL research_add_column('research_paper','IsRepresentative','boolean NOT NULL DEFAULT 0');
  ALTER TABLE project_info MODIFY PrjName varchar(100) NULL, MODIFY PrjDesc varchar(2000) NULL,
    MODIFY Remark varchar(1000) NULL, MODIFY Manager varchar(128) NULL, MODIFY Money decimal(12,2) NULL;
  ALTER TABLE research_paper MODIFY PaperAuthor varchar(200) NULL, MODIFY PaperCode varchar(100) NULL;
  UPDATE project_info SET PrjCode=CONCAT('LEGACY-',Id) WHERE NULLIF(TRIM(PrjCode),'') IS NULL;
  UPDATE project_info SET PrjCode=TRIM(PrjCode), PrjName=COALESCE(NULLIF(TRIM(PrjName),''),CONCAT('未命名项目（',PrjCode,'）')),
    PrjType=CASE WHEN PrjType BETWEEN 1 AND 5 THEN PrjType ELSE 5 END,
    PrjStatus=CASE WHEN PrjStatus IN ('已结题','延期','终止') THEN PrjStatus WHEN PrjStatus='1' THEN '终止' ELSE '进行中' END,
    Money=COALESCE(GREATEST(Money,0),0), CreateTime=COALESCE(CreateTime,NOW()), UpdateTime=COALESCE(UpdateTime,NOW());
  UPDATE project_info p JOIN sys_users u ON (p.Manager=u.username OR p.Manager=u.nick_name)
    SET p.LeaderId=u.user_id WHERE p.LeaderId IS NULL AND u.delete_time IS NULL;
  ALTER TABLE project_info MODIFY PrjName varchar(100) NOT NULL, MODIFY PrjCode varchar(100) NOT NULL;
  IF NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='project_info' AND index_name='uk_project_code') THEN
    ALTER TABLE project_info ADD UNIQUE KEY uk_project_code(PrjCode);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema=DATABASE() AND constraint_name='fk_research_project_leader') THEN
    ALTER TABLE project_info ADD CONSTRAINT fk_research_project_leader FOREIGN KEY (LeaderId) REFERENCES sys_users(user_id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema=DATABASE() AND constraint_name='fk_research_paper_project') THEN
    ALTER TABLE research_paper ADD CONSTRAINT fk_research_paper_project FOREIGN KEY (ProjectId) REFERENCES project_info(Id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema=DATABASE() AND constraint_name='ck_research_budget') THEN
    ALTER TABLE project_info ADD CONSTRAINT ck_research_budget CHECK (Money>=0);
    ALTER TABLE project_info ADD CONSTRAINT ck_research_status CHECK (PrjStatus IN ('进行中','已结题','延期','终止'));
    ALTER TABLE project_info ADD CONSTRAINT ck_research_category CHECK (PrjType BETWEEN 1 AND 5);
  END IF;
  UPDATE sys_menus SET permission='research:project:list' WHERE path='/research/project';
  UPDATE sys_menus SET permission='research:paper:list',component='/research/paper/index' WHERE path='/research/paper';
  INSERT INTO sys_menus(menu_name,parent_id,sort,menu_type,permission,status,create_by,create_time)
    SELECT '新增论文',56,1,'F','research:paper:add','0','admin',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_menus WHERE permission='research:paper:add');
  INSERT INTO sys_menus(menu_name,parent_id,sort,menu_type,permission,status,create_by,create_time)
    SELECT '编辑论文',56,2,'F','research:paper:edit','0','admin',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_menus WHERE permission='research:paper:edit');
  INSERT INTO sys_menus(menu_name,parent_id,sort,menu_type,permission,status,create_by,create_time)
    SELECT '删除论文',56,3,'F','research:paper:delete','0','admin',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_menus WHERE permission='research:paper:delete');
  -- Administrator receives the research menus. Existing non-admin grants are preserved.
  INSERT INTO sys_role_menus(role_id,menu_id)
    SELECT 1,m.menu_id FROM sys_menus m WHERE (m.menu_id=54 OR m.permission LIKE 'research:project:%' OR m.permission LIKE 'research:paper:%')
      AND NOT EXISTS(SELECT 1 FROM sys_role_menus rm WHERE rm.role_id=1 AND rm.menu_id=m.menu_id);
  INSERT INTO research_schema_version VALUES('20261228_research_acceptance',NOW());
END$$
CALL migrate_research_20261228()$$
DROP PROCEDURE migrate_research_20261228$$
DROP PROCEDURE research_add_column$$
DELIMITER ;
