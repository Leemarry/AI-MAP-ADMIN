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