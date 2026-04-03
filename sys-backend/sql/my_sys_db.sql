-- =====================================================
-- 系统数据库表结构
-- 包含：用户、部门、角色、文件等核心模块
-- =====================================================

-- =====================================================
-- 1. 部门表（departments）
-- 支持树形结构的部门管理
-- =====================================================
CREATE TABLE `departments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门ID（主键）',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父部门ID（0表示顶级部门）',
  `dept_code` varchar(50) NOT NULL COMMENT '部门编码（唯一，如：TECH、HR、FINANCE）',
  `dept_name` varchar(100) NOT NULL COMMENT '部门名称（显示用）',
  `dept_desc` varchar(255) DEFAULT NULL COMMENT '部门描述（说明部门职责）',
  `leader_id` bigint DEFAULT NULL COMMENT '部门负责人ID（关联users表）',
  `sort` int NOT NULL DEFAULT 100 COMMENT '部门排序（数字越小，显示越靠前）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '部门状态 1=正常 0=禁用（禁用后该部门下用户不受影响，仅部门不可用）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '部门创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '部门更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除，NULL表示未删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `dept_code_unique` (`dept_code`) COMMENT '部门编码唯一，避免重复创建',
  KEY `parent_id_index` (`parent_id`) COMMENT '父部门ID索引，提升树形查询效率',
  KEY `leader_id_index` (`leader_id`) COMMENT '部门负责人索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表（支持树形结构，用于组织架构管理）';

-- =====================================================
-- 2. 用户部门关联表（user_department_relation）
-- 用户与部门多对多关系，一个用户可属于多个部门
-- =====================================================
CREATE TABLE `user_department_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID（主键）',
  `user_id` bigint NOT NULL COMMENT '用户ID（关联users表的id）',
  `dept_id` bigint NOT NULL COMMENT '部门ID（关联departments表的id）',
  `is_primary` tinyint NOT NULL DEFAULT 0 COMMENT '是否主部门 1=是 0=否（一个用户只能有一个主部门）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关联创建时间（用户加入部门的时间）',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '关联更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_dept_unique` (`user_id`,`dept_id`) COMMENT '一个用户不能重复加入同一个部门',
  KEY `dept_id_index` (`dept_id`) COMMENT '部门ID索引，提升查询效率',
  -- 外键约束，确保关联的用户和部门存在
  CONSTRAINT `fk_user_dept_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_user_dept_dept_id` FOREIGN KEY (`dept_id`) REFERENCES `departments` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户部门关联表（实现用户与部门的多对多关联）';

-- =====================================================
-- 3. 文件表（files）
-- 存储文件元数据信息
-- =====================================================
CREATE TABLE `files` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID（主键）',
  `file_name` varchar(255) NOT NULL COMMENT '原始文件名（用户上传时的文件名）',
  `file_path` varchar(500) NOT NULL COMMENT '文件存储路径（相对路径或完整URL）',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（单位：字节）',
  `file_type` varchar(100) DEFAULT NULL COMMENT '文件MIME类型（如：image/jpeg、application/pdf）',
  `file_ext` varchar(20) DEFAULT NULL COMMENT '文件扩展名（如：jpg、pdf、docx）',
  `md5` varchar(32) DEFAULT NULL COMMENT '文件MD5值（用于文件去重、完整性校验）',
  `storage_type` tinyint NOT NULL DEFAULT 1 COMMENT '存储类型 1=本地存储 2=阿里云OSS 3=MinIO 4=其他',
  `upload_user_id` bigint DEFAULT NULL COMMENT '上传用户ID（关联users表）',
  `business_type` varchar(50) DEFAULT NULL COMMENT '业务类型（如：avatar头像、document文档、image图片）',
  `business_id` bigint DEFAULT NULL COMMENT '业务ID（关联具体业务表的ID）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '文件状态 1=正常 0=已删除',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '文件上传时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '文件更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除，NULL表示未删除）',
  PRIMARY KEY (`id`),
  KEY `md5_index` (`md5`) COMMENT 'MD5索引，用于文件去重',
  KEY `upload_user_id_index` (`upload_user_id`) COMMENT '上传用户索引',
  KEY `business_index` (`business_type`,`business_id`) COMMENT '业务索引，提升业务查询效率',
  KEY `storage_type_index` (`storage_type`) COMMENT '存储类型索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表（存储文件元数据信息）';

-- =====================================================
-- 测试数据
-- =====================================================

-- 插入部门测试数据（树形结构）
INSERT INTO `departments` (`parent_id`, `dept_code`, `dept_name`, `dept_desc`, `leader_id`, `sort`, `status`) VALUES
(0, 'HEADQUARTERS', '总部', '公司总部', 1, 1, 1),
(1, 'TECH', '技术部', '负责技术研发工作', 2, 1, 1),
(1, 'HR', '人力资源部', '负责人力资源管理', 3, 2, 1),
(1, 'FINANCE', '财务部', '负责财务管理', 4, 3, 1),
(2, 'FRONTEND', '前端组', '负责前端开发', 5, 1, 1),
(2, 'BACKEND', '后端组', '负责后端开发', 6, 2, 1);

-- 插入用户部门关联测试数据
INSERT INTO `user_department_relation` (`user_id`, `dept_id`, `is_primary`) VALUES
(1, 1, 1),  -- user1（超级管理员）属于总部，主部门
(2, 2, 1),  -- user2（管理员）属于技术部，主部门
(3, 3, 1),  -- user3 属于人力资源部，主部门
(4, 4, 1),  -- user4 属于财务部，主部门
(5, 5, 1),  -- user5 属于前端组，主部门
(6, 6, 1),  -- user6 属于后端组，主部门
(2, 6, 0);  -- user2 同时属于后端组，非主部门

-- 批量关联 user7~user50 到技术部（后端组）
INSERT INTO `user_department_relation` (`user_id`, `dept_id`, `is_primary`)
SELECT id, 6, 1 FROM users WHERE id BETWEEN 7 AND 50;

-- 插入文件测试数据
INSERT INTO `files` (`file_name`, `file_path`, `file_size`, `file_type`, `file_ext`, `md5`, `storage_type`, `upload_user_id`, `business_type`, `business_id`, `status`) VALUES
('avatar1.png', '/uploads/avatar/avatar1.png', 102400, 'image/png', 'png', 'd41d8cd98f00b204e9800998ecf8427e', 1, 1, 'avatar', 1, 1),
('avatar2.png', '/uploads/avatar/avatar2.png', 153600, 'image/png', 'png', 'd41d8cd98f00b204e9800998ecf8427f', 1, 2, 'avatar', 2, 1),
('document1.pdf', '/uploads/document/doc1.pdf', 2097152, 'application/pdf', 'pdf', 'd41d8cd98f00b204e9800998ecf84270', 1, 3, 'document', NULL, 1),
('image1.jpg', '/uploads/image/img1.jpg', 524288, 'image/jpeg', 'jpg', 'd41d8cd98f00b204e9800998ecf84271', 1, 4, 'image', NULL, 1);
