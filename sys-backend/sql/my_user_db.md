# my_user_db 用户数据库完整设计文档

## 1. 数据库基本信息

| 项目 | 说明 |
|------|------|
| 数据库名称 | `my_user_db` |
| 数据库用途 | 用户认证与权限管理，实现用户注册/登录、角色管理、多对多用户角色关联 |
| 字符集 | `utf8mb4`（支持完整 UTF-8 字符，包含 emoji） |
| 存储引擎 | `InnoDB`（支持事务、行级锁、外键约束） |

---

## 2. 表清单概览

| 序号 | 表名 | 中文说明 | 主要用途 |
|------|------|----------|----------|
| 1 | `users` | 用户表 | 存储用户账号、个人信息、登录状态 |
| 2 | `roles` | 角色表 | 存储角色定义（角色编码、名称、描述、排序） |
| 3 | `user_role_relation` | 用户角色关联表 | 实现用户与角色的多对多关联 |

---

## 3. 表详细说明

### 3.1 users（用户表）

#### 3.1.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `users` |
| 注释 | 用户表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 3.1.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 用户ID | **主键**，自增 |
| `username` | varchar(50) | NOT NULL | 无 | 用户名（登录账号） | **唯一键** `username_unique` |
| `password` | varchar(100) | NOT NULL | 无 | 密码（加密存储） | - |
| `salt` | varchar(32) | NULL | NULL | 密码加密盐值 | - |
| `nickname` | varchar(50) | NULL | NULL | 昵称/显示名 | - |
| `email` | varchar(100) | NULL | NULL | 邮箱 | **唯一键** `email_unique` |
| `phone` | varchar(20) | NULL | NULL | 手机号 | **唯一键** `phone_unique` |
| `avatar` | bigint | NULL | NULL | 头像ID | - |
| `gender` | tinyint | NULL | 0 | 性别（0=未知 1=男 2=女） | - |
| `birthday` | date | NULL | NULL | 生日 | - |
| `status` | tinyint | NOT NULL | 1 | 账号状态（1=正常 0=禁用 2=未激活） | - |
| `user_type` | tinyint | NULL | 1 | 用户类型（1=普通用户 2=管理员 9=超级管理员） | - |
| `last_login_ip` | varchar(50) | NULL | NULL | 最后登录IP | - |
| `last_login_time` | datetime | NULL | NULL | 最后登录时间 | - |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除） | NULL 表示未删除 |

#### 3.1.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `username_unique` | 唯一索引 | `username` | 用户名唯一，防止重复注册 |
| `phone_unique` | 唯一索引 | `phone` | 手机号唯一 |
| `email_unique` | 唯一索引 | `email` | 邮箱唯一 |

#### 3.1.4 表关联关系

| 关联类型 | 关联表 | 关联方式 | 说明 |
|----------|--------|----------|------|
| 逻辑关联（多对多） | `roles` | 通过 `user_role_relation` 关联表 | 一个用户可拥有多个角色，一个角色可分配给多个用户 |
| 外键关联（级联） | `user_role_relation` | `user_role_relation.user_id` → `users.id` | ON DELETE CASCADE / ON UPDATE CASCADE |

#### 3.1.5 枚举值说明

**status（账号状态）**

| 值 | 含义 | 说明 |
|----|------|------|
| 0 | 禁用 | 账号被禁用，无法登录 |
| 1 | 正常 | 账号状态正常，可正常使用 |
| 2 | 未激活 | 账号已注册但未完成激活（如邮箱验证） |

**user_type（用户类型）**

| 值 | 含义 | 说明 |
|----|------|------|
| 1 | 普通用户 | 默认类型，仅拥有基础功能权限 |
| 2 | 管理员 | 拥有用户管理、角色分配权限 |
| 9 | 超级管理员 | 拥有系统所有操作权限 |

**gender（性别）**

| 值 | 含义 | 说明 |
|----|------|------|
| 0 | 未知 | 默认值，用户未设置性别 |
| 1 | 男 | 男性 |
| 2 | 女 | 女性 |

---

### 3.2 roles（角色表）

#### 3.2.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `roles` |
| 注释 | 角色表（用于权限管理，关联用户表） |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 3.2.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 角色ID（主键） | **主键**，自增 |
| `role_code` | varchar(50) | NOT NULL | 无 | 角色编码（唯一，如：SUPER_ADMIN/ADMIN/USER） | **唯一键** `role_code_unique` |
| `role_name` | varchar(50) | NOT NULL | 无 | 角色名称（显示用，如：超级管理员/管理员/普通用户） | - |
| `role_desc` | varchar(255) | NULL | NULL | 角色描述（说明该角色的权限范围、适用人群） | - |
| `status` | tinyint | NOT NULL | 1 | 角色状态（1=正常 0=禁用） | 禁用后该角色下所有用户无法使用该角色权限 |
| `sort` | int | NULL | 100 | 角色排序（数字越小，显示越靠前） | - |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 角色创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 角色更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除，NULL表示未删除） | - |

#### 3.2.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `role_code_unique` | 唯一索引 | `role_code` | 角色编码唯一，避免重复创建相同角色 |

#### 3.2.4 表关联关系

| 关联类型 | 关联表 | 关联方式 | 说明 |
|----------|--------|----------|------|
| 逻辑关联（多对多） | `users` | 通过 `user_role_relation` 关联表 | 一个角色可分配给多个用户 |
| 外键关联（级联） | `user_role_relation` | `user_role_relation.role_id` → `roles.id` | ON DELETE CASCADE / ON UPDATE CASCADE |

#### 3.2.5 枚举值说明

**status（角色状态）**

| 值 | 含义 | 说明 |
|----|------|------|
| 0 | 禁用 | 角色被禁用，该角色下所有用户无法使用该角色权限 |
| 1 | 正常 | 角色状态正常 |

---

### 3.3 user_role_relation（用户角色关联表）

#### 3.3.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `user_role_relation` |
| 注释 | 用户角色关联表（实现用户与角色的多对多关联） |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 3.3.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 关联ID（主键） | **主键**，自增 |
| `user_id` | bigint | NOT NULL | 无 | 用户ID（关联users表的id） | **外键** `fk_user_role_user_id`，联合唯一键 `user_role_unique` |
| `role_id` | bigint | NOT NULL | 无 | 角色ID（关联roles表的id） | **外键** `fk_user_role_role_id`，联合唯一键 `user_role_unique` |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 关联创建时间（用户分配角色的时间） | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 关联更新时间 | 自动更新 |

#### 3.3.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `user_role_unique` | 唯一索引 | `user_id`, `role_id` | 一个用户不能重复分配同一个角色（联合唯一） |
| `role_id_index` | 普通索引 | `role_id` | 提升根据角色ID查询用户的效率 |
| `fk_user_role_user_id` | 外键索引 | `user_id` | 外键约束（自动创建） |
| `fk_user_role_role_id` | 外键索引 | `role_id` | 外键约束（自动创建） |

#### 3.3.4 表关联关系

| 关联类型 | 关联表 | 关联方式 | 说明 |
|----------|--------|----------|------|
| 外键关联（级联删除） | `users` | `user_id` → `users.id` | ON DELETE CASCADE：用户删除时自动删除关联记录；ON UPDATE CASCADE：用户ID更新时自动更新 |
| 外键关联（级联删除） | `roles` | `role_id` → `roles.id` | ON DELETE CASCADE：角色删除时自动删除关联记录；ON UPDATE CASCADE：角色ID更新时自动更新 |

---

## 4. 表关联关系说明

### 4.1 整体关联图

```
users  ──────< user_role_relation >────── roles
(用户表)     (关联表/中间表)              (角色表)
```

### 4.2 关联关系类型

| 关联 | 关系类型 | 实现方式 | 说明 |
|------|----------|----------|------|
| users ↔ roles | **多对多（M:N）** | 通过 `user_role_relation` 中间表 | 一个用户可拥有多个角色，一个角色可分配给多个用户 |

### 4.3 外键约束说明

| 外键名 | 从表.字段 | 主表.字段 | 删除策略 | 更新策略 |
|--------|-----------|-----------|----------|----------|
| `fk_user_role_user_id` | `user_role_relation.user_id` | `users.id` | CASCADE（级联删除） | CASCADE（级联更新） |
| `fk_user_role_role_id` | `user_role_relation.role_id` | `roles.id` | CASCADE（级联删除） | CASCADE（级联更新） |

### 4.4 级联行为说明

- **删除用户**：`users` 表中删除某用户时，`user_role_relation` 中该用户的所有关联记录自动删除
- **删除角色**：`roles` 表中删除某角色时，`user_role_relation` 中该角色的所有关联记录自动删除
- **更新主键**：当 `users.id` 或 `roles.id` 更新时，关联表中的对应外键值自动同步更新

---

## 5. AI 开发引导提示

### 5.1 如何使用此文档生成 CRUD 代码

#### 步骤一：确定技术栈

在请求 AI 生成代码前，明确以下信息：
- 后端框架：Spring Boot / Express.js / FastAPI / 等
- ORM 工具：MyBatis / JPA / Sequelize / Prisma / SQLAlchemy / 等
- 数据库连接池：HikariCP / Druid / 等

#### 步骤二：向 AI 提供以下上下文

```
请基于以下数据库表结构，生成完整的 CRUD 代码。

技术栈：[你的技术栈]
数据库：MySQL 8.x，字符集 utf8mb4
表：
  1. users（用户表） - 17个字段，主键id，软删除字段deleted_at
  2. roles（角色表） - 9个字段，主键id，软删除字段deleted_at
  3. user_role_relation（关联表） - 5个字段，主键id，有外键约束

关键约束：
  - users.username / users.phone / users.email 均为唯一约束
  - user_role_relation.user_id + role_id 联合唯一
  - 软删除：查询时需过滤 deleted_at IS NULL
  - 枚举值：users.status（0/1/2）、users.user_type（1/2/9）、users.gender（0/1/2）
  - roles.status（0/1）
  - roles.sort 默认值 100，用于排序

请生成：
  1. 实体类（Entity/Model）
  2. Mapper/Repository 层
  3. Service 层（含业务逻辑）
  4. Controller 层（RESTful API）
  5. DTO（请求/响应对象）
```

#### 步骤三：常见 CRUD 场景提示

| 场景 | AI 提示词示例 |
|------|---------------|
| 用户注册 | 生成用户注册接口，检查 username/phone/email 唯一性，密码加密存储 |
| 用户登录 | 生成登录接口，验证 username+password，返回 token，更新 last_login_ip/time |
| 查询用户列表 | 分页查询，过滤 deleted_at IS NULL，支持按 status/user_type 筛选 |
| 分配角色 | 生成接口：为用户分配角色，检查 user_id 和 role_id 是否存在 |
| 查询用户角色 | 生成接口：根据 user_id 查询该用户所有角色（三表 JOIN） |
| 软删除用户 | 生成接口：设置 deleted_at = NOW()，而非物理删除 |
| 角色 CRUD | 生成角色的增删改查，按 sort 排序 |

#### 步骤四：关键业务规则提醒

生成代码时务必让 AI 注意以下规则：

1. **软删除过滤**：所有查询必须添加 `WHERE deleted_at IS NULL` 条件
2. **唯一性校验**：注册/修改用户时，检查 username、phone、email 是否已存在
3. **密码安全**：密码不可明文存储，需使用 MD5+salt 或 bcrypt 等加密算法
4. **事务管理**：分配/撤销角色时需使用事务，确保数据一致性
5. **分页查询**：列表接口必须支持分页（page + size 参数）
6. **权限校验**：涉及角色/权限的操作需校验当前用户权限

### 5.2 示例：向 AI 发送的完整 Prompt

```
我使用 Spring Boot + MyBatis-Plus + MySQL 技术栈。

数据库表结构如下：
- users 表：id, username(唯一), password, salt, nickname, email(唯一), phone(唯一), avatar, gender(0/1/2), birthday, status(0/1/2), user_type(1/2/9), last_login_ip, last_login_time, created_at, updated_at, deleted_at(软删除)
- roles 表：id, role_code(唯一), role_name, role_desc, status(0/1), sort(默认100), created_at, updated_at, deleted_at(软删除)
- user_role_relation 表：id, user_id(外键), role_id(外键), created_at, updated_at，联合唯一(user_id, role_id)

请生成：
1. 用户注册接口（POST /api/users/register）
2. 用户登录接口（POST /api/users/login）
3. 分页查询用户列表接口（GET /api/users）
4. 为用户分配角色接口（POST /api/users/{userId}/roles）
5. 查询用户角色列表接口（GET /api/users/{userId}/roles）

要求：
- 使用 MyBatis-Plus 的软删除功能（@TableLogic）
- 密码使用 MD5 + salt 加密
- 登录成功后更新 last_login_ip 和 last_login_time
- 所有列表接口支持分页
- 分配角色时检查用户和角色是否存在，使用事务
- 返回统一格式：{code, message, data}
```

---

> **文档版本**：v1.0  
> **最后更新**：2026-04-27  
> **维护人**：系统团队
