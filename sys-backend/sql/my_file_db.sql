-- =====================================================
-- 文件管理模块数据库表结构
-- =====================================================

-- =====================================================
-- 文件表（files）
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

-- 插入文件测试数据
INSERT INTO `files` (`file_name`, `file_path`, `file_size`, `file_type`, `file_ext`, `md5`, `storage_type`, `upload_user_id`, `business_type`, `business_id`, `status`) VALUES
('avatar1.png', '/uploads/avatar/avatar1.png', 102400, 'image/png', 'png', 'd41d8cd98f00b204e9800998ecf8427e', 1, 1, 'avatar', 1, 1),
('avatar2.png', '/uploads/avatar/avatar2.png', 153600, 'image/png', 'png', 'd41d8cd98f00b204e9800998ecf8427f', 1, 2, 'avatar', 2, 1),
('document1.pdf', '/uploads/document/doc1.pdf', 2097152, 'application/pdf', 'pdf', 'd41d8cd98f00b204e9800998ecf84270', 1, 3, 'document', NULL, 1),
('image1.jpg', '/uploads/image/img1.jpg', 524288, 'image/jpeg', 'jpg', 'd41d8cd98f00b204e9800998ecf84271', 1, 4, 'image', NULL, 1);
