-- =====================================================
-- RBAC 权限系统初始化脚本
-- 包含：公司表、菜单表、角色菜单关联表、字段扩展、初始数据
-- 执行数据库：my_user_db
-- 执行顺序：需在 my_user_db.sql 之后执行
-- =====================================================

-- =====================================================
-- 1. 创建系统公司信息表（sys_company）
-- 用于多公司/多租户场景，每个公司独立管理用户和角色
-- =====================================================
DROP TABLE IF EXISTS `sys_company`;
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公司信息表';

-- =====================================================
-- 2. 创建系统菜单表（sys_menu）
-- 支持树形结构：目录 -> 菜单 -> 按钮（三级）
-- =====================================================
DROP TABLE IF EXISTS `sys_menu`;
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
-- 3. 修改用户表（users）- 新增公司ID字段
-- company_id 为 NULL 表示未分配公司
-- =====================================================
ALTER TABLE `users` ADD COLUMN `company_id` bigint DEFAULT NULL COMMENT '所属公司ID' AFTER `user_type`;

-- =====================================================
-- 4. 修改角色表（roles）- 新增公司ID字段
-- company_id 为 NULL 表示全局角色（跨公司可用）
-- =====================================================
ALTER TABLE `roles` ADD COLUMN `company_id` bigint DEFAULT NULL COMMENT '所属公司ID（NULL表示全局角色）' AFTER `sort`;

-- =====================================================
-- 5. 创建角色菜单关联表（sys_role_menu）
-- 实现角色与菜单的多对多关联，外键关联 roles 和 sys_menu
-- =====================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_menu_unique` (`role_id`, `menu_id`) COMMENT '角色菜单联合唯一',
  KEY `menu_id_index` (`menu_id`) COMMENT '菜单ID索引',
  CONSTRAINT `fk_role_menu_role_id` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_role_menu_menu_id` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 6. 插入默认公司数据
-- =====================================================
INSERT INTO `sys_company` (`company_id`, `company_name`, `company_address`, `company_contact`, `company_phone`, `company_email`, `company_intro`) 
VALUES (1, '默认公司', '', '', '', '', '系统默认公司');

-- =====================================================
-- 7. 清理旧角色数据并插入新角色
-- 新角色体系：超级管理员、公司管理员、公司VIP、普通用户
-- 需先清理旧的用户角色关联，再清理旧角色，最后插入新角色
-- =====================================================

-- 清理旧的用户角色关联数据
DELETE FROM `user_role_relation`;

-- 清理旧的角色数据
DELETE FROM `roles`;

-- 重置角色表自增ID
ALTER TABLE `roles` AUTO_INCREMENT = 1;

-- 插入新角色数据
-- SUPER_ADMIN: company_id=NULL（全局角色，跨公司可用）
-- COMPANY_ADMIN: company_id=1（属于默认公司）
-- COMPANY_VIP: company_id=1（属于默认公司）
-- USER: company_id=NULL（全局角色，所有公司可用）
INSERT INTO `roles` (`id`, `role_code`, `role_name`, `role_desc`, `status`, `sort`, `company_id`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有系统所有操作权限，可管理所有用户、角色、权限', 1, 1, NULL),
(2, 'COMPANY_ADMIN', '公司管理员', '拥有本公司用户管理、角色分配权限', 1, 2, 1),
(3, 'COMPANY_VIP', '公司VIP用户', '拥有本公司VIP功能权限', 1, 3, 1),
(4, 'USER', '普通用户', '仅拥有个人中心操作、基础功能使用权限', 1, 4, NULL);

-- =====================================================
-- 8. 插入默认菜单数据（树形结构）
-- 三级结构：目录(menu_type=1) -> 菜单(menu_type=2) -> 按钮(menu_type=3)
-- =====================================================

-- 一级目录
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(1,  0, '仪表盘',   'DASHBOARD', 1, '/',              'fa-gauge-high',         1,  1),
(2,  0, '系统管理', 'SYSTEM',    1, NULL,             'fa-gear',               90, 1),
(3,  0, '内容管理', 'CONTENT',   1, NULL,             'fa-file-lines',         50, 1),
(4,  0, '媒体管理', 'MEDIA',     1, NULL,             'fa-photo-film',         60, 1),
(5,  0, '开发工具', 'TOOLS',     1, NULL,             'fa-screwdriver-wrench', 70, 1),
(6,  0, '文件管理', 'FILES',     1, '/files',         'fa-folder-open',        80, 1);

-- 二级菜单 - 系统管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(7,  2, '用户管理', 'USER_MANAGE',     2, '/users',          'fa-users',       1, 1),
(8,  2, '角色管理', 'ROLE_MANAGE',     2, '/roles',          'fa-user-shield', 2, 1),
(9,  2, '公司管理', 'COMPANY_MANAGE',  2, '/company',        'fa-building',    3, 1),
(10, 2, '菜单管理', 'MENU_MANAGE',     2, '/menus',          'fa-bars',        4, 1);

-- 二级菜单 - 内容管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(11, 3, '文章管理', 'ARTICLE_MANAGE',   2, '/articles',  NULL, 1, 1),
(12, 3, '分类管理', 'CATEGORY_MANAGE',  2, '/categories', NULL, 2, 1);

-- 二级菜单 - 媒体管理下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(13, 4, '视频管理', 'VIDEO_MANAGE', 2, '/media/video', NULL, 1, 1),
(14, 4, '图片管理', 'IMAGE_MANAGE', 2, '/media/image', NULL, 2, 1);

-- 二级菜单 - 开发工具下
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_code`, `menu_type`, `path`, `icon`, `sort`, `status`) VALUES
(15, 5, '代码编辑器',   'EDITOR',         2, '/editor',        NULL, 1, 1),
(16, 5, '数据分析',     'ANALYSIS',       2, '/analysis',      NULL, 2, 1),
(17, 5, '数据库表管理', 'DATABASE_TABLE', 2, '/database-table', NULL, 3, 1);

-- =====================================================
-- 9. 插入角色菜单关联数据
-- SUPER_ADMIN: 所有菜单
-- COMPANY_ADMIN: 仪表盘、系统管理(用户/角色/公司)、内容管理(全部)、媒体管理(全部)、文件管理
-- COMPANY_VIP: 仪表盘、内容管理(全部)、媒体管理(全部)、文件管理
-- USER: 仪表盘、文件管理
-- =====================================================

-- SUPER_ADMIN（角色ID=1）：拥有所有菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1),  (1, 2),  (1, 3),  (1, 4),  (1, 5),  (1, 6),
(1, 7),  (1, 8),  (1, 9),  (1, 10),
(1, 11), (1, 12),
(1, 13), (1, 14),
(1, 15), (1, 16), (1, 17);

-- COMPANY_ADMIN（角色ID=2）：仪表盘 + 系统管理(用户/角色/公司) + 内容管理(全部) + 媒体管理(全部) + 文件管理
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2, 1),
(2, 2), (2, 7), (2, 8), (2, 9),
(2, 3), (2, 11), (2, 12),
(2, 4), (2, 13), (2, 14),
(2, 6);

-- COMPANY_VIP（角色ID=3）：仪表盘 + 内容管理(全部) + 媒体管理(全部) + 文件管理
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3, 1),
(3, 3), (3, 11), (3, 12),
(3, 4), (3, 13), (3, 14),
(3, 6);

-- USER（角色ID=4）：仪表盘 + 文件管理
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(4, 1),
(4, 6);

-- =====================================================
-- 10. 处理管理员用户
-- 如果 user1 已存在（来自旧数据），则更新为管理员
-- 如果不存在，则插入新的管理员用户
-- 密码加密方式：MD5(密码 + 盐值)，与 UserServiceImpl.createUser 一致
-- 盐值：a1b2c3d4e5f6g7h8，密码：admin
-- 加密后密码 = MD5('admin' + 'a1b2c3d4e5f6g7h8') = MD5('admina1b2c3d4e5f6g7h8')
-- =====================================================

-- 先尝试更新已存在的 user1 为管理员
UPDATE `users` SET 
  `username` = 'admin',
  `password` = MD5(CONCAT('admin', 'a1b2c3d4e5f6g7h8')),
  `salt` = 'a1b2c3d4e5f6g7h8',
  `nickname` = '超级管理员',
  `email` = 'admin@example.com',
  `phone` = '13800000001',
  `gender` = 1,
  `status` = 1,
  `user_type` = 9,
  `company_id` = NULL
WHERE `id` = 1;

-- 如果 user1 不存在，则插入管理员用户
INSERT IGNORE INTO `users` (`id`, `username`, `password`, `salt`, `nickname`, `email`, `phone`, `gender`, `status`, `user_type`, `company_id`) 
VALUES (1, 'admin', MD5(CONCAT('admin', 'a1b2c3d4e5f6g7h8')), 'a1b2c3d4e5f6g7h8', '超级管理员', 'admin@example.com', '13800000001', 1, 1, 9, NULL);

-- =====================================================
-- 11. 插入用户角色关联数据
-- admin（用户ID=1）关联 超级管理员（角色ID=1）
-- =====================================================
INSERT INTO `user_role_relation` (`user_id`, `role_id`) VALUES
(1, 1);

-- =====================================================
-- 初始化完成
-- 默认管理员账号：admin / admin
-- 默认公司：默认公司（ID=1）
-- =====================================================
