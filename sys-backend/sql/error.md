用户表：username /phone/email 设了唯一索引 → 多租户下会报错
你写了：
UNIQUE KEY `username_unique` (`username`),
UNIQUE KEY `phone_unique` (`phone`),
UNIQUE KEY `email_unique` (`email`)

问题：不同公司的用户完全可能重名、同手机号、同邮箱，全局唯一会导致无法创建。
正确做法：去掉全局唯一，改为业务逻辑校验，或联合唯一 (username, company_id)
推荐修改：
sql
-- 去掉这三个全局唯一索引
-- UNIQUE KEY `username_unique` (`username`),
-- UNIQUE KEY `phone_unique` (`phone`),
-- UNIQUE KEY `email_unique` (`email`)


外键约束在生产环境 不推荐、容易锁表、删改数据异常
你大量使用：
sql
CONSTRAINT `fk_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
生产 SaaS 系统几乎都不用外键原因：
软删除（deleted_at）与外键冲突
数据批量操作会锁表
分布式环境不支持
运维成本极高
建议：全部删掉外键，代码层做逻辑校验
3. roles 表：(role_code, company_id) 唯一索引 ✅ 设计正确，但要注意
sql
UNIQUE KEY `role_code_company_unique` (`role_code`, `company_id`)
这个设计 非常棒，保证：
每个公司下角色编码不重复
全局 SUPER_ADMIN 只有一个
这是多租户角色系统的标准设计。
4. 公司菜单授权 + 角色菜单 双层校验设计非常好
你设计了：
公司能看到哪些菜单（sys_company_menu）
角色能使用哪些菜单（sys_role_menu）
最终用户可见菜单 = 公司授权 ∩ 角色权限这是 最安全、最标准、最灵活 的 SaaS 权限模型。
二、我推荐你 优化后的最终表结构（直接替换）
我只改问题点，不改动你的业务逻辑，保持你原来所有的插入语句都能正常运行。
优化后的 users 表
sql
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
  KEY `idx_username` (`username`),
  KEY `idx_company_id` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
去掉所有外键的关联表（示例）
sql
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
其他表都只需要删掉外键约束即可，字段完全不用动。

警告
App.vue:27 [Vue warn]: Failed to resolve component: TabBar
If this is a native custom element, make sure to exclude it from component resolution via compilerOptions.isCustomElement. 
  at <App>