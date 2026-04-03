-- 用户表（users）与角色表（roles）是多对多关系，需创建关联表（user_role_relation）实现关联，避免直接在用户表或角色表中添加冗余字段。
CREATE TABLE `user_role_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID（主键）',
  `user_id` bigint NOT NULL COMMENT '用户ID（关联users表的id）',
  `role_id` bigint NOT NULL COMMENT '角色ID（关联roles表的id）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '关联创建时间（用户分配角色的时间）',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '关联更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_role_unique` (`user_id`,`role_id`) COMMENT '一个用户不能重复分配同一个角色',
  KEY `role_id_index` (`role_id`) COMMENT '索引，提升查询效率',
  -- 外键约束，确保关联的用户和角色存在，避免无效数据
  CONSTRAINT `fk_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_user_role_role_id` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表（实现用户与角色的多对多关联）';

-- 示例数据（直接插入，快速测试）
-- 对应你用户表中的超级管理员、管理员、普通用户，插入3个常用角色，以及关联数据：
-- 1. 插入角色数据
INSERT INTO `roles` (`role_code`, `role_name`, `role_desc`, `status`, `sort`) VALUES
('SUPER_ADMIN', '超级管理员', '拥有系统所有操作权限，可管理所有用户、角色、权限', 1, 1),
('ADMIN', '管理员', '拥有用户管理、角色分配权限，无系统配置权限', 1, 2),
('USER', '普通用户', '仅拥有个人中心操作、基础功能使用权限', 1, 3);

-- 2. 插入用户角色关联数据（对应你之前的3个用户）
-- user1（user1）= 超级管理员，user2（user2）= 管理员，user3~user50（普通用户）= 普通用户
INSERT INTO `user_role_relation` (`user_id`, `role_id`) VALUES
(1, 1),  -- user1 关联 超级管理员（role_id=1）
(2, 2),  -- user2 关联 管理员（role_id=2）
(3, 3);  -- user3 关联 普通用户（role_id=3）

-- 若需批量关联user4~user50为普通用户，可执行以下SQL（无需手动一条一条插）
INSERT INTO `user_role_relation` (`user_id`, `role_id`)
SELECT id, 3 FROM users WHERE id BETWEEN 4 AND 50;