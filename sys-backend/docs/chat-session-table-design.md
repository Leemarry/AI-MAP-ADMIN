# 聊天会话记录表设计文档

## 1. 表结构设计

### 表名
`chat_session`

### 建表SQL
```sql
CREATE TABLE IF NOT EXISTS `chat_session` (
    `id` BIGINT NOT NULL COMMENT '会话ID（雪花ID）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `session_name` VARCHAR(200) NOT NULL DEFAULT '新对话' COMMENT '会话名称',
    `is_pinned` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否顶置：0-否，1-是',
    `report_count` INT NOT NULL DEFAULT 0 COMMENT '举报次数',
    `session_type` VARCHAR(50) NOT NULL DEFAULT 'DAILY_CHAT' COMMENT '会话类型：DAILY_CHAT-日常聊天，PROFESSIONAL_CHAT-专业咨询，CREATIVE_WRITING-创意写作，CODE_ASSISTANT-代码助手',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删除，NULL表示未删除）',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_pinned` (`is_pinned`),
    KEY `idx_session_type` (`session_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话记录表';
```

## 2. 会话类型枚举说明
- `DAILY_CHAT` - 日常聊天
- `PROFESSIONAL_CHAT` - 专业咨询
- `CREATIVE_WRITING` - 创意写作
- `CODE_ASSISTANT` - 代码助手

## 3. 模拟数据（用户ID = 12，共50条）

```sql
-- 插入50条模拟数据
INSERT INTO `chat_session` (`user_id`, `session_name`, `is_pinned`, `report_count`, `session_type`, `created_at`, `updated_at`) VALUES
(12, '用户表SQL修改', 1, 0, 'CODE_ASSISTANT', '2025-01-15 10:30:00', '2025-01-15 10:30:00'),
(12, '阿里云百炼接入', 1, 0, 'PROFESSIONAL_CHAT', '2025-01-14 14:20:00', '2025-01-14 14:20:00'),
(12, 'Spring AI短期规划', 1, 0, 'DAILY_CHAT', '2025-01-13 09:15:00', '2025-01-13 09:15:00'),
(12, '文件上传失败排查', 0, 0, 'PROFESSIONAL_CHAT', '2025-01-12 16:45:00', '2025-01-12 16:45:00'),
(12, '前端笔试题解答', 0, 0, 'DAILY_CHAT', '2025-01-11 11:30:00', '2025-01-11 11:30:00'),
(12, '图片风格及提示词', 0, 0, 'CREATIVE_WRITING', '2025-01-10 08:20:00', '2025-01-10 08:20:00'),
(12, 'Vue3+Vite项目搭建', 0, 0, 'CODE_ASSISTANT', '2025-01-09 13:40:00', '2025-01-09 13:40:00'),
(12, 'GeoJSON结构化输出', 0, 0, 'CODE_ASSISTANT', '2025-01-08 15:10:00', '2025-01-08 15:10:00'),
(12, '网站H5页面设计', 0, 0, 'CREATIVE_WRITING', '2025-01-07 17:50:00', '2025-01-07 17:50:00'),
(12, 'Spring AI Bean不匹配', 0, 0, 'CODE_ASSISTANT', '2025-01-06 10:00:00', '2025-01-06 10:00:00'),
(12, '校园AI短剧制作', 0, 0, 'CREATIVE_WRITING', '2025-01-05 12:30:00', '2025-01-05 12:30:00'),
(12, '表创建SQL生成', 0, 0, 'CODE_ASSISTANT', '2025-01-04 14:15:00', '2025-01-04 14:15:00'),
(12, 'Spring Cloud配置', 0, 0, 'PROFESSIONAL_CHAT', '2025-01-03 16:40:00', '2025-01-03 16:40:00'),
(12, '韩式爱情电影剧本', 0, 0, 'CREATIVE_WRITING', '2025-01-02 09:20:00', '2025-01-02 09:20:00'),
(12, 'Spring AI双模型流式输出', 0, 0, 'CODE_ASSISTANT', '2025-01-01 11:50:00', '2025-01-01 11:50:00'),
(12, 'AI生成漫画思路', 0, 0, 'CREATIVE_WRITING', '2024-12-31 13:30:00', '2024-12-31 13:30:00'),
(12, 'Spring AI Alibaba框架', 0, 0, 'CODE_ASSISTANT', '2024-12-30 15:15:00', '2024-12-30 15:15:00'),
(12, 'Git文件夹操作推送', 0, 0, 'CODE_ASSISTANT', '2024-12-29 17:40:00', '2024-12-29 17:40:00'),
(12, '解释语句含义', 0, 0, 'DAILY_CHAT', '2024-12-28 10:25:00', '2024-12-28 10:25:00'),
(12, 'ChatModel接口解析', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-27 12:50:00', '2024-12-27 12:50:00'),
(12, 'Redis数据持久化', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-26 14:30:00', '2024-12-26 14:30:00'),
(12, 'Nacos配置管理', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-25 16:10:00', '2024-12-25 16:10:00'),
(12, 'Nginx反向代理设置', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-24 08:45:00', '2024-12-24 08:45:00'),
(12, 'Docker容器部署', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-23 11:20:00', '2024-12-23 11:20:00'),
(12, 'MySQL索引优化', 0, 0, 'CODE_ASSISTANT', '2024-12-22 13:55:00', '2024-12-22 13:55:00'),
(12, 'JVM调优策略', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-21 15:30:00', '2024-12-21 15:30:00'),
(12, 'Kubernetes入门指南', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-20 09:10:00', '2024-12-20 09:10:00'),
(12, 'Elasticsearch搜索优化', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-19 11:45:00', '2024-12-19 11:45:00'),
(12, 'RabbitMQ消息队列', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-18 14:20:00', '2024-12-18 14:20:00'),
(12, 'MongoDB文档数据库', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-17 16:55:00', '2024-12-17 16:55:00'),
(12, 'Redis缓存穿透', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-16 08:30:00', '2024-12-16 08:30:00'),
(12, 'Vue3响应式原理', 0, 0, 'CODE_ASSISTANT', '2024-12-15 11:05:00', '2024-12-15 11:05:00'),
(12, 'React Hooks深度解析', 0, 0, 'CODE_ASSISTANT', '2024-12-14 13:40:00', '2024-12-14 13:40:00'),
(12, 'TypeScript高级特性', 0, 0, 'CODE_ASSISTANT', '2024-12-13 15:15:00', '2024-12-13 15:15:00'),
(12, 'Webpack优化配置', 0, 0, 'CODE_ASSISTANT', '2024-12-12 17:50:00', '2024-12-12 17:50:00'),
(12, 'Vite项目性能优化', 0, 0, 'CODE_ASSISTANT', '2024-12-11 09:25:00', '2024-12-11 09:25:00'),
(12, 'Node.js Express框架', 0, 0, 'CODE_ASSISTANT', '2024-12-10 12:00:00', '2024-12-10 12:00:00'),
(12, 'Python机器学习入门', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-09 14:35:00', '2024-12-09 14:35:00'),
(12, 'Go语言并发编程', 0, 0, 'CODE_ASSISTANT', '2024-12-08 16:10:00', '2024-12-08 16:10:00'),
(12, 'C++ STL容器详解', 0, 0, 'CODE_ASSISTANT', '2024-12-07 08:45:00', '2024-12-07 08:45:00'),
(12, '算法面试题集', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-06 11:20:00', '2024-12-06 11:20:00'),
(12, '数据结构与算法', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-05 13:55:00', '2024-12-05 13:55:00'),
(12, 'Spring Boot2升级3', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-04 15:30:00', '2024-12-04 15:30:00'),
(12, 'MyBatis-Plus高级查询', 0, 0, 'CODE_ASSISTANT', '2024-12-03 09:05:00', '2024-12-03 09:05:00'),
(12, 'Spring Security认证', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-02 11:40:00', '2024-12-02 11:40:00'),
(12, 'JWT token原理', 0, 0, 'PROFESSIONAL_CHAT', '2024-12-01 14:15:00', '2024-12-01 14:15:00'),
(12, 'OAuth2.0授权流程', 0, 0, 'PROFESSIONAL_CHAT', '2024-11-30 16:50:00', '2024-11-30 16:50:00'),
(12, '设计模式23种', 0, 0, 'PROFESSIONAL_CHAT', '2024-11-29 08:25:00', '2024-11-29 08:25:00'),
(12, '微服务架构设计', 0, 0, 'PROFESSIONAL_CHAT', '2024-11-28 11:00:00', '2024-11-28 11:00:00'),
(12, '分布式事务处理', 0, 0, 'PROFESSIONAL_CHAT', '2024-11-27 13:35:00', '2024-11-27 13:35:00');
```
