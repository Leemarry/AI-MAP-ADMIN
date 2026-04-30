-- =====================================================
-- my_user_db 完整数据库初始化脚本
-- 包含：所有表结构、默认数据、角色权限体系、公司菜单授权
-- 执行方式：删除整个数据库后直接执行本脚本即可重建
-- 数据库：my_user_db
-- 字符集：utf8mb4
-- =====================================================

DROP TABLE IF EXISTS `user_role_relation`;
DROP TABLE IF EXISTS `sys_role_menu`;
DROP TABLE IF EXISTS `sys_company_menu`;
DROP TABLE IF EXISTS `sys_menu`;
DROP TABLE IF EXISTS `roles`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `sys_company`;

-- =====================================================
-- 1. 用户表（users）
-- =====================================================
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(100) NOT NULL COMMENT '密码（MD5+salt加密存储）',
  `salt` varchar(32) DEFAULT NULL COMMENT '密码加密盐值',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称/显示名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` bigint DEFAULT NULL COMMENT '头像ID',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0=未知 1=男 2=女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态 1=正常 0=禁用 2=未激活',
  `user_type` tinyint DEFAULT 1 COMMENT '用户类型 1=普通用户 2=管理员 9=超级管理员',
  `company_id` bigint DEFAULT NULL COMMENT '所属公司ID',
  `last_login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username_company_unique` (`username`, `company_id`),
  KEY `idx_email` (`email`),
  KEY `idx_phone` (`phone`),
  KEY `idx_company_id` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 角色表（roles）
-- 唯一索引：(role_code, company_id)，允许不同公司拥有同名角色类型
-- SUPER_ADMIN 的 company_id=NULL，全局唯一
-- =====================================================
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码（角色类型标识，如：SUPER_ADMIN/COMPANY_ADMIN/COMPANY_VIP/COMPANY_USER）',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称（显示用）',
  `role_desc` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '角色状态 1=正常 0=禁用',
  `sort` int DEFAULT 100 COMMENT '角色排序（数字越小越靠前）',
  `company_id` bigint DEFAULT NULL COMMENT '所属公司ID（NULL表示全局角色，仅SUPER_ADMIN使用）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_code_company_unique` (`role_code`, `company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 3. 用户角色关联表（user_role_relation）
-- =====================================================
CREATE TABLE `user_role_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关联创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '关联更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_role_unique` (`user_id`, `role_id`),
  KEY `role_id_index` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =====================================================
-- 4. 公司表（sys_company）
-- =====================================================
CREATE TABLE `sys_company` (
  `company_id` bigint NOT NULL AUTO_INCREMENT COMMENT '公司ID',
  `company_name` varchar(100) NOT NULL COMMENT '公司名称',
  `company_address` varchar(255) DEFAULT '' COMMENT '公司地址',
  `company_contact` varchar(50) DEFAULT '' COMMENT '公司联系人',
  `company_phone` varchar(20) DEFAULT '' COMMENT '公司电话',
  `company_email` varchar(100) DEFAULT '' COMMENT '公司邮箱',
  `company_intro` text DEFAULT NULL COMMENT '公司简介',
  `logo_id` bigint DEFAULT NULL COMMENT '公司logo附件ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司信息表';

-- =====================================================
-- 5. 菜单表（sys_menu）
-- 支持树形结构：目录(menu_type=1) -> 菜单(menu_type=2) -> 按钮(menu_type=3)
-- 菜单为全局统一维护，通过角色菜单关联+公司菜单授权实现权限差异化
-- =====================================================
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint DEFAULT 0 COMMENT '父菜单ID（0表示顶级菜单）',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `menu_code` varchar(50) NOT NULL COMMENT '菜单编码（唯一标识）',
  `menu_type` tinyint NOT NULL DEFAULT 2 COMMENT '菜单类型 1=目录 2=菜单 3=按钮',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '菜单图标',
  `sort` int DEFAULT 100 COMMENT '排序（数字越小越靠前）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 1=正常 0=禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `menu_code_unique` (`menu_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

-- =====================================================
-- 6. 角色菜单关联表（sys_role_menu）
-- =====================================================
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_menu_unique` (`role_id`, `menu_id`),
  KEY `menu_id_index` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 7. 公司菜单授权表（sys_company_menu）
-- 超级管理员通过此表控制各公司可用的菜单范围
-- 公司管理员只能分配已授权给公司的菜单
-- 用户查询菜单时同时过滤：角色关联 + 公司授权
-- =====================================================
CREATE TABLE `sys_company_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `company_id` bigint NOT NULL COMMENT '公司ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `company_menu_unique` (`company_id`, `menu_id`),
  KEY `menu_id_index` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司菜单授权表';

-- =====================================================
-- 8. 插入公司数据
-- =====================================================
INSERT INTO `sys_company` (`company_id`, `company_name`, `company_address`, `company_contact`, `company_phone`, `company_email`, `company_intro`) VALUES
(1, '默认公司', '北京市朝阳区', '张三', '010-12345678', 'info@default.com', '系统默认公司'),
(2, '星辰科技', '上海市浦东新区', '李四', '021-87654321', 'info@startech.com', '星辰科技有限责任公司');

-- =====================================================
-- 9. 插入角色数据
-- SUPER_ADMIN: company_id=NULL（全局角色，跨公司可用）
-- 每个公司独立拥有 COMPANY_ADMIN / COMPANY_VIP / COMPANY_USER
-- =====================================================
INSERT INTO `roles` (`id`, `role_code`, `role_name`, `role_desc`, `status`, `sort`, `company_id`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有系统所有操作权限，可管理所有用户、角色、权限，可授权公司菜单', 1, 1, NULL),
(2, 'COMPANY_ADMIN', '公司管理员', '默认公司-拥有本公司用户管理、角色分配、内容管理、媒体管理权限', 1, 2, 1),
(3, 'COMPANY_VIP', '公司VIP用户', '默认公司-拥有本公司内容管理、媒体管理、文件管理权限', 1, 3, 1),
(4, 'COMPANY_USER', '公司普通用户', '默认公司-拥有本公司基础功能使用权限', 1, 4, 1),
(5, 'COMPANY_ADMIN', '公司管理员', '星辰科技-拥有本公司用户管理、角色分配、内容管理、媒体管理权限', 1, 2, 2),
(6, 'COMPANY_VIP', '公司VIP用户', '星辰科技-拥有本公司内容管理、媒体管理、文件管理权限', 1, 3, 2),
(7, 'COMPANY_USER', '公司普通用户', '星辰科技-拥有本公司基础功能使用权限', 1, 4, 2);

-- =====================================================
-- 10. 插入菜单数据（树形结构：目录 -> 菜单 -> 按钮）
-- =====================================================

-- 仪表盘（独立菜单，无子菜单）
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(1, 0, '仪表盘', 'DASHBOARD', 2, '/', 'fa-gauge-high', 1, 1);

-- 一级目录
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(2, 0, '系统管理', 'SYSTEM',    1, NULL, 'fa-gear',               90, 1),
(3, 0, '内容管理', 'CONTENT',   1, NULL, 'fa-file-lines',         50, 1),
(4, 0, '媒体管理', 'MEDIA',     1, NULL, 'fa-photo-film',         60, 1),
(5, 0, '开发工具', 'TOOLS',     1, NULL, 'fa-screwdriver-wrench', 70, 1),
(6, 0, '文件管理', 'FILES',     2, '/files', 'fa-folder-open',        80, 1);

-- 二级菜单 - 系统管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(7,  2, '用户管理', 'USER_MANAGE',     2, '/users',          'fa-users',       1, 1),
(8,  2, '角色管理', 'ROLE_MANAGE',     2, '/roles',          'fa-user-shield', 2, 1),
(9,  2, '公司管理', 'COMPANY_MANAGE',  2, '/company',        'fa-building',    3, 1),
(10, 2, '菜单管理', 'MENU_MANAGE',     2, '/menus',          'fa-bars',        4, 1);

-- 二级菜单 - 内容管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(11, 3, '文章管理', 'ARTICLE_MANAGE',   2, '/articles',  'fa-newspaper', 1, 1),
(12, 3, '分类管理', 'CATEGORY_MANAGE',  2, '/categories', 'fa-tags',     2, 1);

-- 二级菜单 - 媒体管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(13, 4, '视频管理', 'VIDEO_MANAGE', 2, '/media/video', 'fa-video', 1, 1),
(14, 4, '图片管理', 'IMAGE_MANAGE', 2, '/media/image', 'fa-image', 2, 1);

-- 二级菜单 - 开发工具下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(15, 5, '代码编辑器',   'EDITOR',         2, '/editor',        'fa-code',       1, 1),
(16, 5, '数据分析',     'ANALYSIS',       2, '/analysis',      'fa-chart-line', 2, 1),
(17, 5, '数据库表管理', 'DATABASE_TABLE', 2, '/database-table', 'fa-database',  3, 1);

-- 二级菜单 - 新增缺失菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(41, 5, '智能体管理', 'AGENTS',  2, '/agents',   'fa-robot',          4, 1),
(42, 5, '项目管理',   'PROJECTS', 2, '/projects', 'fa-diagram-project', 5, 1),
(43, 5, '团队管理',   'TEAM',     2, '/team',     'fa-user-group',      6, 1),
(44, 2, '基本设置',   'SETTINGS', 2, '/settings', 'fa-sliders',         5, 1);

-- 文件管理（独立菜单，无子菜单按钮，id=6, path=/files）

-- 三级按钮 - 用户管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(18, 7, '新增用户', 'USER_CREATE', 3, NULL, NULL, 1, 1),
(19, 7, '编辑用户', 'USER_UPDATE', 3, NULL, NULL, 2, 1),
(20, 7, '删除用户', 'USER_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 角色管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(21, 8, '新增角色', 'ROLE_CREATE',  3, NULL, NULL, 1, 1),
(22, 8, '编辑角色', 'ROLE_UPDATE',  3, NULL, NULL, 2, 1),
(23, 8, '删除角色', 'ROLE_DELETE',  3, NULL, NULL, 3, 1),
(24, 8, '分配权限', 'ROLE_ASSIGN',  3, NULL, NULL, 4, 1);

-- 三级按钮 - 公司管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(25, 9, '新增公司', 'COMPANY_CREATE', 3, NULL, NULL, 1, 1),
(26, 9, '编辑公司', 'COMPANY_UPDATE', 3, NULL, NULL, 2, 1),
(27, 9, '删除公司', 'COMPANY_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 菜单管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(28, 10, '新增菜单', 'MENU_CREATE', 3, NULL, NULL, 1, 1),
(29, 10, '编辑菜单', 'MENU_UPDATE', 3, NULL, NULL, 2, 1),
(30, 10, '删除菜单', 'MENU_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 文章管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(31, 11, '新增文章', 'ARTICLE_CREATE', 3, NULL, NULL, 1, 1),
(32, 11, '编辑文章', 'ARTICLE_UPDATE', 3, NULL, NULL, 2, 1),
(33, 11, '删除文章', 'ARTICLE_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 分类管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(34, 12, '新增分类', 'CATEGORY_CREATE', 3, NULL, NULL, 1, 1),
(35, 12, '编辑分类', 'CATEGORY_UPDATE', 3, NULL, NULL, 2, 1),
(36, 12, '删除分类', 'CATEGORY_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 视频管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(37, 13, '上传视频', 'VIDEO_UPLOAD', 3, NULL, NULL, 1, 1),
(38, 13, '删除视频', 'VIDEO_DELETE', 3, NULL, NULL, 2, 1);

-- 三级按钮 - 图片管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(39, 14, '上传图片', 'IMAGE_UPLOAD', 3, NULL, NULL, 1, 1),
(40, 14, '删除图片', 'IMAGE_DELETE', 3, NULL, NULL, 2, 1);

-- 三级按钮 - 智能体管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(45, 41, '创建智能体', 'AGENT_CREATE', 3, NULL, NULL, 1, 1),
(46, 41, '编辑智能体', 'AGENT_UPDATE', 3, NULL, NULL, 2, 1),
(47, 41, '删除智能体', 'AGENT_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 项目管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(48, 42, '创建项目', 'PROJECT_CREATE', 3, NULL, NULL, 1, 1),
(49, 42, '编辑项目', 'PROJECT_UPDATE', 3, NULL, NULL, 2, 1),
(50, 42, '删除项目', 'PROJECT_DELETE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 团队管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(51, 43, '添加成员', 'TEAM_MEMBER_ADD', 3, NULL, NULL, 1, 1),
(52, 43, '编辑成员', 'TEAM_MEMBER_UPDATE', 3, NULL, NULL, 2, 1),
(53, 43, '移除成员', 'TEAM_MEMBER_REMOVE', 3, NULL, NULL, 3, 1);

-- 三级按钮 - 基本设置下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(54, 44, '保存设置', 'SETTINGS_SAVE', 3, NULL, NULL, 1, 1);

-- =====================================================
-- 11. 插入角色菜单关联数据
-- SUPER_ADMIN: 所有菜单和按钮
-- COMPANY_ADMIN(默认公司): 仪表盘 + 系统管理(用户/角色/公司+按钮) + 内容管理 + 媒体管理 + 文件管理
-- COMPANY_VIP(默认公司): 仪表盘 + 内容管理 + 媒体管理 + 文件管理
-- COMPANY_USER(默认公司): 仪表盘 + 文件管理
-- COMPANY_ADMIN(星辰科技): 仪表盘 + 系统管理(用户/角色+按钮) + 内容管理 + 媒体管理 + 文件管理
-- COMPANY_VIP(星辰科技): 仪表盘 + 内容管理 + 媒体管理 + 文件管理
-- COMPANY_USER(星辰科技): 仪表盘 + 文件管理
-- =====================================================

-- SUPER_ADMIN（角色ID=1）：所有菜单和按钮
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
(1, 7), (1, 8), (1, 9), (1, 10),
(1, 11), (1, 12), (1, 13), (1, 14),
(1, 15), (1, 16), (1, 17), (1, 41), (1, 42), (1, 43), (1, 44),
(1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24),
(1, 25), (1, 26), (1, 27),
(1, 28), (1, 29), (1, 30),
(1, 31), (1, 32), (1, 33),
(1, 34), (1, 35), (1, 36),
(1, 37), (1, 38), (1, 39), (1, 40),
(1, 45), (1, 46), (1, 47), (1, 48), (1, 49), (1, 50),
(1, 51), (1, 52), (1, 53), (1, 54);

-- COMPANY_ADMIN 默认公司（角色ID=2）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1),
(2, 2), (2, 7), (2, 18), (2, 19), (2, 20),
(2, 8), (2, 21), (2, 22), (2, 23), (2, 24),
(2, 9), (2, 25), (2, 26), (2, 27),
(2, 3), (2, 11), (2, 31), (2, 32), (2, 33),
(2, 12), (2, 34), (2, 35), (2, 36),
(2, 4), (2, 13), (2, 37), (2, 38),
(2, 14), (2, 39), (2, 40),
(2, 6);

-- COMPANY_VIP 默认公司（角色ID=3）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1),
(3, 3), (3, 11), (3, 31), (3, 32), (3, 33),
(3, 12), (3, 34), (3, 35), (3, 36),
(3, 4), (3, 13), (3, 37), (3, 38),
(3, 14), (3, 39), (3, 40),
(3, 6);

-- COMPANY_USER 默认公司（角色ID=4）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(4, 1), (4, 6);

-- COMPANY_ADMIN 星辰科技（角色ID=5）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(5, 1),
(5, 2), (5, 7), (5, 18), (5, 19), (5, 20),
(5, 8), (5, 21), (5, 22), (5, 23), (5, 24),
(5, 3), (5, 11), (5, 31), (5, 32), (5, 33),
(5, 12), (5, 34), (5, 35), (5, 36),
(5, 4), (5, 13), (5, 37), (5, 38),
(5, 14), (5, 39), (5, 40),
(5, 6);

-- COMPANY_VIP 星辰科技（角色ID=6）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(6, 1),
(6, 3), (6, 11), (6, 31), (6, 32), (6, 33),
(6, 12), (6, 34), (6, 35), (6, 36),
(6, 4), (6, 13), (6, 37), (6, 38),
(6, 14), (6, 39), (6, 40),
(6, 6);

-- COMPANY_USER 星辰科技（角色ID=7）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(7, 1), (7, 6);

-- =====================================================
-- 12. 插入公司菜单授权数据（sys_company_menu）
-- 超级管理员授权给各公司可用的菜单范围
-- 默认公司：除菜单管理、开发工具外的所有菜单
-- 星辰科技：除菜单管理、公司管理、开发工具外的所有菜单
-- =====================================================

-- 默认公司（company_id=1）授权菜单
INSERT INTO `sys_company_menu` (`company_id`, `menu_id`) VALUES
(1, 1),
(1, 2), (1, 7), (1, 8), (1, 9), (1, 44),
(1, 18), (1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24),
(1, 25), (1, 26), (1, 27),
(1, 3), (1, 11), (1, 12),
(1, 31), (1, 32), (1, 33),
(1, 34), (1, 35), (1, 36),
(1, 4), (1, 13), (1, 14),
(1, 37), (1, 38), (1, 39), (1, 40),
(1, 6),
(1, 54);

-- 星辰科技（company_id=2）授权菜单
INSERT INTO `sys_company_menu` (`company_id`, `menu_id`) VALUES
(2, 1),
(2, 2), (2, 7), (2, 8), (2, 44),
(2, 18), (2, 19), (2, 20),
(2, 21), (2, 22), (2, 23), (2, 24),
(2, 3), (2, 11), (2, 12),
(2, 31), (2, 32), (2, 33),
(2, 34), (2, 35), (2, 36),
(2, 4), (2, 13), (2, 14),
(2, 37), (2, 38), (2, 39), (2, 40),
(2, 6),
(2, 54);

-- =====================================================
-- 13. 插入用户数据
-- admin: 超级管理员，不属于任何公司
-- admin_a / vip_a / user_a: 默认公司用户
-- admin_b / vip_b / user_b: 星辰科技用户
-- 密码统一为：123456，盐值各不同
-- 加密方式：MD5(密码 + 盐值)
-- =====================================================
INSERT INTO `users` (`id`, `username`, `password`, `salt`, `nickname`, `email`, `phone`, `gender`, `status`, `user_type`, `company_id`) VALUES
(1, 'admin',   MD5(CONCAT('123456', 'a1b2c3d4e5f6g7h8')), 'a1b2c3d4e5f6g7h8', '超级管理员',     'admin@example.com',     '13800000001', 1, 1, 9, NULL),
(2, 'admin_a', MD5(CONCAT('123456', 'b2c3d4e5f6g7h8i9')), 'b2c3d4e5f6g7h8i9', '默认公司管理员', 'admin_a@default.com',   '13800000002', 1, 1, 2, 1),
(3, 'vip_a',   MD5(CONCAT('123456', 'c3d4e5f6g7h8i9j0')), 'c3d4e5f6g7h8i9j0', '默认公司VIP',    'vip_a@default.com',     '13800000003', 2, 1, 1, 1),
(4, 'user_a',  MD5(CONCAT('123456', 'd4e5f6g7h8i9j0k1')), 'd4e5f6g7h8i9j0k1', '默认公司用户',   'user_a@default.com',    '13800000004', 1, 1, 1, 1),
(5, 'admin_b', MD5(CONCAT('123456', 'e5f6g7h8i9j0k1l2')), 'e5f6g7h8i9j0k1l2', '星辰科技管理员', 'admin_b@startech.com',  '13800000005', 1, 1, 2, 2),
(6, 'vip_b',   MD5(CONCAT('123456', 'f6g7h8i9j0k1l2m3')), 'f6g7h8i9j0k1l2m3', '星辰科技VIP',    'vip_b@startech.com',    '13800000006', 2, 1, 1, 2),
(7, 'user_b',  MD5(CONCAT('123456', 'g7h8i9j0k1l2m3n4')), 'g7h8i9j0k1l2m3n4', '星辰科技用户',   'user_b@startech.com',   '13800000007', 1, 1, 1, 2);

-- =====================================================
-- 14. 插入用户角色关联数据
-- =====================================================
INSERT INTO `user_role_relation` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6),
(7, 7);

-- =====================================================
-- 初始化完成
-- 超级管理员：admin / 123456
-- 默认公司：admin_a/123456, vip_a/123456, user_a/123456
-- 星辰科技：admin_b/123456, vip_b/123456, user_b/123456
-- 角色体系：SUPER_ADMIN / COMPANY_ADMIN / COMPANY_VIP / COMPANY_USER
-- 菜单结构：4个目录 + 17个菜单 + 33个按钮 = 54个菜单项
-- 公司菜单授权：默认公司(不含菜单管理/开发工具)、星辰科技(不含菜单管理/公司管理/开发工具)
-- =====================================================
