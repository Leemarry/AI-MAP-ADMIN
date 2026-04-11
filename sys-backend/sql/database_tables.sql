-- 数据库表管理表
CREATE TABLE `database_tables` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `ip_port` varchar(255) DEFAULT NULL COMMENT '数据库IP端口',
  `operator` varchar(255) DEFAULT NULL COMMENT '操作人',
  `database` varchar(255) DEFAULT NULL COMMENT '数据库名',
  `table_name` varchar(255) DEFAULT NULL COMMENT '表名',
  `related_tables` text DEFAULT NULL COMMENT '关联表（JSON格式）',
  `description` varchar(255) DEFAULT NULL COMMENT '系统描述',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `user_description` varchar(255) DEFAULT NULL COMMENT '用户描述',
  `table_structure` text DEFAULT NULL COMMENT '表结构（JSON格式）',
  `create_sql` text DEFAULT NULL COMMENT '建表SQL',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted_at` datetime DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据库表配置管理表';
