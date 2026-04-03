-- 数据库 my_user_db.sql

-- 创建用户表
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(100) NOT NULL COMMENT '密码（加密存储）',
  `salt` varchar(32) DEFAULT NULL COMMENT '密码加密盐值',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称/显示名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0=未知 1=男 2=女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态 1=正常 0=禁用 2=未激活',
  `user_type` tinyint DEFAULT 1 COMMENT '用户类型 1=普通用户 2=管理员 9=超级管理员',
  `last_login_ip` varchar(50) DEFAULT NULL COMMENT '最后登录IP',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username_unique` (`username`),
  UNIQUE KEY `phone_unique` (`phone`),
  UNIQUE KEY `email_unique` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 先删除存储过程（避免重复创建报错）
DROP PROCEDURE IF EXISTS insert_50_users;

-- 创建存储过程：循环插入50条用户数据
DELIMITER //
CREATE PROCEDURE insert_50_users()
BEGIN
    DECLARE i INT DEFAULT 1;
    -- 循环 1~50
    WHILE i <= 50 DO
        INSERT INTO `users` (
            `username`, `password`, `salt`, `nickname`,
            `email`, `phone`, `avatar`, `gender`, `user_type`
        ) VALUES (
            CONCAT('user', i),                                  -- 用户名 user1 ~ user50
            'e10adc3949ba59abbe56e057f20f883e',                 -- 密码固定 123456 MD5
            SUBSTRING(MD5(RAND()), 1, 32),                      -- 随机盐值
            CONCAT('用户', i),                                  -- 昵称
            CONCAT('user', i, '@example.com'),                  -- 邮箱
            CONCAT('13800', LPAD(i, 6, '0')),                   -- 手机号不重复
            CONCAT('https://avatar.com/user', i, '.png'),       -- 头像
            FLOOR(1 + (RAND() * 2)),                            -- 性别随机 1/2
            IF(i = 1, 9, IF(i = 2, 2, 1))                       -- 第1个超管，第2个管理员，其余普通用户
        );
        SET i = i + 1;
    END WHILE;
END //
DELIMITER ;

-- 执行插入
CALL insert_50_users();

-- 执行完可删除存储过程（可选）
DROP PROCEDURE IF EXISTS insert_50_users;

-- 创建角色表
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