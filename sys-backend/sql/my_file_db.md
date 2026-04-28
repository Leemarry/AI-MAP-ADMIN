# 文件管理模块数据库设计文档

## 1. 数据库基本信息

| 项目 | 说明 |
|------|------|
| **数据库名** | `my_file_db` |
| **用途** | 文件管理模块，存储文件元数据信息 |
| **字符集** | `utf8mb4` |
| **存储引擎** | `InnoDB` |

---

## 2. 表清单概览

| 序号 | 表名 | 说明 | 字段数 |
|------|------|------|--------|
| 1 | `files` | 文件表（存储文件元数据信息） | 15 |

---

## 3. files 表详细说明

### 3.1 表基本信息

| 项目 | 说明 |
|------|------|
| **表名** | `files` |
| **注释** | 文件表（存储文件元数据信息） |
| **存储引擎** | InnoDB |
| **字符集** | utf8mb4 |

### 3.2 字段详细列表

| 字段名 | 类型 | 允许空 | 默认值 | 注释 | 约束 |
|--------|------|--------|--------|------|------|
| `id` | `bigint` | 否 | AUTO_INCREMENT | 文件ID（主键） | **主键** |
| `file_name` | `varchar(255)` | 否 | 无 | 原始文件名（用户上传时的文件名） | - |
| `file_path` | `varchar(500)` | 否 | 无 | 文件存储路径（相对路径或完整URL） | - |
| `file_size` | `bigint` | 是 | NULL | 文件大小（单位：字节） | - |
| `file_type` | `varchar(100)` | 是 | NULL | 文件MIME类型（如：image/jpeg、application/pdf） | - |
| `file_ext` | `varchar(20)` | 是 | NULL | 文件扩展名（如：jpg、pdf、docx） | - |
| `md5` | `varchar(32)` | 是 | NULL | 文件MD5值（用于文件去重、完整性校验） | **唯一索引** |
| `storage_type` | `tinyint` | 否 | `1` | 存储类型（1=本地存储 2=阿里云OSS 3=MinIO 4=其他） | - |
| `upload_user_id` | `bigint` | 是 | NULL | 上传用户ID（关联users表） | **外键关联** |
| `business_type` | `varchar(50)` | 是 | NULL | 业务类型（如：avatar头像、document文档、image图片） | - |
| `business_id` | `bigint` | 是 | NULL | 业务ID（关联具体业务表的ID） | - |
| `status` | `tinyint` | 否 | `1` | 文件状态（1=正常 0=已删除） | - |
| `created_at` | `datetime` | 是 | `CURRENT_TIMESTAMP` | 文件上传时间 | - |
| `updated_at` | `datetime` | 是 | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 文件更新时间 | - |
| `deleted_at` | `datetime` | 是 | NULL | 删除时间（软删除，NULL表示未删除） | - |

### 3.3 索引信息

| 索引名 | 索引字段 | 索引类型 | 说明 |
|--------|----------|----------|------|
| `PRIMARY` | `id` | 主键索引 | 文件唯一标识 |
| `md5_index` | `md5` | 普通索引 | MD5索引，用于文件去重和完整性校验 |
| `upload_user_id_index` | `upload_user_id` | 普通索引 | 上传用户索引，用于查询用户上传的文件列表 |
| `business_index` | `business_type`, `business_id` | 联合索引 | 业务索引，提升业务查询效率 |
| `storage_type_index` | `storage_type` | 普通索引 | 存储类型索引，用于按存储方式筛选文件 |

### 3.4 表关联关系

| 关联字段 | 关联表 | 关联字段 | 关联说明 |
|----------|--------|----------|----------|
| `upload_user_id` | `users` | `id` | 关联上传用户，标识哪个用户上传了该文件 |

```
files.upload_user_id ---> users.id
```

### 3.5 存储类型枚举说明

`storage_type` 字段枚举值：

| 值 | 说明 | 使用场景 |
|----|------|----------|
| `1` | 本地存储 | 文件存储在当前服务器本地磁盘 |
| `2` | 阿里云OSS | 文件存储在阿里云对象存储服务 |
| `3` | MinIO | 文件存储在自建MinIO对象存储服务 |
| `4` | 其他 | 其他第三方存储服务 |

### 3.6 业务类型说明

`business_type` 字段用于标识文件所属的业务场景：

| 业务类型 | 说明 | 示例 |
|----------|------|------|
| `avatar` | 头像 | 用户头像、商品头像等 |
| `document` | 文档 | PDF、Word、Excel等文档文件 |
| `image` | 图片 | 普通图片、Banner图等 |
| `video` | 视频 | 视频文件 |
| `audio` | 音频 | 音频文件 |
| `attachment` | 附件 | 通用附件 |

> **注意**：`business_type` 为可扩展字段，可根据实际业务需求新增类型。

---

## 4. 索引使用指南

### 4.1 各索引适用场景

| 索引名 | 适用查询场景 | 示例SQL |
|--------|-------------|---------|
| `md5_index` | 文件去重、完整性校验 | `SELECT * FROM files WHERE md5 = 'xxx'` |
| `upload_user_id_index` | 查询用户上传的文件 | `SELECT * FROM files WHERE upload_user_id = 1` |
| `business_index` | 查询某业务下的文件 | `SELECT * FROM files WHERE business_type = 'avatar' AND business_id = 1` |
| `storage_type_index` | 按存储类型筛选 | `SELECT * FROM files WHERE storage_type = 2` |

### 4.2 联合索引使用说明

`business_index` 是 (`business_type`, `business_id`) 联合索引，遵循**最左前缀原则**：

- **生效**：`WHERE business_type = 'avatar'`
- **生效**：`WHERE business_type = 'avatar' AND business_id = 1`
- **不生效**：`WHERE business_id = 1`（缺少左侧字段）

---

## 5. AI 开发引导提示

### 5.1 使用此文档生成代码

基于此文档，你可以让AI生成以下代码：

#### 文件上传相关
- 文件上传接口（支持本地/阿里云OSS/MinIO）
- 文件MD5校验与去重逻辑
- 分片上传、断点续传

#### 文件查询相关
- 根据用户ID查询文件列表
- 根据业务类型+业务ID查询关联文件
- 根据MD5校验文件是否存在
- 分页查询文件列表

#### 文件管理相关
- 软删除文件（更新 `deleted_at` 和 `status`）
- 批量删除文件
- 更新文件关联业务

### 5.2 代码生成提示词示例

```
基于 files 表结构，请生成：
1. GORM/MyBatis 模型定义
2. 文件上传 Service 层代码
3. 文件查询 Repository/DAO 层代码
4. 文件上传/查询 Controller 层代码
5. 软删除实现逻辑
```

### 5.3 建表SQL快速参考

```sql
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
```

---

*文档生成时间：2026-04-27*
