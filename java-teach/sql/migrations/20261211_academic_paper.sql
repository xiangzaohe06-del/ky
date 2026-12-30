-- 在现有 research_paper 上执行一次；保留原有字段及数据。
ALTER TABLE research_paper
  MODIFY PaperAuthor varchar(200) NULL,
  MODIFY PaperCode varchar(100) NULL,
  ADD PaperTitle varchar(200) NULL COMMENT '论文标题',
  ADD Journal varchar(200) NULL COMMENT '期刊或会议名称',
  ADD PublishDate date NULL COMMENT '发表日期',
  ADD PaperAbstract text NULL COMMENT '论文摘要',
  ADD Remark varchar(1000) NULL COMMENT '备注';
