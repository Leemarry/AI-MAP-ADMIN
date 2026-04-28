# 系统数据库设计文档

> 最后更新时间：2026-04-27

## 一、数据库基本信息

| 项目 | 说明 |
|------|------|
| 数据库名 | `my_sys_db` |
| 数据库用途 | 系统核心模块，包含部门管理、用户部门关联、文件管理等基础功能 |
| 默认字符集 | `utf8mb4` |
| 默认引擎 | `InnoDB` |
| SQL文件路径 | `sql/my_sys_db.sql` |

---

## 二、表清单概览

本数据库共包含 **3 张核心表**：

| 序号 | 表名 | 中文名称 | 表注释 |
|------|------|----------|--------|
| 1 | `departments` | 部门表 | 支持树形结构的部门管理 |
| 2 | `user_department_relation` | 用户部门关联表 | 实现用户与部门的多对多关联 |
| 3 | `files` | 文件表 | 存储文件元数据信息 |

---

## 三、表详细说明

### 3.1 部门表（departments）

#### 3.1.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `departments` |
| 表注释 | 部门表（支持树形结构，用于组织架构管理） |
| 存储引擎 | `InnoDB` |
| 字符集 | `utf8mb4` |

#### 3.1.2 字段详细列表

| 字段名 | 数据类型 | 允许空 | 默认值 | 注释 | 键约束 |
|--------|----------|--------|--------|------|--------|
| `id` | `bigint` | 否 | AUTO_INCREMENT | 部门ID（主键） | 主键 |
| `parent_id` | `bigint` | 否 | `0` | 父部门ID（0表示顶级部门） | - |
| `dept_code` | `varchar(50)` | 否 | 无 | 部门编码（唯一，如：TECH、HR、FINANCE） | 唯一键 |
| `dept_name` | `varchar(100)` | 否 | 无 | 部门名称（显示用） | - |
| `dept_desc` | `varchar(255)` | 是 | `NULL` | 部门描述（说明部门职责） | - |
| `leader_id` | `bigint` | 是 | `NULL` | 部门负责人ID（关联users表） | - |
| `sort` | `int` | 否 | `100` | 部门排序（数字越小，显示越靠前） | - |
| `status` | `tinyint` | 否 | `1` | 部门状态（1=正常，0=禁用） | - |
| `created_at` | `datetime` | 是 | `CURRENT_TIMESTAMP` | 部门创建时间 | - |
| `updated_at` | `datetime` | 是 | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 部门更新时间 | - |
| `deleted_at` | `datetime` | 是 | `NULL` | 删除时间（软删除，NULL表示未删除） | - |

#### 3.1.3 索引信息

| 索引名 | 索引类型 | 索引字段 | 是否唯一 | 注释 |
|--------|----------|----------|----------|------|
| `PRIMARY` | 主键索引 | `id` | 是 | 主键，唯一标识部门 |
| `dept_code_unique` | 唯一索引 | `dept_code` | 是 | 部门编码唯一，避免重复创建 |
| `parent_id_index` | 普通索引 | `parent_id` | 否 | 父部门ID索引，提升树形查询效率 |
| `leader_id_index` | 普通索引 | `leader_id` | 否 | 部门负责人索引，方便按负责人查询 |

#### 3.1.4 树形结构设计

`departments` 表采用 **邻接表模式（Adjacency List）** 实现树形结构：

- `parent_id` 字段指向父部门的 `id`
- `parent_id = 0` 表示该部门为顶级部门（根节点）
- 支持无限层级嵌套

**示例树形结构：**
```
总部 (id=1, parent_id=0)
├── 技术部 (id=2, parent_id=1)
│   ├── 前端组 (id=5, parent_id=2)
│   └── 后端组 (id=6, parent_id=2)
├── 人力资源部 (id=3, parent_id=1)
└── 财务部 (id=4, parent_id=1)
```

#### 3.1.5 关联关系

| 关联类型 | 关联表 | 关联字段 | 说明 |
|----------|--------|----------|------|
| 自关联（树形） | `departments` | `parent_id` → `id` | 父子部门层级关系 |
| 逻辑关联 | `users` | `leader_id` → `users.id` | 部门负责人关联（无外键约束） |
| 多对多关联 | `user_department_relation` | `id` ← `dept_id` | 通过关联表实现用户-部门多对多 |

---

### 3.2 用户部门关联表（user_department_relation）

#### 3.2.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `user_department_relation` |
| 表注释 | 用户部门关联表（实现用户与部门的多对多关联） |
| 存储引擎 | `InnoDB` |
| 字符集 | `utf8mb4` |

#### 3.2.2 字段详细列表

| 字段名 | 数据类型 | 允许空 | 默认值 | 注释 | 键约束 |
|--------|----------|--------|--------|------|--------|
| `id` | `bigint` | 否 | AUTO_INCREMENT | 关联ID（主键） | 主键 |
| `user_id` | `bigint` | 否 | 无 | 用户ID（关联users表的id） | 联合唯一键 |
| `dept_id` | `bigint` | 否 | 无 | 部门ID（关联departments表的id） | 联合唯一键 |
| `is_primary` | `tinyint` | 否 | `0` | 是否主部门（1=是，0=否） | - |
| `created_at` | `datetime` | 是 | `CURRENT_TIMESTAMP` | 关联创建时间（用户加入部门的时间） | - |
| `updated_at` | `datetime` | 是 | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 关联更新时间 | - |

#### 3.2.3 索引信息

| 索引名 | 索引类型 | 索引字段 | 是否唯一 | 注释 |
|--------|----------|----------|----------|------|
| `PRIMARY` | 主键索引 | `id` | 是 | 主键，唯一标识关联记录 |
| `user_dept_unique` | 联合唯一索引 | `user_id`, `dept_id` | 是 | 一个用户不能重复加入同一个部门 |
| `dept_id_index` | 普通索引 | `dept_id` | 否 | 部门ID索引，提升查询效率 |

#### 3.2.4 外键约束

| 外键名 | 字段 | 参照表 | 参照字段 | 删除策略 | 更新策略 |
|--------|------|--------|----------|----------|----------|
| `fk_user_dept_user_id` | `user_id` | `users` | `id` | `CASCADE`（级联删除） | `CASCADE`（级联更新） |
| `fk_user_dept_dept_id` | `dept_id` | `departments` | `id` | `CASCADE`（级联删除） | `CASCADE`（级联更新） |

#### 3.2.5 关联关系

| 关联类型 | 关联表 | 关联字段 | 说明 |
|----------|--------|----------|------|
| 外键关联 | `users` | `user_id` → `users.id` | 级联删除/更新 |
| 外键关联 | `departments` | `dept_id` → `departments.id` | 级联删除/更新 |
| 逻辑关联 | `user_department_relation` | `is_primary` | 标记用户的主部门 |

---

### 3.3 文件表（files）

#### 3.3.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `files` |
| 表注释 | 文件表（存储文件元数据信息） |
| 存储引擎 | `InnoDB` |
| 字符集 | `utf8mb4` |

#### 3.3.2 字段详细列表

| 字段名 | 数据类型 | 允许空 | 默认值 | 注释 | 键约束 |
|--------|----------|--------|--------|------|--------|
| `id` | `bigint` | 否 | AUTO_INCREMENT | 文件ID（主键） | 主键 |
| `file_name` | `varchar(255)` | 否 | 无 | 原始文件名（用户上传时的文件名） | - |
| `file_path` | `varchar(500)` | 否 | 无 | 文件存储路径（相对路径或完整URL） | - |
| `file_size` | `bigint` | 是 | `NULL` | 文件大小（单位：字节） | - |
| `file_type` | `varchar(100)` | 是 | `NULL` | 文件MIME类型（如：image/jpeg、application/pdf） | - |
| `file_ext` | `varchar(20)` | 是 | `NULL` | 文件扩展名（如：jpg、pdf、docx） | - |
| `md5` | `varchar(32)` | 是 | `NULL` | 文件MD5值（用于文件去重、完整性校验） | - |
| `storage_type` | `tinyint` | 否 | `1` | 存储类型（1=本地存储，2=阿里云OSS，3=MinIO，4=其他） | - |
| `upload_user_id` | `bigint` | 是 | `NULL` | 上传用户ID（关联users表） | - |
| `business_type` | `varchar(50)` | 是 | `NULL` | 业务类型（如：avatar头像、document文档、image图片） | - |
| `business_id` | `bigint` | 是 | `NULL` | 业务ID（关联具体业务表的ID） | - |
| `status` | `tinyint` | 否 | `1` | 文件状态（1=正常，0=已删除） | - |
| `created_at` | `datetime` | 是 | `CURRENT_TIMESTAMP` | 文件上传时间 | - |
| `updated_at` | `datetime` | 是 | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 文件更新时间 | - |
| `deleted_at` | `datetime` | 是 | `NULL` | 删除时间（软删除，NULL表示未删除） | - |

#### 3.3.3 索引信息

| 索引名 | 索引类型 | 索引字段 | 是否唯一 | 注释 |
|--------|----------|----------|----------|------|
| `PRIMARY` | 主键索引 | `id` | 是 | 主键，唯一标识文件 |
| `md5_index` | 普通索引 | `md5` | 否 | MD5索引，用于文件去重 |
| `upload_user_id_index` | 普通索引 | `upload_user_id` | 否 | 上传用户索引，方便按用户查询文件 |
| `business_index` | 联合索引 | `business_type`, `business_id` | 否 | 业务索引，提升业务查询效率 |
| `storage_type_index` | 普通索引 | `storage_type` | 否 | 存储类型索引，方便按存储类型查询 |

#### 3.3.4 关联关系

| 关联类型 | 关联表 | 关联字段 | 说明 |
|----------|--------|----------|------|
| 逻辑关联 | `users` | `upload_user_id` → `users.id` | 上传用户关联（无外键约束） |
| 逻辑关联 | 任意业务表 | `business_type` + `business_id` | 通用业务关联，通过业务类型+业务ID定位归属 |

**存储类型枚举值说明：**

| 值 | 含义 |
|----|------|
| 1 | 本地存储 |
| 2 | 阿里云OSS |
| 3 | MinIO |
| 4 | 其他 |

---

## 四、表关联关系说明

### 4.1 整体关系图

```
┌─────────────┐          ┌───────────────────────────────┐          ┌─────────────┐
│   users     │          │ user_department_relation      │          │departments  │
│             │ 1      N │                               │ N      1 │             │
│ id ◄────────┼──────────┤ user_id                       │          │ id ◄────────┤
│             │          │ dept_id                       ├──────────┤ parent_id   │
└─────────────┘          └───────────────────────────────┘          └─────────────┘
                                                                         │
                                                                （自关联：树形结构）
                                                                         │
                                                                         ▼
                                                                   departments
                                                                   (parent_id)

┌─────────────┐          ┌─────────────┐
│   users     │          │    files    │
│             │ 1      N │             │
│ id ◄────────┼──────────┤ upload_user_id
│             │          │             │
└─────────────┘          └─────────────┘
```

### 4.2 核心关联关系

| 关系类型 | 表A | 表B | 关联方式 | 说明 |
|----------|-----|-----|----------|------|
| 多对多 | `users` | `departments` | 通过 `user_department_relation` 中间表 | 一个用户可以属于多个部门，一个部门可以有多个用户 |
| 一对多 | `users` | `files` | `files.upload_user_id` → `users.id` | 一个用户可以上传多个文件 |
| 一对多（自关联） | `departments` | `departments` | `departments.parent_id` → `departments.id` | 一个父部门可以有多个子部门 |

### 4.3 `users` ↔ `departments` 多对多关系详解

用户与部门之间是 **多对多关系**，通过 `user_department_relation` 表实现：

- **一个用户可以属于多个部门**：例如某员工既属于技术部，又属于项目组
- **一个部门可以有多个用户**：部门下可以有多个员工
- **主部门标记**：通过 `is_primary` 字段标记用户的主部门（每个用户只能有一个主部门）
- **级联策略**：当用户或部门被删除时，关联记录会自动级联删除

**查询示例：**

```sql
-- 查询某用户所属的所有部门
SELECT d.*
FROM user_department_relation ur
JOIN departments d ON ur.dept_id = d.id
WHERE ur.user_id = 2;

-- 查询某部门下的所有用户（假设users表存在）
SELECT u.*
FROM user_department_relation ur
JOIN users u ON ur.user_id = u.id
WHERE ur.dept_id = 2;

-- 查询用户的主部门
SELECT d.*
FROM user_department_relation ur
JOIN departments d ON ur.dept_id = d.id
WHERE ur.user_id = 2 AND ur.is_primary = 1;
```

---

## 五、树形结构使用指南

### 5.1 部门树查询

#### 5.1.1 查询所有顶级部门（根节点）

```sql
SELECT * FROM departments
WHERE parent_id = 0 AND deleted_at IS NULL
ORDER BY sort ASC;
```

#### 5.1.2 查询某部门的直接子部门

```sql
SELECT * FROM departments
WHERE parent_id = 1 AND deleted_at IS NULL
ORDER BY sort ASC;
```

#### 5.1.3 查询完整部门树（递归查询，MySQL 8.0+）

```sql
WITH RECURSIVE dept_tree AS (
    -- 递归起点：顶级部门
    SELECT id, parent_id, dept_code, dept_name, dept_desc, leader_id, sort, status, 0 AS level
    FROM departments
    WHERE parent_id = 0 AND deleted_at IS NULL
    
    UNION ALL
    
    -- 递归部分：子部门
    SELECT d.id, d.parent_id, d.dept_code, d.dept_name, d.dept_desc, d.leader_id, d.sort, d.status, dt.level + 1
    FROM departments d
    INNER JOIN dept_tree dt ON d.parent_id = dt.id
    WHERE d.deleted_at IS NULL
)
SELECT * FROM dept_tree
ORDER BY level, sort;
```

#### 5.1.4 查询某部门的所有子孙部门（递归）

```sql
WITH RECURSIVE dept_descendants AS (
    -- 起点：指定部门
    SELECT id, parent_id, dept_code, dept_name, 0 AS level
    FROM departments
    WHERE id = 1 AND deleted_at IS NULL
    
    UNION ALL
    
    -- 递归：子部门
    SELECT d.id, d.parent_id, d.dept_code, d.dept_name, dd.level + 1
    FROM departments d
    INNER JOIN dept_descendants dd ON d.parent_id = dd.id
    WHERE d.deleted_at IS NULL
)
SELECT * FROM dept_descendants;
```

#### 5.1.5 查询某部门的完整路径（从根到当前节点）

```sql
WITH RECURSIVE dept_path AS (
    -- 起点：当前部门
    SELECT id, parent_id, dept_code, dept_name, dept_name AS full_path, 1 AS level
    FROM departments
    WHERE id = 5 AND deleted_at IS NULL
    
    UNION ALL
    
    -- 递归：向上查找父部门
    SELECT d.id, d.parent_id, d.dept_code, d.dept_name,
           CONCAT(d.dept_name, '/', dp.full_path) AS full_path,
           dp.level + 1
    FROM departments d
    INNER JOIN dept_path dp ON d.id = dp.parent_id
    WHERE d.deleted_at IS NULL
)
SELECT full_path FROM dept_path ORDER BY level DESC LIMIT 1;
-- 输出：总部/技术部/前端组
```

### 5.2 树形结构操作

#### 5.2.1 新增子部门

```sql
-- 在技术部（id=2）下新增子部门
INSERT INTO departments (parent_id, dept_code, dept_name, dept_desc, leader_id, sort, status)
VALUES (2, 'TESTING', '测试组', '负责软件测试', 7, 3, 1);
```

#### 5.2.2 移动部门（变更父部门）

```sql
-- 将前端组（id=5）移动到总部（id=1）下
UPDATE departments
SET parent_id = 1, updated_at = NOW()
WHERE id = 5;
```

#### 5.2.3 查询某部门的路径层级

```sql
-- 查询某部门有多少级子部门
WITH RECURSIVE dept_level AS (
    SELECT id, parent_id, dept_name, 1 AS depth
    FROM departments
    WHERE parent_id = 0 AND deleted_at IS NULL
    
    UNION ALL
    
    SELECT d.id, d.parent_id, d.dept_name, dl.depth + 1
    FROM departments d
    INNER JOIN dept_level dl ON d.parent_id = dl.id
    WHERE d.deleted_at IS NULL
)
SELECT MAX(depth) AS max_depth FROM dept_level;
```

---

## 六、AI 开发引导提示

### 6.1 如何使用此文档生成 CRUD 代码

当使用 AI 工具（如 Cursor、GitHub Copilot、Trae 等）生成代码时，请按以下格式提供提示：

#### 6.1.1 生成 Entity/Model 层代码

**提示词示例：**
```
请根据以下数据库表结构生成 Entity/Model 类：

表名：departments
数据库：MySQL
语言/框架：[Java Spring Boot / Python FastAPI / Node.js NestJS / 等]

要求：
1. 使用 ORM 注解/装饰器
2. 包含字段注释
3. 包含软删除支持（deleted_at）
4. 时间字段使用自动填充
```

#### 6.1.2 生成 DTO/VO 类

**提示词示例：**
```
请为 departments 表生成以下 DTO 类：
1. DepartmentCreateDTO（创建部门，排除 id、created_at、updated_at、deleted_at）
2. DepartmentUpdateDTO（更新部门，所有字段可选）
3. DepartmentVO（返回视图，包含关联的负责人信息）
4. DepartmentTreeVO（树形结构视图，包含 children 字段）
```

#### 6.1.3 生成 Service 层代码

**提示词示例：**
```
请为 departments 表生成 Service 层代码，包含以下功能：
1. 创建部门
2. 更新部门
3. 删除部门（软删除）
4. 查询部门详情
5. 查询部门树形结构（递归查询所有子部门）
6. 查询子部门列表
7. 移动部门（变更 parent_id）

要求：
- 使用事务管理
- 包含参数校验
- 处理循环引用（不能将部门移动到自己的子部门下）
```

#### 6.1.4 生成 Controller/路由代码

**提示词示例：**
```
请为 departments 模块生成 RESTful API 路由：
- GET    /api/departments          获取部门树
- GET    /api/departments/{id}     获取部门详情
- POST   /api/departments          创建部门
- PUT    /api/departments/{id}     更新部门
- DELETE /api/departments/{id}     删除部门（软删除）
- GET    /api/departments/{id}/children  获取子部门列表
- PUT    /api/departments/{id}/move      移动部门
```

### 6.2 关键业务逻辑提示

#### 6.2.1 部门树形结构

- 使用 `parent_id = 0` 标识根节点
- 递归查询时需过滤 `deleted_at IS NULL`
- 移动部门时需校验：不能将部门移动到自己或其子部门下（防止循环引用）
- `sort` 字段控制同级部门的显示顺序

#### 6.2.2 用户部门关联

- 用户加入部门时，需检查 `(user_id, dept_id)` 是否已存在（唯一约束）
- 设置主部门时，需将该用户其他 `is_primary = 1` 的记录改为 `0`
- 删除用户或部门时，关联记录会自动级联删除

#### 6.2.3 文件管理

- 上传文件时，先计算 MD5，检查是否已存在相同文件（秒传功能）
- 使用 `business_type + business_id` 实现文件与任意业务的灵活关联
- 软删除：设置 `deleted_at`，不直接物理删除
- `storage_type` 决定文件的实际存储位置和处理逻辑

### 6.3 常见查询模板

#### 查询部门树（带用户数量统计）
```sql
SELECT d.*,
       (SELECT COUNT(DISTINCT ur.user_id)
        FROM user_department_relation ur
        WHERE ur.dept_id = d.id) AS user_count
FROM departments d
WHERE d.deleted_at IS NULL AND d.parent_id = 0
ORDER BY d.sort ASC;
```

#### 查询用户的完整部门路径
```sql
SELECT d.dept_name
FROM user_department_relation ur
JOIN departments d ON ur.dept_id = d.id
WHERE ur.user_id = ? AND ur.is_primary = 1;
```

#### 统计部门下所有子部门的用户总数
```sql
WITH RECURSIVE all_depts AS (
    SELECT id FROM departments WHERE id = ? AND deleted_at IS NULL
    UNION ALL
    SELECT d.id FROM departments d
    INNER JOIN all_depts ad ON d.parent_id = ad.id
    WHERE d.deleted_at IS NULL
)
SELECT COUNT(DISTINCT ur.user_id) AS total_users
FROM user_department_relation ur
WHERE ur.dept_id IN (SELECT id FROM all_depts);
```

---

## 附录

### A. 测试数据说明

数据库提供了以下测试数据用于开发和测试：

**部门数据（6条）：**
| id | parent_id | dept_code | dept_name | 说明 |
|----|-----------|-----------|-----------|------|
| 1 | 0 | HEADQUARTERS | 总部 | 根部门 |
| 2 | 1 | TECH | 技术部 | 总部子部门 |
| 3 | 1 | HR | 人力资源部 | 总部子部门 |
| 4 | 1 | FINANCE | 财务部 | 总部子部门 |
| 5 | 2 | FRONTEND | 前端组 | 技术部子部门 |
| 6 | 2 | BACKEND | 后端组 | 技术部子部门 |

**用户部门关联数据（50+条）：**
- user1~user6 分别关联到对应部门
- user7~user50 批量关联到后端组（dept_id=6）

**文件数据（4条）：**
- 包含头像、文档、图片三种业务类型的示例文件

### B. 软删除规范

所有支持软删除的表（`departments`、`files`）遵循以下规范：

- `deleted_at = NULL` 表示记录正常
- `deleted_at != NULL` 表示记录已删除，值为删除时间
- 查询时必须添加 `WHERE deleted_at IS NULL` 条件
- 删除操作应更新 `deleted_at` 字段，而非物理删除

---

> 本文档为系统数据库的完整设计文档，适用于开发、测试、运维等全生命周期。如有疑问，请参考原始 SQL 文件：`sql/my_sys_db.sql`
