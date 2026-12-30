-- Public initialization schema. Original local export is kept in the ignored private backup.
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for casbin_rule
-- ----------------------------
DROP TABLE IF EXISTS `casbin_rule`;
CREATE TABLE `casbin_rule`  (
  `ptype` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v0` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v1` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v2` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v3` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v4` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `v5` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `id` int NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_casbin_rule`(`ptype` ASC, `v0` ASC, `v1` ASC, `v2` ASC, `v3` ASC, `v4` ASC, `v5` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9236 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of casbin_rule
-- ----------------------------
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/device/falldowndevice/list', 'GET', NULL, NULL, NULL, 9234);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api', 'POST', NULL, NULL, NULL, 9231);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api', 'PUT', NULL, NULL, NULL, 9232);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api/:id', 'DELETE', NULL, NULL, NULL, 9233);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api/:id', 'GET', NULL, NULL, NULL, 9230);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api/all', 'GET', NULL, NULL, NULL, 9228);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api/getPolicyPathByRoleId', 'GET', NULL, NULL, NULL, 9229);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/api/list', 'GET', NULL, NULL, NULL, 9227);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config', 'POST', NULL, NULL, NULL, 9190);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config', 'PUT', NULL, NULL, NULL, 9191);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config/:configId', 'DELETE', NULL, NULL, NULL, 9192);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config/:configId', 'GET', NULL, NULL, NULL, 9189);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config/configKey', 'GET', NULL, NULL, NULL, 9188);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/config/list', 'GET', NULL, NULL, NULL, 9187);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept', 'POST', NULL, NULL, NULL, 9184);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept', 'PUT', NULL, NULL, NULL, 9185);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept/:deptId', 'DELETE', NULL, NULL, NULL, 9186);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept/:deptId', 'GET', NULL, NULL, NULL, 9181);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept/deptTree', 'GET', NULL, NULL, NULL, 9183);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept/list', 'GET', NULL, NULL, NULL, 9180);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dept/roleDeptTreeSelect/:roleId', 'GET', NULL, NULL, NULL, 9182);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data', 'POST', NULL, NULL, NULL, 9202);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data', 'PUT', NULL, NULL, NULL, 9203);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data/:dictCode', 'DELETE', NULL, NULL, NULL, 9204);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data/:dictCode', 'GET', NULL, NULL, NULL, 9201);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data/list', 'GET', NULL, NULL, NULL, 9199);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/data/type', 'GET', NULL, NULL, NULL, 9200);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type', 'POST', NULL, NULL, NULL, 9195);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type', 'PUT', NULL, NULL, NULL, 9196);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type/:dictId', 'DELETE', NULL, NULL, NULL, 9197);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type/:dictId', 'GET', NULL, NULL, NULL, 9194);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type/export', 'GET', NULL, NULL, NULL, 9198);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/dict/type/list', 'GET', NULL, NULL, NULL, 9193);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu', 'POST', NULL, NULL, NULL, 9211);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu', 'PUT', NULL, NULL, NULL, 9212);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/:menuId', 'DELETE', NULL, NULL, NULL, 9213);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/:menuId', 'GET', NULL, NULL, NULL, 9210);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/list', 'GET', NULL, NULL, NULL, 9209);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/menuPaths', 'GET', NULL, NULL, NULL, 9208);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/menuRole', 'GET', NULL, NULL, NULL, 9206);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/menuTreeSelect', 'GET', NULL, NULL, NULL, 9205);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/menu/roleMenuTreeSelect/:roleId', 'GET', NULL, NULL, NULL, 9207);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/post', 'POST', NULL, NULL, NULL, 9216);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/post', 'PUT', NULL, NULL, NULL, 9217);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/post/:postId', 'DELETE', NULL, NULL, NULL, 9218);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/post/:postId', 'GET', NULL, NULL, NULL, 9215);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/post/list', 'GET', NULL, NULL, NULL, 9214);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role', 'POST', NULL, NULL, NULL, 9221);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role', 'PUT', NULL, NULL, NULL, 9222);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/:roleId', 'DELETE', NULL, NULL, NULL, 9223);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/:roleId', 'GET', NULL, NULL, NULL, 9220);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/changeStatus', 'PUT', NULL, NULL, NULL, 9224);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/dataScope', 'PUT', NULL, NULL, NULL, 9225);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/export', 'GET', NULL, NULL, NULL, 9226);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/role/list', 'GET', NULL, NULL, NULL, 9219);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user', 'POST', NULL, NULL, NULL, 9177);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user', 'PUT', NULL, NULL, NULL, 9178);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/:userId', 'DELETE', NULL, NULL, NULL, 9171);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/avatar', 'POST', NULL, NULL, NULL, 9172);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/changeStatus', 'PUT', NULL, NULL, NULL, 9170);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/export', 'GET', NULL, NULL, NULL, 9179);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/getById/:userId', 'GET', NULL, NULL, NULL, 9174);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/getInit', 'GET', NULL, NULL, NULL, 9175);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/getRoPo', 'GET', NULL, NULL, NULL, 9176);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/list', 'GET', NULL, NULL, NULL, 9169);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', '/system/user/pwd', 'PUT', NULL, NULL, NULL, 9173);
INSERT INTO `casbin_rule` VALUES ('p', 'admin', 'research/Project/list', 'GET', NULL, NULL, NULL, 9235);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept', 'POST', NULL, NULL, NULL, 853);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept', 'PUT', NULL, NULL, NULL, 854);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept/:deptId', 'DELETE', NULL, NULL, NULL, 855);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept/:deptId', 'GET', NULL, NULL, NULL, 850);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept/deptTree', 'GET', NULL, NULL, NULL, 852);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept/list', 'GET', NULL, NULL, NULL, 849);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/dept/roleDeptTreeSelect/:roleId', 'GET', NULL, NULL, NULL, 851);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user', 'POST', NULL, NULL, NULL, 846);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user', 'PUT', NULL, NULL, NULL, 847);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/:userId', 'DELETE', NULL, NULL, NULL, 840);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/avatar', 'POST', NULL, NULL, NULL, 841);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/changeStatus', 'PUT', NULL, NULL, NULL, 839);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/export', 'GET', NULL, NULL, NULL, 848);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/getById/:userId', 'GET', NULL, NULL, NULL, 843);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/getInit', 'GET', NULL, NULL, NULL, 844);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/getRoPo', 'GET', NULL, NULL, NULL, 845);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/list', 'GET', NULL, NULL, NULL, 838);
INSERT INTO `casbin_rule` VALUES ('p', 'guest', '/system/user/pwd', 'PUT', NULL, NULL, NULL, 842);

-- ----------------------------
-- Table structure for falldown_device
-- ----------------------------
DROP TABLE IF EXISTS `falldown_device`;
CREATE TABLE `falldown_device`  (
  `Id` bigint NOT NULL AUTO_INCREMENT,
  `DeviceCode` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `Status` varchar(1) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态',
  `Model` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '型号',
  `ContactPhones` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '家属电话',
  `Phone` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '电话',
  `Flag` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '删除标识',
  `CreateBy` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `UpdateBy` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `Remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `CreateTime` datetime NULL DEFAULT NULL,
  `UpdateTime` datetime NULL DEFAULT NULL,
  `DeleteTime` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`Id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of falldown_device
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for falldown_location
-- ----------------------------
DROP TABLE IF EXISTS `falldown_location`;
CREATE TABLE `falldown_location`  (
  `Id` bigint NOT NULL AUTO_INCREMENT,
  `DeviceCode` varchar(128) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `Status` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态',
  `Lon` decimal(12, 7) NULL DEFAULT NULL COMMENT '经度',
  `Lat` decimal(12, 7) NULL DEFAULT NULL COMMENT '纬度',
  `Remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `UpdateTime` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`Id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of falldown_location
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for log_logins
-- ----------------------------
DROP TABLE IF EXISTS `log_logins`;
CREATE TABLE `log_logins`  (
  `info_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `ipaddr` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ip地址',
  `login_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '归属地',
  `browser` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '浏览器',
  `os` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '系统',
  `platform` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '固件',
  `login_time` timestamp NULL DEFAULT NULL COMMENT '登录时间',
  `create_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新者',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`info_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 154 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of log_logins
-- ----------------------------
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for log_opers
-- ----------------------------
DROP TABLE IF EXISTS `log_opers`;
CREATE TABLE `log_opers`  (
  `oper_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作的模块',
  `business_type` int NULL DEFAULT NULL COMMENT '0其它 1新增 2修改 3删除',
  `method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求方法',
  `oper_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人员',
  `oper_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作url',
  `oper_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作IP',
  `oper_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作地点',
  `oper_param` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '请求参数',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '0=正常,1=异常',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`oper_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of log_opers
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for project_info
-- ----------------------------
DROP TABLE IF EXISTS `project_info`;
CREATE TABLE `project_info`  (
  `Id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `PrjName` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `PrjCode` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `PrjType` bigint NULL DEFAULT NULL,
  `PrjStatus` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `PrjDesc` varchar(245) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `StartDate` datetime NULL DEFAULT NULL,
  `EndDate` datetime NULL DEFAULT NULL,
  `Manager` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `Money` decimal(10, 0) NULL DEFAULT NULL,
  `Remark` varchar(245) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `CreateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `UpdateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `CreateTime` datetime NULL DEFAULT NULL,
  `UpdateTime` datetime NULL DEFAULT NULL,
  `DeleteTime` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of project_info
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for research_paper
-- ----------------------------
DROP TABLE IF EXISTS `research_paper`;
CREATE TABLE `research_paper`  (
  `paperId` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `PaperModel` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `PaperAuthor` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `PaperCode` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `CreateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `UpdateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `CreateTime` datetime NULL DEFAULT NULL,
  `UpdateTime` datetime NULL DEFAULT NULL,
  `DeleteTime` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`paperId`) USING BTREE,
  UNIQUE INDEX `paperId_UNIQUE`(`paperId` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of research_paper
-- ----------------------------

-- ----------------------------
-- Table structure for research_patent
-- ----------------------------
DROP TABLE IF EXISTS `research_patent`;
CREATE TABLE `research_patent`  (
  `Id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `PatentName` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '专利名称',
  `PatentCode` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '专利号/申请号',
  `PatentType` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '专利类型（发明/实用新型/外观设计）',
  `Inventor` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '发明人',
  `Applicant` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '申请人/专利权人',
  `ApplicationDate` datetime NULL DEFAULT NULL COMMENT '申请日期',
  `PublishDate` datetime NULL DEFAULT NULL COMMENT '公开/公告日期',
  `AuthorizationDate` datetime NULL DEFAULT NULL COMMENT '授权日期',
  `Status` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态（申请中/已授权/驳回等）',
  `Organization` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '所属单位/院系',
  `Remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '备注',
  `CreateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `UpdateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `CreateTime` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `UpdateTime` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `DeleteTime` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '教师专利信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of research_patent
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for schedule_table
-- ----------------------------
DROP TABLE IF EXISTS `schedule_table`;
CREATE TABLE `schedule_table`  (
  `Id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `Year` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年份（如2026）',
  `Semester` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学期（如2026-2027-1 或 2026秋季学期）',
  `SemesterName` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学期名称（如2026-2027学年第一学期）',
  `UserId` bigint NULL DEFAULT NULL COMMENT '教师用户ID（关联sys_users.user_id）',
  `Username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '教师用户名（冗余字段，便于查询展示）',
  `TeacherName` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '教师姓名（冗余字段，便于查询展示）',
  `FileUrl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课表文件访问URL',
  `FileName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课表文件原始文件名',
  `FileSize` bigint NULL DEFAULT NULL COMMENT '文件大小（字节）',
  `FileType` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件MIME类型（如image/jpeg, application/pdf, application/vnd.openxmlformats-officedocument.spreadsheetml.sheet）',
  `FileExtension` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件扩展名（如.jpg, .png, .pdf, .xls, .xlsx）',
  `FileCategory` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件分类（image/pdf/excel/word）',
  `OssKey` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '若使用云存储，存对象Key',
  `Status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0=正常，1=停用）',
  `IsCurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '是否为当前学期课表（0=否，1=是）',
  `Remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `CreateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `UpdateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `CreateTime` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `UpdateTime` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `DeleteTime` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE,
  INDEX `idx_user_semester`(`UserId` ASC, `Year` ASC, `Semester` ASC) USING BTREE,
  INDEX `idx_is_current`(`IsCurrent` ASC) USING BTREE,
  INDEX `idx_user_id`(`UserId` ASC) USING BTREE,
  INDEX `idx_file_category`(`FileCategory` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '教师课表信息表（支持多种文件格式）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of schedule_table
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for school_calendar
-- ----------------------------
DROP TABLE IF EXISTS `school_calendar`;
CREATE TABLE `school_calendar`  (
  `Id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `Year` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年份（如2026）',
  `Semester` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学期（如2026-2027-1 或 2026秋季学期）',
  `SemesterName` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学期名称（如2026-2027学年第一学期）',
  `StartDate` date NULL DEFAULT NULL COMMENT '学期开始日期',
  `EndDate` date NULL DEFAULT NULL COMMENT '学期结束日期',
  `TotalWeeks` int NULL DEFAULT NULL COMMENT '总周数',
  `ImageUrl` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '校历图片URL/路径',
  `ImageName` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '校历图片文件名',
  `ImageSize` bigint NULL DEFAULT NULL COMMENT '图片大小（字节）',
  `Status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0=正常，1=停用）',
  `IsCurrent` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '是否为当前学期（0=否，1=是）',
  `Remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `CreateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `UpdateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `CreateTime` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `UpdateTime` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `DeleteTime` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE,
  INDEX `idx_year_semester`(`Year` ASC, `Semester` ASC) USING BTREE,
  INDEX `idx_is_current`(`IsCurrent` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '校历信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of school_calendar
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for software_copyright
-- ----------------------------
DROP TABLE IF EXISTS `software_copyright`;
CREATE TABLE `software_copyright`  (
  `Id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `SoftwareName` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '软件名称',
  `RegistrationNumber` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '登记号/证书号',
  `Version` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '软件版本号',
  `Author` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '著作权人/作者',
  `CompletionDate` datetime NULL DEFAULT NULL COMMENT '开发完成日期',
  `PublishDate` datetime NULL DEFAULT NULL COMMENT '首次发表日期',
  `RegistrationDate` datetime NULL DEFAULT NULL COMMENT '登记日期',
  `Status` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '状态（已登记/审核中）',
  `Organization` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '所属单位/院系',
  `Remark` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL COMMENT '备注',
  `CreateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `UpdateBy` varchar(45) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '更新人',
  `CreateTime` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `UpdateTime` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `DeleteTime` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '教师软著信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of software_copyright
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for sys_apis
-- ----------------------------
DROP TABLE IF EXISTS `sys_apis`;
CREATE TABLE `sys_apis`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  `path` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'api路径',
  `description` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'api中文描述',
  `api_group` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'api组',
  `method` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '方法',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 69 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_apis
-- ----------------------------
INSERT INTO `sys_apis` VALUES (1, '2021-12-09 09:21:04', '2021-12-09 09:21:04', NULL, '/system/user/list', '查询用户列表（分页）', 'user', 'GET');
INSERT INTO `sys_apis` VALUES (2, '2021-12-09 09:29:36', '2021-12-09 09:29:36', NULL, '/system/user/changeStatus', '修改用户状态', 'user', 'PUT');
INSERT INTO `sys_apis` VALUES (3, '2021-12-09 09:34:37', '2021-12-09 09:34:37', NULL, '/system/user/:userId', '删除用户信息', 'user', 'DELETE');
INSERT INTO `sys_apis` VALUES (4, '2021-12-09 09:36:43', '2021-12-09 09:36:43', NULL, '/system/dept/list', '获取部门列表', 'dept', 'GET');
INSERT INTO `sys_apis` VALUES (5, '2021-12-09 09:37:31', '2021-12-09 09:37:31', NULL, '/system/dept/:deptId', '获取部门信息', 'dept', 'GET');
INSERT INTO `sys_apis` VALUES (6, '2021-12-09 18:20:32', '2021-12-09 18:20:32', NULL, '/system/user/avatar', '上传头像', 'user', 'POST');
INSERT INTO `sys_apis` VALUES (7, '2021-12-09 18:21:10', '2021-12-09 18:21:10', NULL, '/system/user/pwd', '修改密码', 'user', 'PUT');
INSERT INTO `sys_apis` VALUES (8, '2021-12-09 18:21:54', '2021-12-09 18:21:54', NULL, '/system/user/getById/:userId', '通过id获取用户信息', 'user', 'GET');
INSERT INTO `sys_apis` VALUES (9, '2021-12-09 18:58:50', '2021-12-09 18:58:50', NULL, '/system/user/getInit', '获取初始化角色岗位信息(添加用户初始化)', 'user', 'GET');
INSERT INTO `sys_apis` VALUES (10, '2021-12-09 18:59:43', '2021-12-09 18:59:43', NULL, '/system/user/getRoPo', '获取用户角色岗位信息', 'user', 'GET');
INSERT INTO `sys_apis` VALUES (11, '2021-12-09 19:00:24', '2021-12-09 19:00:24', NULL, '/system/user', '添加用户信息', 'user', 'POST');
INSERT INTO `sys_apis` VALUES (12, '2021-12-09 19:00:52', '2021-12-09 19:00:52', NULL, '/system/user', '修改用户信息', 'user', 'PUT');
INSERT INTO `sys_apis` VALUES (13, '2021-12-09 19:02:30', '2021-12-09 19:02:30', NULL, '/system/user/export', '导出用户信息', 'user', 'GET');
INSERT INTO `sys_apis` VALUES (14, '2021-12-09 19:04:04', '2021-12-09 19:04:04', NULL, '/system/dept/roleDeptTreeSelect/:roleId', '获取角色部门树', 'dept', 'GET');
INSERT INTO `sys_apis` VALUES (15, '2021-12-09 19:04:48', '2021-12-09 19:04:48', NULL, '/system/dept/deptTree', '获取所有部门树', 'dept', 'GET');
INSERT INTO `sys_apis` VALUES (16, '2021-12-09 19:07:37', '2021-12-09 19:07:37', NULL, '/system/dept', '添加部门信息', 'dept', 'POST');
INSERT INTO `sys_apis` VALUES (17, '2021-12-09 19:08:14', '2021-12-09 19:08:14', NULL, '/system/dept', '修改部门信息', 'dept', 'PUT');
INSERT INTO `sys_apis` VALUES (18, '2021-12-09 19:08:40', '2021-12-09 19:08:40', NULL, '/system/dept/:deptId', '删除部门信息', 'dept', 'DELETE');
INSERT INTO `sys_apis` VALUES (19, '2021-12-09 19:09:41', '2021-12-09 19:09:41', NULL, '/system/config/list', '获取配置分页列表', 'config', 'GET');
INSERT INTO `sys_apis` VALUES (20, '2021-12-09 19:10:11', '2021-12-09 19:10:11', NULL, '/system/config/configKey', '获取配置列表通过ConfigKey', 'config', 'GET');
INSERT INTO `sys_apis` VALUES (21, '2021-12-09 19:10:45', '2021-12-09 19:10:45', NULL, '/system/config/:configId', '获取配置信息', 'config', 'GET');
INSERT INTO `sys_apis` VALUES (22, '2021-12-09 19:11:22', '2021-12-09 19:11:22', NULL, '/system/config', '添加配置信息', 'config', 'POST');
INSERT INTO `sys_apis` VALUES (23, '2021-12-09 19:11:41', '2021-12-09 19:11:41', NULL, '/system/config', '修改配置信息', 'config', 'PUT');
INSERT INTO `sys_apis` VALUES (24, '2021-12-09 19:12:28', '2021-12-09 19:12:28', NULL, '/system/config/:configId', '删除配置信息', 'config', 'DELETE');
INSERT INTO `sys_apis` VALUES (25, '2021-12-09 19:13:08', '2021-12-09 19:13:08', NULL, '/system/dict/type/list', '获取字典类型分页列表', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (26, '2021-12-09 19:13:55', '2021-12-09 19:13:55', NULL, '/system/dict/type/:dictId', '获取字典类型信息', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (27, '2021-12-09 19:14:28', '2021-12-09 19:14:28', NULL, '/system/dict/type', '添加字典类型信息', 'dict', 'POST');
INSERT INTO `sys_apis` VALUES (28, '2021-12-09 19:14:55', '2021-12-09 19:14:55', NULL, '/system/dict/type', '修改字典类型信息', 'dict', 'PUT');
INSERT INTO `sys_apis` VALUES (29, '2021-12-09 19:15:17', '2021-12-09 19:15:17', NULL, '/system/dict/type/:dictId', '删除字典类型信息', 'dict', 'DELETE');
INSERT INTO `sys_apis` VALUES (30, '2021-12-09 19:15:50', '2021-12-09 19:15:50', NULL, '/system/dict/type/export', '导出字典类型信息', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (31, '2021-12-09 19:16:26', '2021-12-09 19:16:26', NULL, '/system/dict/data/list', '获取字典数据分页列表', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (32, '2021-12-09 19:17:01', '2021-12-09 19:17:01', NULL, '/system/dict/data/type', '获取字典数据列表通过字典类型', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (33, '2021-12-09 19:17:39', '2021-12-09 19:17:39', NULL, '/system/dict/data/:dictCode', '获取字典数据信息', 'dict', 'GET');
INSERT INTO `sys_apis` VALUES (34, '2021-12-09 19:18:20', '2021-12-09 19:18:20', NULL, '/system/dict/data', '添加字典数据信息', 'dict', 'POST');
INSERT INTO `sys_apis` VALUES (35, '2021-12-09 19:18:44', '2021-12-09 19:18:44', NULL, '/system/dict/data', '修改字典数据信息', 'dict', 'PUT');
INSERT INTO `sys_apis` VALUES (36, '2021-12-09 19:19:16', '2021-12-09 19:19:16', NULL, '/system/dict/data/:dictCode', '删除字典数据信息', 'dict', 'DELETE');
INSERT INTO `sys_apis` VALUES (37, '2021-12-09 19:21:18', '2021-12-09 19:21:18', NULL, '/system/menu/menuTreeSelect', '获取菜单树', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (38, '2021-12-09 19:21:47', '2021-12-09 19:21:47', NULL, '/system/menu/menuRole', '获取角色菜单', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (39, '2021-12-09 19:22:42', '2021-12-09 19:22:42', NULL, '/system/menu/roleMenuTreeSelect/:roleId', '获取角色菜单树', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (40, '2021-12-09 19:23:17', '2021-12-09 19:23:17', NULL, '/system/menu/menuPaths', '获取角色菜单路径列表', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (41, '2021-12-09 19:23:40', '2021-12-09 19:23:40', NULL, '/system/menu/list', '获取菜单列表', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (42, '2021-12-09 19:24:09', '2021-12-09 19:24:09', NULL, '/system/menu/:menuId', '获取菜单信息', 'menu', 'GET');
INSERT INTO `sys_apis` VALUES (43, '2021-12-09 19:24:29', '2021-12-09 19:24:29', NULL, '/system/menu', '添加菜单信息', 'menu', 'POST');
INSERT INTO `sys_apis` VALUES (44, '2021-12-09 19:24:48', '2021-12-09 19:24:48', NULL, '/system/menu', '修改菜单信息', 'menu', 'PUT');
INSERT INTO `sys_apis` VALUES (45, '2021-12-09 19:25:10', '2021-12-09 19:25:10', NULL, '/system/menu/:menuId', '删除菜单信息', 'menu', 'DELETE');
INSERT INTO `sys_apis` VALUES (46, '2021-12-09 19:25:44', '2021-12-09 19:27:06', NULL, '/system/post/list', '获取岗位分页列表', 'post', 'GET');
INSERT INTO `sys_apis` VALUES (47, '2021-12-09 19:26:55', '2021-12-09 19:26:55', NULL, '/system/post/:postId', '获取岗位信息', 'post', 'GET');
INSERT INTO `sys_apis` VALUES (48, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/post', '添加岗位信息', 'post', 'POST');
INSERT INTO `sys_apis` VALUES (49, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/post', '修改岗位信息', 'post', 'PUT');
INSERT INTO `sys_apis` VALUES (50, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/post/:postId', '删除岗位信息', 'post', 'DELETE');
INSERT INTO `sys_apis` VALUES (51, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/list', '获取角色分页列表', 'role', 'GET');
INSERT INTO `sys_apis` VALUES (52, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/:roleId', '获取角色信息', 'role', 'GET');
INSERT INTO `sys_apis` VALUES (53, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role', '添加角色信息', 'role', 'POST');
INSERT INTO `sys_apis` VALUES (54, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role', '修改角色信息', 'role', 'PUT');
INSERT INTO `sys_apis` VALUES (55, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/:roleId', '删除角色信息', 'role', 'DELETE');
INSERT INTO `sys_apis` VALUES (56, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/changeStatus', '修改角色状态', 'role', 'PUT');
INSERT INTO `sys_apis` VALUES (57, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/dataScope', '修改角色部门权限', 'role', 'PUT');
INSERT INTO `sys_apis` VALUES (58, '2021-12-09 19:25:44', '2021-12-09 19:25:44', NULL, '/system/role/export', '导出角色信息', 'role', 'GET');
INSERT INTO `sys_apis` VALUES (59, '2021-12-09 19:50:57', '2021-12-09 19:50:57', NULL, '/system/api/list', '获取api分页列表', 'api', 'GET');
INSERT INTO `sys_apis` VALUES (60, '2021-12-09 19:51:26', '2021-12-09 19:51:26', NULL, '/system/api/all', '获取所有api', 'api', 'GET');
INSERT INTO `sys_apis` VALUES (61, '2021-12-09 19:51:54', '2021-12-09 19:51:54', NULL, '/system/api/getPolicyPathByRoleId', '获取角色拥有的api权限', 'api', 'GET');
INSERT INTO `sys_apis` VALUES (62, '2021-12-09 19:52:14', '2021-12-09 19:52:14', NULL, '/system/api/:id', '获取api信息', 'api', 'GET');
INSERT INTO `sys_apis` VALUES (63, '2021-12-09 19:52:35', '2021-12-09 19:52:35', NULL, '/system/api', '添加api信息', 'api', 'POST');
INSERT INTO `sys_apis` VALUES (64, '2021-12-09 19:52:50', '2021-12-09 19:52:50', NULL, '/system/api', '修改api信息', 'api', 'PUT');
INSERT INTO `sys_apis` VALUES (65, '2021-12-09 19:53:07', '2021-12-09 19:53:07', NULL, '/system/api/:id', '删除api信息', 'api', 'DELETE');
INSERT INTO `sys_apis` VALUES (66, NULL, NULL, NULL, '/device/falldowndevice/list', '显示报警器', 'falldowndevice', 'GET');
INSERT INTO `sys_apis` VALUES (67, NULL, '2026-09-28 17:47:50', NULL, 'research/Project/list', '显示项目', 'project', 'GET');

-- ----------------------------
-- Table structure for sys_configs
-- ----------------------------
DROP TABLE IF EXISTS `sys_configs`;
CREATE TABLE `sys_configs`  (
  `config_id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编码',
  `config_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ConfigName',
  `config_key` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ConfigKey',
  `config_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ConfigValue',
  `config_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否系统内置0，1',
  `is_frontend` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否前台',
  `remark` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'Remark',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_configs
-- ----------------------------
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for sys_depts
-- ----------------------------
DROP TABLE IF EXISTS `sys_depts`;
CREATE TABLE `sys_depts`  (
  `dept_id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` int NULL DEFAULT NULL COMMENT '上级部门',
  `dept_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门路径',
  `dept_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '部门名称',
  `sort` int NULL DEFAULT NULL COMMENT '排序',
  `leader` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机',
  `email` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_depts
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `dict_code` bigint NOT NULL AUTO_INCREMENT,
  `dict_sort` int NULL DEFAULT NULL COMMENT '排序',
  `dict_label` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签',
  `dict_value` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '值',
  `dict_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典类型',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态（0正常 1停用）',
  `css_class` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'CssClass',
  `list_class` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'ListClass',
  `is_default` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'IsDefault',
  `create_by` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` VALUES (1, 0, '男', '0', 'sys_user_sex', '0', '', '', '', 'admin', '', '男', '2021-11-30 14:58:18', '2021-11-30 14:58:18', NULL);
INSERT INTO `sys_dict_data` VALUES (2, 1, '女', '1', 'sys_user_sex', '0', '', '', '', 'admin', '', '女生', '2021-11-30 15:09:11', '2021-11-30 15:10:28', NULL);
INSERT INTO `sys_dict_data` VALUES (3, 2, '未知', '2', 'sys_user_sex', '0', '', '', '', 'admin', '', '未知', '2021-11-30 15:09:11', '2021-11-30 15:10:28', NULL);
INSERT INTO `sys_dict_data` VALUES (4, 0, '正常', '0', 'sys_normal_disable', '0', '', '', '', 'admin', '', '', '2021-12-01 15:58:50', '2021-12-01 15:58:50', NULL);
INSERT INTO `sys_dict_data` VALUES (5, 1, '停用', '1', 'sys_normal_disable', '0', '', '', '', 'admin', '', '', '2021-12-01 15:59:08', '2021-12-01 15:59:08', NULL);
INSERT INTO `sys_dict_data` VALUES (6, 0, '目录', 'M', 'sys_menu_type', '0', '', '', '', 'admin', '', '', '2021-12-02 09:49:12', '2021-12-02 09:49:12', NULL);
INSERT INTO `sys_dict_data` VALUES (7, 1, '菜单', 'C', 'sys_menu_type', '0', '', '', '', 'admin', '', '', '2021-12-02 09:49:35', '2021-12-02 09:49:52', NULL);
INSERT INTO `sys_dict_data` VALUES (8, 2, '按钮', 'F', 'sys_menu_type', '0', '', '', '', 'admin', '', '', '2021-12-02 09:49:35', '2021-12-02 09:49:35', NULL);
INSERT INTO `sys_dict_data` VALUES (9, 0, '显示', '0', 'sys_show_hide', '0', '', '', '', 'admin', '', '', '2021-12-02 09:56:40', '2021-12-02 09:56:40', NULL);
INSERT INTO `sys_dict_data` VALUES (10, 0, '隐藏', '1', 'sys_show_hide', '0', '', '', '', 'admin', '', '', '2021-12-02 09:56:52', '2021-12-02 09:56:52', NULL);
INSERT INTO `sys_dict_data` VALUES (11, 0, '是', '0', 'sys_num_yes_no', '0', '', '', '', 'admin', '', '', '2021-12-02 10:16:16', '2021-12-02 10:16:16', NULL);
INSERT INTO `sys_dict_data` VALUES (12, 1, '否', '1', 'sys_num_yes_no', '0', '', '', '', 'admin', '', '', '2021-12-02 10:16:26', '2021-12-02 10:16:26', NULL);
INSERT INTO `sys_dict_data` VALUES (13, 0, '是', '0', 'sys_yes_no', '0', '', '', '', 'admin', '', '', '2021-12-04 13:48:15', '2021-12-04 13:48:15', NULL);
INSERT INTO `sys_dict_data` VALUES (14, 0, '否', '1', 'sys_yes_no', '0', '', '', '', 'admin', '', '', '2021-12-04 13:48:21', '2021-12-04 13:48:21', NULL);
INSERT INTO `sys_dict_data` VALUES (15, 0, '创建(POST)', 'POST', 'sys_method_api', '0', '', '', '', 'admin', '', '', '2021-12-08 17:22:05', '2021-12-09 09:29:52', NULL);
INSERT INTO `sys_dict_data` VALUES (16, 1, '查询(GET)', 'GET', 'sys_method_api', '0', '', '', '', 'admin', '', '', '2021-12-08 17:22:24', '2021-12-09 09:29:59', NULL);
INSERT INTO `sys_dict_data` VALUES (17, 2, '修改(PUT)', 'PUT', 'sys_method_api', '0', '', '', '', 'admin', '', '', '2021-12-08 17:22:40', '2021-12-09 09:30:06', NULL);
INSERT INTO `sys_dict_data` VALUES (18, 3, '删除(DELETE)', 'DELETE', 'sys_method_api', '0', '', '', '', 'admin', '', '', '2021-12-08 17:22:54', '2021-12-09 09:30:13', NULL);

-- ----------------------------
-- Table structure for sys_dict_types
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_types`;
CREATE TABLE `sys_dict_types`  (
  `dict_id` bigint NOT NULL AUTO_INCREMENT,
  `dict_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名称',
  `dict_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `create_by` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`dict_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_dict_types
-- ----------------------------
INSERT INTO `sys_dict_types` VALUES (1, '用户性别', 'sys_user_sex', '0', 'admin', '', '性别列表', '2021-11-30 14:02:52', '2021-11-30 14:07:55', '2021-11-30 14:11:54');
INSERT INTO `sys_dict_types` VALUES (2, '用户性别', 'sys_user_sex', '0', 'admin', '', '用户性别列表', '2021-11-30 14:12:33', '2021-11-30 14:12:33', '2021-11-30 14:14:19');
INSERT INTO `sys_dict_types` VALUES (3, '的心', 'sfd', '0', 'admin', '', 'fs', '2021-11-30 14:13:22', '2021-11-30 14:13:22', '2021-11-30 14:14:19');
INSERT INTO `sys_dict_types` VALUES (4, '用户性别', 'sys_user_sex', '0', 'admin', '', '性别字典', '2021-11-30 14:15:25', '2021-11-30 14:15:25', NULL);
INSERT INTO `sys_dict_types` VALUES (5, 'df', 'da', '0', 'admin', '', 'sd', '2021-11-30 15:54:33', '2021-11-30 15:54:33', '2021-11-30 15:54:40');
INSERT INTO `sys_dict_types` VALUES (6, '系统开关', 'sys_normal_disable', '0', 'admin', '', '开关列表', '2021-12-01 15:57:58', '2021-12-01 15:57:58', NULL);
INSERT INTO `sys_dict_types` VALUES (7, '菜单类型', 'sys_menu_type', '0', 'admin', '', '菜单类型列表', '2021-12-02 09:48:48', '2021-12-02 09:56:12', NULL);
INSERT INTO `sys_dict_types` VALUES (8, '菜单状态', 'sys_show_hide', '0', 'admin', '', '菜单状态列表', '2021-12-02 09:55:59', '2021-12-02 09:55:59', NULL);
INSERT INTO `sys_dict_types` VALUES (9, '数字是否', 'sys_num_yes_no', '0', 'admin', '', '数字是否列表', '2021-12-02 10:13:29', '2021-12-02 10:13:40', '2021-12-02 10:15:07');
INSERT INTO `sys_dict_types` VALUES (10, '数字是否', 'sys_num_yes_no', '0', 'admin', '', '数字是否', '2021-12-02 10:13:29', '2021-12-02 10:13:29', NULL);
INSERT INTO `sys_dict_types` VALUES (11, '状态是否', 'sys_yes_no', '0', 'admin', '', '状态是否', '2021-12-04 13:47:57', '2021-12-04 13:47:57', NULL);
INSERT INTO `sys_dict_types` VALUES (12, '网络请求方法', 'sys_method_api', '0', 'admin', '', '网络请求方法列表', '2021-12-08 17:21:27', '2021-12-08 17:21:27', NULL);

-- ----------------------------
-- Table structure for sys_menus
-- ----------------------------
DROP TABLE IF EXISTS `sys_menus`;
CREATE TABLE `sys_menus`  (
  `menu_id` bigint NOT NULL AUTO_INCREMENT,
  `menu_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `parent_id` int NULL DEFAULT NULL,
  `sort` int NULL DEFAULT NULL,
  `icon` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `path` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_frame` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_link` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `menu_type` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_hide` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_keep_alive` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `is_affix` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否登录后固定显示在页面顶部sheet',
  `permission` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 73 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_menus
-- ----------------------------
INSERT INTO `sys_menus` VALUES (1, '系统设置', '', 0, 0, 'el-icon-s-tools', '/system', 'Layout', '1', '', 'M', '0', '0', '0', '', '0', 'admin', 'admin', '', '2021-12-02 11:04:08', '2021-12-04 11:04:45', NULL);
INSERT INTO `sys_menus` VALUES (3, '用户管理', '', 1, 1, 'el-icon-user', '/system/user', '/system/user/index', '1', '', 'C', '0', '1', '0', 'system:user:list', '0', 'admin', '', '', '2021-12-02 14:07:56', '2021-12-02 14:07:56', NULL);
INSERT INTO `sys_menus` VALUES (4, '添加用户', '', 3, 1, '', '', '', '', '', 'F', '0', '', '', 'system:user:add', '0', 'admin', '', '', '2021-12-03 13:36:33', '2021-12-03 13:36:33', NULL);
INSERT INTO `sys_menus` VALUES (5, '编辑用户', '', 3, 2, '', '', '', '', '', 'F', '0', '', '', 'system:user:edit', '0', 'admin', 'admin', '', '2021-12-03 13:48:13', '2026-09-28 14:26:39', NULL);
INSERT INTO `sys_menus` VALUES (6, '角色管理', '', 1, 1, 'el-icon-user-solid', '/system/role', '/system/role/index', '1', '', 'C', '0', '1', '0', 'system:role:list', '0', 'admin', 'admin', '', '2021-12-03 13:51:55', '2021-12-03 13:55:04', NULL);
INSERT INTO `sys_menus` VALUES (7, '菜单管理', '', 1, 2, 'el-icon-menu', '/system/menu', '/system/menu/index', '1', '', 'C', '0', '1', '0', 'system:menu:list', '0', 'admin', 'admin', '', '2021-12-03 13:54:44', '2021-12-03 13:58:55', NULL);
INSERT INTO `sys_menus` VALUES (8, '部门管理', '', 1, 3, 'el-icon-set-up', '/system/dept', '/system/dept/index', '1', '', 'C', '0', '1', '0', 'system:dept:list', '0', 'admin', '', '', '2021-12-03 13:58:36', '2021-12-03 13:58:36', NULL);
INSERT INTO `sys_menus` VALUES (9, '岗位管理', '', 1, 4, 'el-icon-s-flag', '/system/post', '/system/post/index', '1', '', 'C', '0', '1', '0', 'system:post:list', '0', 'admin', 'admin', '', '2021-12-03 13:54:44', '2026-09-28 21:30:34', NULL);
INSERT INTO `sys_menus` VALUES (10, '字典管理', '', 1, 5, 'el-icon-s-order', '/system/dict', '/system/dict/index', '1', '', 'C', '0', '1', '0', 'system:dict:list', '0', 'admin', '', '', '2021-12-03 13:54:44', '2021-12-03 13:54:44', NULL);
INSERT INTO `sys_menus` VALUES (11, '参数管理', '', 1, 6, 'el-icon-document', '/system/config', '/system/config/index', '1', '', 'C', '0', '1', '0', 'system:config:list', '0', 'admin', 'admin', '', '2021-12-03 13:54:44', '2021-12-03 17:06:35', NULL);
INSERT INTO `sys_menus` VALUES (12, '个人中心', NULL, 0, 2, 'el-icon-s-custom', '/personal', '/personal/index', '1', NULL, 'M', '0', '0', '0', NULL, '0', NULL, 'admin', NULL, NULL, '2022-04-25 09:28:40', NULL);
INSERT INTO `sys_menus` VALUES (13, '添加配置', '', 11, 1, '', '', '', '', '', 'F', '', '', '', 'system:config:add', '0', 'admin', '', '', '2021-12-06 17:19:19', '2021-12-06 17:19:19', NULL);
INSERT INTO `sys_menus` VALUES (14, '修改配置', '', 11, 1, '', '', '', '', '', 'F', '', '', '', 'system:config:edit', '0', 'admin', '', '', '2021-12-06 17:20:30', '2021-12-06 17:20:30', NULL);
INSERT INTO `sys_menus` VALUES (15, '删除配置', '', 11, 1, '', '', '', '', '', 'F', '', '', '', 'system:config:delete', '0', 'admin', '', '', '2021-12-06 17:23:52', '2021-12-06 17:23:52', NULL);
INSERT INTO `sys_menus` VALUES (16, '导出配置', '', 11, 1, '', '', '', '', '', 'F', '', '', '', 'system:config:export', '0', 'admin', '', '', '2021-12-06 17:24:41', '2021-12-06 17:24:41', NULL);
INSERT INTO `sys_menus` VALUES (17, '新增角色', '', 6, 1, '', '', '', '', '', 'F', '', '', '', 'system:role:add', '0', 'admin', '', '', '2021-12-06 17:43:35', '2021-12-06 17:43:35', NULL);
INSERT INTO `sys_menus` VALUES (18, '删除角色', '', 6, 1, '', '', '', '', '', 'F', '', '', '', 'system:role:delete', '0', 'admin', '', '', '2021-12-06 17:44:10', '2021-12-06 17:44:10', NULL);
INSERT INTO `sys_menus` VALUES (19, '修改角色', '', 6, 1, '', '', '', '', '', 'F', '', '', '', 'system:role:edit', '0', 'admin', '', '', '2021-12-06 17:44:48', '2021-12-06 17:44:48', NULL);
INSERT INTO `sys_menus` VALUES (20, '导出角色', '', 6, 1, '', '', '', '', '', 'F', '', '', '', 'system:role:export', '0', 'admin', '', '', '2021-12-06 17:45:25', '2021-12-06 17:45:25', NULL);
INSERT INTO `sys_menus` VALUES (21, '添加菜单', '', 7, 1, '', '', '', '', '', 'F', '', '', '', 'system:menu:add', '0', 'admin', '', '', '2021-12-06 17:46:01', '2021-12-06 17:46:01', NULL);
INSERT INTO `sys_menus` VALUES (22, '修改菜单', '', 7, 1, '', '', '', '', '', 'F', '', '', '', 'system:menu:edit', '0', 'admin', '', '', '2021-12-06 17:46:24', '2021-12-06 17:46:24', NULL);
INSERT INTO `sys_menus` VALUES (23, '删除菜单', '', 7, 1, '', '', '', '', '', 'F', '', '', '', 'system:menu:delete', '0', 'admin', '', '', '2021-12-06 17:46:47', '2021-12-06 17:46:47', NULL);
INSERT INTO `sys_menus` VALUES (24, '添加部门', '', 8, 1, '', '', '', '', '', 'F', '', '', '', 'system:dept:add', '0', 'admin', '', '', '2021-12-07 09:33:58', '2021-12-07 09:33:58', NULL);
INSERT INTO `sys_menus` VALUES (25, '编辑部门', '', 8, 1, '', '', '', '', '', 'F', '', '', '', 'system:dept:edit', '0', 'admin', '', '', '2021-12-07 09:34:39', '2021-12-07 09:34:39', NULL);
INSERT INTO `sys_menus` VALUES (26, '删除部门', '', 8, 1, '', '', '', '', '', 'F', '', '', '', 'system:dept:delete', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2021-12-07 09:36:26', NULL);
INSERT INTO `sys_menus` VALUES (27, '导出部门', '', 8, 1, '', '', '', '', '', 'F', '', '', '', 'system:dept:export', '0', 'admin', '', '', '2021-12-07 09:35:51', '2021-12-07 09:35:51', '2021-12-07 09:36:37');
INSERT INTO `sys_menus` VALUES (28, '添加岗位', '', 9, 1, '', '', '', '', '', 'F', '', '', '', 'system:post:add', '0', 'admin', '', '', '2021-12-07 09:35:09', '2021-12-07 09:35:09', NULL);
INSERT INTO `sys_menus` VALUES (29, '编辑岗位', '', 9, 1, '', '', '', '', '', 'F', '', '', '', 'system:post:edit', '0', 'admin', '', '', '2021-12-07 09:35:09', '2021-12-07 09:35:09', NULL);
INSERT INTO `sys_menus` VALUES (30, '删除岗位', '', 9, 1, '', '', '', '', '', 'F', '', '', '', 'system:post:delete', '0', 'admin', '', '', '2021-12-07 09:35:09', '2021-12-07 09:35:09', NULL);
INSERT INTO `sys_menus` VALUES (31, '导出岗位', '', 9, 1, '', '', '', '', '', 'F', '', '', '', 'system:post:export', '0', 'admin', '', '', '2021-12-07 09:35:09', '2021-12-07 09:35:09', NULL);
INSERT INTO `sys_menus` VALUES (32, '添加字典类型', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictT:add', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2026-09-29 16:48:21', NULL);
INSERT INTO `sys_menus` VALUES (33, '编辑字典类型', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictT:edit', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2026-09-29 16:48:13', NULL);
INSERT INTO `sys_menus` VALUES (34, '删除字典类型', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictT:delete', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2026-09-29 16:48:05', NULL);
INSERT INTO `sys_menus` VALUES (35, '导出字典类型', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictT:export', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2026-09-29 16:47:57', NULL);
INSERT INTO `sys_menus` VALUES (36, '新增字典数据', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictD:add', '0', 'admin', 'admin', '', '2021-12-07 09:35:09', '2026-09-29 16:48:34', NULL);
INSERT INTO `sys_menus` VALUES (37, '修改字典数据', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictD:edit', '0', 'admin', 'admin', '', '2021-12-07 09:48:04', '2026-09-29 16:48:42', NULL);
INSERT INTO `sys_menus` VALUES (38, '删除字典数据', '', 10, 1, '', '', '', '', '', 'F', '', '', '', 'system:dictD:delete', '0', 'admin', 'admin', '', '2021-12-07 09:48:42', '2026-09-29 16:48:52', NULL);
INSERT INTO `sys_menus` VALUES (39, 'API管理', '', 1, 1, 'iconfont icon-siweidaotu', '/system/api', '/system/api/index', '1', '', 'C', '0', '1', '0', 'system:api:list', '0', 'admin', '', '', '2021-12-09 09:09:13', '2021-12-09 09:09:13', NULL);
INSERT INTO `sys_menus` VALUES (40, '添加api', '', 39, 1, '', '/system/api', '', '', '', 'F', '', '', '', 'system:api:add', '0', 'admin', '', '', '2021-12-09 09:09:54', '2021-12-09 09:09:54', NULL);
INSERT INTO `sys_menus` VALUES (41, '编辑api', '', 39, 1, '', '/system/api', '', '', '', 'F', '', '', '', 'system:api:edit', '0', 'admin', '', '', '2021-12-09 09:10:38', '2021-12-09 09:10:38', NULL);
INSERT INTO `sys_menus` VALUES (42, '删除api', '', 39, 1, '', '/system/api', '', '', '', 'F', '', '', '', 'system:api:delete', '0', 'admin', '', '', '2021-12-09 09:11:11', '2021-12-09 09:11:11', NULL);
INSERT INTO `sys_menus` VALUES (43, '数据管理', NULL, 0, 3, 'el-icon-s-claim', '/device', 'Layout', '0', NULL, 'M', '0', '0', '0', NULL, '0', NULL, '', NULL, NULL, '2023-04-28 21:25:48', NULL);
INSERT INTO `sys_menus` VALUES (44, '校历', NULL, 43, 1, 'el-icon-date', '/device/schoolcalendar', '/device/schoolcalendar/index', '0', NULL, 'C', '0', '1', '0', 'device:schoolcalendar:list', '0', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (45, '跌倒报警器', NULL, 43, 2, 'el-icon-s-marketing', '/device/falldowndevice', '/device/falldowndevice/index', '0', NULL, 'C', '0', '0', '0', NULL, '0', NULL, '', NULL, NULL, '2021-12-26 22:28:35', NULL);
INSERT INTO `sys_menus` VALUES (46, '报警器地图', '', 43, 3, 'el-icon-location', '', '/layout/routerView/iframes', '1', '', 'C', '0', '0', '0', '', '0', NULL, 'admin', NULL, NULL, '2021-12-26 23:56:57', NULL);
INSERT INTO `sys_menus` VALUES (47, '添加报警器', NULL, 45, 1, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'device:falldowndevice:add', '0', '', NULL, NULL, '2021-12-30 19:19:52', NULL, NULL);
INSERT INTO `sys_menus` VALUES (48, '编辑报警器', NULL, 45, 2, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'device:falldowndevice:edit', '0', '', NULL, NULL, '2021-12-30 19:21:44', NULL, NULL);
INSERT INTO `sys_menus` VALUES (49, '删除报警器', NULL, 45, 3, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'device:falldowndevice:delete', '0', '', 'admin', NULL, '2021-12-30 19:22:18', '2026-09-28 17:28:02', NULL);
INSERT INTO `sys_menus` VALUES (53, '地图模式', NULL, 43, 4, 'fa fa-map-o', '/device/map', '/device/map/index', '1', NULL, 'C', '0', '1', '0', 'device:map:list', '0', NULL, '', NULL, NULL, '2022-01-13 23:43:31', NULL);
INSERT INTO `sys_menus` VALUES (54, '科研管理', NULL, 0, 4, 'fa fa-chrome', '/research', 'Layout', '0', NULL, 'M', '0', '0', '0', ' ', '0', NULL, 'admin', NULL, NULL, '2022-02-07 00:40:23', NULL);
INSERT INTO `sys_menus` VALUES (55, '科研项目', NULL, 54, 1, 'el-icon-c-scale-to-original', '/research/project', '/research/project/index', '0', NULL, 'C', '0', '1', '0', 'research:project:lis', '0', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (56, '科研论文', NULL, 54, 2, 'el-icon-notebook-2', '/research/paper', '/research/paper/index', '0', NULL, 'C', '0', '1', '0', NULL, '0', NULL, '', NULL, NULL, '2022-02-08 22:34:22', NULL);
INSERT INTO `sys_menus` VALUES (57, '专利', NULL, 54, 3, 'el-icon-bangzhu', '/research/patent', '/research/patent/index', '1', NULL, 'C', '0', '1', '0', NULL, '0', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (58, '原始数据', NULL, 43, 5, 'fa fa-camera-retro', '/radardata/rawdata', '/radardata/rawdata/index', '0', NULL, 'C', '0', '0', '0', NULL, '0', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (59, '添加原始数据', NULL, 58, 1, NULL, '', NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'radarData:rawData:add', '0', NULL, 'admin', NULL, NULL, '2023-04-28 22:00:56', NULL);
INSERT INTO `sys_menus` VALUES (60, '编辑原始数据', NULL, 58, 2, NULL, '', NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'radarData:rawData:edit', '0', NULL, 'admin', NULL, NULL, '2023-04-28 22:02:12', NULL);
INSERT INTO `sys_menus` VALUES (61, '删除原始数据', NULL, 58, 3, NULL, '', NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'radarData:rawData:delete', '0', NULL, 'admin', NULL, NULL, '2023-04-28 22:02:49', NULL);
INSERT INTO `sys_menus` VALUES (64, '教学管理', '', 0, 5, 'iconfont icon-xingqiu', '/teach', 'Layout', '1', '', 'M', '0', '0', '0', '', '0', NULL, NULL, '', NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (65, '课程管理', '', 64, 1, 'el-icon-document-copy', '/teach/course', '/teach/course/index', '1', '', 'C', '0', '1', '0', '', '0', NULL, NULL, '', NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (66, '编辑项目', '', 55, 1, '', '', '', '', '', 'F', '', '', '', 'research:project:edit', '0', 'admin', NULL, '', NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (67, '删除项目', '', 55, 2, '', NULL, '', '', '', 'F', '', '', '', 'research:project:delete', '0', NULL, NULL, '', NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (68, '添加项目', '', 55, 1, '', NULL, '', '', '', 'F', '', '', '', 'research:project:add', '0', NULL, NULL, '', NULL, NULL, NULL);
INSERT INTO `sys_menus` VALUES (69, '删除用户', NULL, 3, 3, NULL, '/system/user/delete', NULL, NULL, NULL, 'F', '0', '0', NULL, 'system:user:delete', '0', 'admin', NULL, NULL, '2026-09-28 14:26:28', NULL, NULL);
INSERT INTO `sys_menus` VALUES (70, '导出用户', NULL, 3, 4, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'system:user:export', '0', 'admin', NULL, NULL, '2026-09-28 15:44:54', NULL, NULL);
INSERT INTO `sys_menus` VALUES (71, '导出项目', NULL, 55, 4, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'research:project:export', '0', 'admin', NULL, NULL, '2026-09-28 16:38:27', NULL, NULL);
INSERT INTO `sys_menus` VALUES (72, '导出报警器', NULL, 45, 4, NULL, NULL, NULL, NULL, NULL, 'F', NULL, NULL, NULL, 'device:falldowndevice:export', '0', 'admin', NULL, NULL, '2026-09-28 17:27:55', NULL, NULL);

-- ----------------------------
-- Table structure for sys_posts
-- ----------------------------
DROP TABLE IF EXISTS `sys_posts`;
CREATE TABLE `sys_posts`  (
  `post_id` bigint NOT NULL AUTO_INCREMENT,
  `post_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '岗位名称',
  `post_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '岗位代码',
  `sort` int NULL DEFAULT NULL COMMENT '岗位排序',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `create_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_posts
-- ----------------------------
INSERT INTO `sys_posts` VALUES (1, '首席执行官', 'CEO', 0, '0', '首席执行官', 'admin', '', '2021-12-02 09:21:44', '2021-12-02 09:24:25', NULL);
INSERT INTO `sys_posts` VALUES (3, '首席技术执行官', 'CTO', 1, '0', '', 'admin', '', '2021-12-02 09:21:44', '2021-12-02 09:25:59', '2021-12-02 09:27:41');
INSERT INTO `sys_posts` VALUES (4, '首席技术执行官', 'CTO', 1, '0', '', 'admin', '', '2021-12-02 09:21:44', '2021-12-02 09:25:59', NULL);

-- ----------------------------
-- Table structure for sys_role_depts
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_depts`;
CREATE TABLE `sys_role_depts`  (
  `role_id` int NULL DEFAULT NULL,
  `dept_id` int NULL DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_depts
-- ----------------------------
INSERT INTO `sys_role_depts` VALUES (1, 2, 1);
INSERT INTO `sys_role_depts` VALUES (1, 3, 2);

-- ----------------------------
-- Table structure for sys_role_menus
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menus`;
CREATE TABLE `sys_role_menus`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` int NULL DEFAULT NULL,
  `menu_id` int NULL DEFAULT NULL,
  `role_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2390 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_role_menus
-- ----------------------------
INSERT INTO `sys_role_menus` VALUES (767, 2, 43, 'common');
INSERT INTO `sys_role_menus` VALUES (768, 2, 12, 'common');
INSERT INTO `sys_role_menus` VALUES (769, 2, 58, 'common');
INSERT INTO `sys_role_menus` VALUES (884, 3, 43, 'guest');
INSERT INTO `sys_role_menus` VALUES (885, 3, 44, 'guest');
INSERT INTO `sys_role_menus` VALUES (886, 3, 45, 'guest');
INSERT INTO `sys_role_menus` VALUES (887, 3, 47, 'guest');
INSERT INTO `sys_role_menus` VALUES (888, 3, 48, 'guest');
INSERT INTO `sys_role_menus` VALUES (889, 3, 49, 'guest');
INSERT INTO `sys_role_menus` VALUES (890, 3, 46, 'guest');
INSERT INTO `sys_role_menus` VALUES (891, 3, 53, 'guest');
INSERT INTO `sys_role_menus` VALUES (892, 3, 58, 'guest');
INSERT INTO `sys_role_menus` VALUES (893, 3, 59, 'guest');
INSERT INTO `sys_role_menus` VALUES (894, 3, 60, 'guest');
INSERT INTO `sys_role_menus` VALUES (895, 3, 61, 'guest');
INSERT INTO `sys_role_menus` VALUES (2324, 1, 1, NULL);
INSERT INTO `sys_role_menus` VALUES (2325, 1, 3, NULL);
INSERT INTO `sys_role_menus` VALUES (2326, 1, 4, NULL);
INSERT INTO `sys_role_menus` VALUES (2327, 1, 5, NULL);
INSERT INTO `sys_role_menus` VALUES (2328, 1, 69, NULL);
INSERT INTO `sys_role_menus` VALUES (2329, 1, 70, NULL);
INSERT INTO `sys_role_menus` VALUES (2330, 1, 6, NULL);
INSERT INTO `sys_role_menus` VALUES (2331, 1, 17, NULL);
INSERT INTO `sys_role_menus` VALUES (2332, 1, 18, NULL);
INSERT INTO `sys_role_menus` VALUES (2333, 1, 19, NULL);
INSERT INTO `sys_role_menus` VALUES (2334, 1, 20, NULL);
INSERT INTO `sys_role_menus` VALUES (2335, 1, 7, NULL);
INSERT INTO `sys_role_menus` VALUES (2336, 1, 21, NULL);
INSERT INTO `sys_role_menus` VALUES (2337, 1, 22, NULL);
INSERT INTO `sys_role_menus` VALUES (2338, 1, 23, NULL);
INSERT INTO `sys_role_menus` VALUES (2339, 1, 8, NULL);
INSERT INTO `sys_role_menus` VALUES (2340, 1, 24, NULL);
INSERT INTO `sys_role_menus` VALUES (2341, 1, 25, NULL);
INSERT INTO `sys_role_menus` VALUES (2342, 1, 26, NULL);
INSERT INTO `sys_role_menus` VALUES (2343, 1, 27, NULL);
INSERT INTO `sys_role_menus` VALUES (2344, 1, 9, NULL);
INSERT INTO `sys_role_menus` VALUES (2345, 1, 28, NULL);
INSERT INTO `sys_role_menus` VALUES (2346, 1, 29, NULL);
INSERT INTO `sys_role_menus` VALUES (2347, 1, 30, NULL);
INSERT INTO `sys_role_menus` VALUES (2348, 1, 31, NULL);
INSERT INTO `sys_role_menus` VALUES (2349, 1, 10, NULL);
INSERT INTO `sys_role_menus` VALUES (2350, 1, 32, NULL);
INSERT INTO `sys_role_menus` VALUES (2351, 1, 33, NULL);
INSERT INTO `sys_role_menus` VALUES (2352, 1, 34, NULL);
INSERT INTO `sys_role_menus` VALUES (2353, 1, 35, NULL);
INSERT INTO `sys_role_menus` VALUES (2354, 1, 36, NULL);
INSERT INTO `sys_role_menus` VALUES (2355, 1, 37, NULL);
INSERT INTO `sys_role_menus` VALUES (2356, 1, 38, NULL);
INSERT INTO `sys_role_menus` VALUES (2357, 1, 11, NULL);
INSERT INTO `sys_role_menus` VALUES (2358, 1, 13, NULL);
INSERT INTO `sys_role_menus` VALUES (2359, 1, 14, NULL);
INSERT INTO `sys_role_menus` VALUES (2360, 1, 15, NULL);
INSERT INTO `sys_role_menus` VALUES (2361, 1, 16, NULL);
INSERT INTO `sys_role_menus` VALUES (2362, 1, 39, NULL);
INSERT INTO `sys_role_menus` VALUES (2363, 1, 40, NULL);
INSERT INTO `sys_role_menus` VALUES (2364, 1, 41, NULL);
INSERT INTO `sys_role_menus` VALUES (2365, 1, 42, NULL);
INSERT INTO `sys_role_menus` VALUES (2366, 1, 12, NULL);
INSERT INTO `sys_role_menus` VALUES (2367, 1, 43, NULL);
INSERT INTO `sys_role_menus` VALUES (2368, 1, 44, NULL);
INSERT INTO `sys_role_menus` VALUES (2369, 1, 45, NULL);
INSERT INTO `sys_role_menus` VALUES (2370, 1, 47, NULL);
INSERT INTO `sys_role_menus` VALUES (2371, 1, 48, NULL);
INSERT INTO `sys_role_menus` VALUES (2372, 1, 49, NULL);
INSERT INTO `sys_role_menus` VALUES (2373, 1, 72, NULL);
INSERT INTO `sys_role_menus` VALUES (2374, 1, 46, NULL);
INSERT INTO `sys_role_menus` VALUES (2375, 1, 53, NULL);
INSERT INTO `sys_role_menus` VALUES (2376, 1, 58, NULL);
INSERT INTO `sys_role_menus` VALUES (2377, 1, 59, NULL);
INSERT INTO `sys_role_menus` VALUES (2378, 1, 60, NULL);
INSERT INTO `sys_role_menus` VALUES (2379, 1, 61, NULL);
INSERT INTO `sys_role_menus` VALUES (2380, 1, 54, NULL);
INSERT INTO `sys_role_menus` VALUES (2381, 1, 55, NULL);
INSERT INTO `sys_role_menus` VALUES (2382, 1, 66, NULL);
INSERT INTO `sys_role_menus` VALUES (2383, 1, 67, NULL);
INSERT INTO `sys_role_menus` VALUES (2384, 1, 68, NULL);
INSERT INTO `sys_role_menus` VALUES (2385, 1, 71, NULL);
INSERT INTO `sys_role_menus` VALUES (2386, 1, 56, NULL);
INSERT INTO `sys_role_menus` VALUES (2387, 1, 57, NULL);
INSERT INTO `sys_role_menus` VALUES (2388, 1, 64, NULL);
INSERT INTO `sys_role_menus` VALUES (2389, 1, 65, NULL);

-- ----------------------------
-- Table structure for sys_roles
-- ----------------------------
DROP TABLE IF EXISTS `sys_roles`;
CREATE TABLE `sys_roles`  (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名称',
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '状态',
  `role_key` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色代码',
  `data_scope` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据范围（1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限）',
  `role_sort` int NULL DEFAULT NULL COMMENT '角色排序',
  `flag` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '删除标识',
  `create_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_roles
-- ----------------------------
INSERT INTO `sys_roles` VALUES (1, '超管理员', '0', 'admin', '2', 1, NULL, 'admin', 'admin', NULL, NULL, '2026-09-29 18:52:44', NULL);
INSERT INTO `sys_roles` VALUES (2, '普通员工', '0', 'common', NULL, 2, NULL, '2021/12/25 21:09:12', 'admin', NULL, NULL, '2023-04-28 21:37:07', NULL);
INSERT INTO `sys_roles` VALUES (3, '临时客户', '0', 'guest', NULL, 3, NULL, 'admin', NULL, '测试', '2021-12-25 23:18:56', '2023-05-04 16:53:30', NULL);

-- ----------------------------
-- Table structure for sys_users
-- ----------------------------
DROP TABLE IF EXISTS `sys_users`;
CREATE TABLE `sys_users`  (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `nick_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `role_id` int NULL DEFAULT NULL,
  `salt` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `email` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `dept_id` int NULL DEFAULT NULL,
  `post_id` int NULL DEFAULT NULL,
  `create_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `update_by` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `delete_time` datetime NULL DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `role_ids` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '多角色',
  `post_ids` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '多岗位',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_users
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.

-- ----------------------------
-- Table structure for teach_course
-- ----------------------------
DROP TABLE IF EXISTS `teach_course`;
CREATE TABLE `teach_course`  (
  `Id` bigint NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `CourseCode` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课程编号',
  `CourseName` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课程名称',
  `CourseType` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '课程类型（必修/选修/公共课等）',
  `Credit` decimal(6, 2) NULL DEFAULT NULL COMMENT '学分',
  `TotalHours` int NULL DEFAULT NULL COMMENT '总学时',
  `TeacherName` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '授课教师',
  `TeacherId` bigint NULL DEFAULT NULL COMMENT '教师ID（关联sys_users）',
  `Semester` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学期（如2026-2027-1）',
  `Classroom` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '上课地点',
  `Schedule` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '上课时间安排',
  `MaxStudents` int NULL DEFAULT NULL COMMENT '最大选课人数',
  `CurrentStudents` int NULL DEFAULT 0 COMMENT '当前选课人数',
  `Status` varchar(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '状态（0=正常，1=停用）',
  `Remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `CreateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '创建者',
  `UpdateBy` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '更新者',
  `CreateTime` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `UpdateTime` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `DeleteTime` datetime NULL DEFAULT NULL COMMENT '删除时间',
  PRIMARY KEY (`Id`) USING BTREE,
  UNIQUE INDEX `Id_UNIQUE`(`Id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '教师课程信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teach_course
-- ----------------------------
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.
-- Private or business data omitted from public initialization.


-- Public classroom fixture only. admin / admin123 is intentionally public.
-- Change this password before allowing access outside a private demo environment.
INSERT INTO sys_depts(dept_id,parent_id,dept_path,dept_name,sort,status,create_by)
VALUES (1,0,'0','演示组织',0,'0','admin'),(2,1,'0,1','演示部门',1,'0','admin');
INSERT INTO sys_users(user_id,nick_name,username,password,role_id,role_ids,post_id,post_ids,dept_id,status,create_by,create_time)
VALUES (1,'演示管理员','admin','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2',1,'1',1,'1',2,'0','admin',NOW());

SET FOREIGN_KEY_CHECKS = 1;
