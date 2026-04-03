CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID（主键）',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码（唯一，如：SUPER_ADMIN/ADMIN/USER）',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称（显示用，如：超级管理员/管理员/普通用户）',
  `role_desc` varchar(255) DEFAULT NULL COMMENT '角色描述（说明该角色的权限范围、适用人群）',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '角色状态 1=正常 0=禁用（禁用后该角色下所有用户无法使用该角色权限）',
  `sort` int DEFAULT 100 COMMENT '角色排序（数字越小，显示越靠前）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '角色创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '角色更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除，NULL表示未删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_code_unique` (`role_code`) COMMENT '角色编码唯一，避免重复创建相同角色'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表（用于权限管理，关联用户表）';