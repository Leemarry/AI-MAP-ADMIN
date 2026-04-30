# my_user_db 用户数据库完整设计文档

## 1. 数据库基本信息

| 项目 | 说明 |
|------|------|
| 数据库名称 | `my_user_db` |
| 数据库用途 | 用户认证、权限管理、公司管理、菜单权限控制，实现 RBAC 多租户权限体系 |
| 字符集 | `utf8mb4`（支持完整 UTF-8 字符，包含 emoji） |
| 存储引擎 | `InnoDB`（支持事务、行级锁） |
| 表数量 | 7 张表 |

---

## 2. 表清单概览

| 序号 | 表名 | 中文说明 | 主要用途 |
|------|------|----------|----------|
| 1 | `users` | 用户表 | 存储用户账号、个人信息、登录状态、公司归属 |
| 2 | `roles` | 角色表 | 存储角色定义（角色编码、名称、描述、排序、公司归属） |
| 3 | `user_role_relation` | 用户角色关联表 | 实现用户与角色的多对多关联 |
| 4 | `sys_company` | 公司信息表 | 多公司/多租户场景，每个公司独立管理用户和角色 |
| 5 | `sys_menu` | 系统菜单表 | 支持树形结构（目录/菜单/按钮），全局统一维护 |
| 6 | `sys_role_menu` | 角色菜单关联表 | 实现角色与菜单的多对多关联（含按钮级权限） |
| 7 | `sys_company_menu` | 公司菜单授权表 | 超级管理员控制各公司可用的菜单范围，实现公司级菜单授权 |

---

## 3. 表关联关系图（ER图）

```
sys_company ──────< users (company_id)
     │                  │
     │                  └──────< user_role_relation >────── roles
     │                           (用户角色关联)               │
     │                                                       │
     └──────────────────────────────────────────────────────< │
                              (company_id)                     │
                                                              │
sys_menu ──────< sys_role_menu >────── roles
(菜单表)        (角色菜单关联)          (角色表)

sys_company ──────< sys_company_menu >────── sys_menu
(公司表)           (公司菜单授权)             (菜单表)
```

### 关联关系说明

| 关联 | 关系类型 | 实现方式 | 说明 |
|------|----------|----------|------|
| users ↔ roles | 多对多 | `user_role_relation` 中间表 | 一个用户可拥有多个角色，一个角色可分配给多个用户 |
| roles ↔ sys_menu | 多对多 | `sys_role_menu` 中间表 | 一个角色可关联多个菜单/按钮，一个菜单可被多个角色关联 |
| sys_company ↔ sys_menu | 多对多 | `sys_company_menu` 中间表 | 超级管理员授权公司可用的菜单范围，公司只能使用已授权的菜单 |
| sys_company → users | 一对多 | `users.company_id` 逻辑外键 | 一个公司下有多个用户 |
| sys_company → roles | 一对多 | `roles.company_id` 逻辑外键 | 一个公司下有多个角色 |
| sys_menu 自关联 | 父子关系 | `sys_menu.parent_id` | 菜单树形结构：目录 → 菜单 → 按钮 |

---

## 4. 表详细说明

### 4.1 users（用户表）

#### 4.1.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `users` |
| 注释 | 用户表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.1.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 用户ID | **主键**，自增 |
| `username` | varchar(50) | NOT NULL | 无 | 用户名（登录账号） | **唯一键** `username_unique` |
| `password` | varchar(100) | NOT NULL | 无 | 密码（MD5+salt加密存储） | MD5(password + salt) |
| `salt` | varchar(32) | NULL | NULL | 密码加密盐值 | - |
| `nickname` | varchar(50) | NULL | NULL | 昵称/显示名 | - |
| `email` | varchar(100) | NULL | NULL | 邮箱 | **唯一键** `email_unique` |
| `phone` | varchar(20) | NULL | NULL | 手机号 | **唯一键** `phone_unique` |
| `avatar` | bigint | NULL | NULL | 头像ID | 关联文件服务 |
| `gender` | tinyint | NULL | 0 | 性别（0=未知 1=男 2=女） | - |
| `birthday` | date | NULL | NULL | 生日 | - |
| `status` | tinyint | NOT NULL | 1 | 账号状态（1=正常 0=禁用 2=未激活） | - |
| `user_type` | tinyint | NULL | 1 | 用户类型（1=普通用户 2=管理员 9=超级管理员） | - |
| `company_id` | bigint | NULL | NULL | 所属公司ID | NULL 表示未分配公司（如超级管理员） |
| `last_login_ip` | varchar(50) | NULL | NULL | 最后登录IP | - |
| `last_login_time` | datetime | NULL | NULL | 最后登录时间 | - |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除） | NULL 表示未删除 |

#### 4.1.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `username_company_unique` | 唯一索引 | `username`, `company_id` | 同一公司内用户名唯一，不同公司允许同名用户 |
| `idx_email` | 普通索引 | `email` | 邮箱查询加速，唯一性由业务逻辑校验 |
| `idx_phone` | 普通索引 | `phone` | 手机号查询加速，唯一性由业务逻辑校验 |
| `idx_company_id` | 普通索引 | `company_id` | 公司ID查询加速 |

> **设计说明**：用户名唯一索引从全局唯一 `username_unique` 改为联合唯一 `username_company_unique (username, company_id)`，允许不同公司拥有相同用户名。邮箱和手机号改为普通索引，唯一性由业务逻辑校验，避免多租户场景下跨公司冲突。

#### 4.1.4 枚举值说明

**status（账号状态）**

| 值 | 含义 | 说明 |
|----|------|------|
| 0 | 禁用 | 账号被禁用，无法登录 |
| 1 | 正常 | 账号状态正常，可正常使用 |
| 2 | 未激活 | 账号已注册但未完成激活 |

**user_type（用户类型）**

| 值 | 含义 | 说明 |
|----|------|------|
| 1 | 普通用户 | 默认类型 |
| 2 | 管理员 | 拥有管理权限 |
| 9 | 超级管理员 | 拥有系统所有权限 |

**gender（性别）**

| 值 | 含义 | 说明 |
|----|------|------|
| 0 | 未知 | 默认值 |
| 1 | 男 | 男性 |
| 2 | 女 | 女性 |

---

### 4.2 roles（角色表）

#### 4.2.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `roles` |
| 注释 | 角色表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.2.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 角色ID | **主键**，自增 |
| `role_code` | varchar(50) | NOT NULL | 无 | 角色编码（角色类型标识） | 联合唯一键 `role_code_company_unique` |
| `role_name` | varchar(50) | NOT NULL | 无 | 角色名称（显示用） | - |
| `role_desc` | varchar(255) | NULL | NULL | 角色描述 | - |
| `status` | tinyint | NOT NULL | 1 | 角色状态（1=正常 0=禁用） | 禁用后该角色下所有用户无法使用该角色权限 |
| `sort` | int | NULL | 100 | 角色排序（数字越小越靠前） | - |
| `company_id` | bigint | NULL | NULL | 所属公司ID | NULL 表示全局角色（仅 SUPER_ADMIN 使用） |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除） | NULL 表示未删除 |

#### 4.2.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `role_code_company_unique` | 唯一索引 | `role_code`, `company_id` | 同一公司内角色编码唯一，不同公司可拥有相同 role_code |

> **设计说明**：唯一索引由原来的 `role_code_unique`（单字段）改为 `role_code_company_unique`（联合索引），允许不同公司拥有相同 role_code（如默认公司和星辰科技都可以有 `COMPANY_ADMIN` 角色），SUPER_ADMIN 的 company_id=NULL 保证全局唯一。

#### 4.2.4 角色枚举说明

| role_code | role_name | company_id | 说明 |
|-----------|-----------|------------|------|
| `SUPER_ADMIN` | 超级管理员 | NULL（全局） | 拥有系统所有操作权限，可管理所有用户、角色、权限，可授权公司菜单 |
| `COMPANY_ADMIN` | 公司管理员 | 挂靠公司 | 拥有本公司用户管理、角色分配、内容管理、媒体管理权限 |
| `COMPANY_VIP` | 公司VIP用户 | 挂靠公司 | 拥有本公司内容管理、媒体管理、文件管理权限 |
| `COMPANY_USER` | 公司普通用户 | 挂靠公司 | 拥有本公司基础功能使用权限（仪表盘、文件管理） |

> **注意**：除 SUPER_ADMIN 外，所有角色必须挂靠公司（company_id 不为 NULL）。不同公司可拥有相同 role_code 的角色，通过 company_id 区分。

---

### 4.3 user_role_relation（用户角色关联表）

#### 4.3.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `user_role_relation` |
| 注释 | 用户角色关联表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.3.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 关联ID | **主键**，自增 |
| `user_id` | bigint | NOT NULL | 无 | 用户ID | 逻辑外键→`users.id`，联合唯一键 `user_role_unique` |
| `role_id` | bigint | NOT NULL | 无 | 角色ID | 逻辑外键→`roles.id`，联合唯一键 `user_role_unique` |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 关联创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 关联更新时间 | 自动更新 |

#### 4.3.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `user_role_unique` | 唯一索引 | `user_id`, `role_id` | 一个用户不能重复分配同一个角色 |
| `role_id_index` | 普通索引 | `role_id` | 提升根据角色ID查询用户的效率 |

---

### 4.4 sys_company（公司信息表）

#### 4.4.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `sys_company` |
| 注释 | 公司信息表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.4.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `company_id` | bigint | NOT NULL | AUTO_INCREMENT | 公司ID | **主键**，自增 |
| `company_name` | varchar(100) | NOT NULL | 无 | 公司名称 | - |
| `company_address` | varchar(255) | NULL | '' | 公司地址 | - |
| `company_contact` | varchar(50) | NULL | '' | 公司联系人 | - |
| `company_phone` | varchar(20) | NULL | '' | 公司电话 | - |
| `company_email` | varchar(100) | NULL | '' | 公司邮箱 | - |
| `company_intro` | text | NULL | NULL | 公司简介 | - |
| `logo_id` | bigint | NULL | NULL | 公司logo附件ID | 关联文件服务 |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除） | NULL 表示未删除 |

#### 4.4.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `company_id` | 主键 |

---

### 4.5 sys_menu（系统菜单表）

#### 4.5.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `sys_menu` |
| 注释 | 系统菜单表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.5.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 菜单ID | **主键**，自增 |
| `parent_id` | bigint | NULL | 0 | 父菜单ID | 0 表示顶级菜单 |
| `menu_name` | varchar(50) | NOT NULL | 无 | 菜单名称 | - |
| `menu_code` | varchar(50) | NOT NULL | 无 | 菜单编码（唯一标识） | **唯一键** `menu_code_unique` |
| `menu_type` | tinyint | NOT NULL | 2 | 菜单类型 | 1=目录 2=菜单 3=按钮 |
| `path` | varchar(200) | NULL | NULL | 路由路径 | 目录和按钮可为 NULL |
| `icon` | varchar(50) | NULL | NULL | 菜单图标 | Font Awesome 图标类名 |
| `sort` | int | NULL | 100 | 排序（数字越小越靠前） | - |
| `status` | tinyint | NOT NULL | 1 | 状态（1=正常 0=禁用） | - |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |
| `deleted_at` | datetime | NULL | NULL | 删除时间（软删除） | NULL 表示未删除 |

#### 4.5.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `menu_code_unique` | 唯一索引 | `menu_code` | 菜单编码全局唯一 |

#### 4.5.4 菜单类型枚举说明

**menu_type（菜单类型）**

| 值 | 含义 | 说明 |
|----|------|------|
| 1 | 目录 | 一级分类，如"系统管理"、"内容管理"，可包含子菜单 |
| 2 | 菜单 | 二级页面，如"用户管理"、"文章管理"、"仪表盘"，对应路由路径 |
| 3 | 按钮 | 三级操作权限，如"新增用户"、"删除文章"，用于按钮级权限控制 |

> **注意**：仪表盘（DASHBOARD）和文件管理（FILES）的 menu_type=2（菜单），作为独立菜单项直接展示在侧边栏，不包含子菜单。

#### 4.5.5 默认菜单树结构

```
├── 仪表盘 (DASHBOARD, 菜单, path=/)
├── 文件管理 (FILES, 菜单, path=/files)
├── 系统管理 (SYSTEM, 目录)
│   ├── 用户管理 (USER_MANAGE, 菜单, path=/users)
│   │   ├── 新增用户 (USER_CREATE, 按钮)
│   │   ├── 编辑用户 (USER_UPDATE, 按钮)
│   │   └── 删除用户 (USER_DELETE, 按钮)
│   ├── 角色管理 (ROLE_MANAGE, 菜单, path=/roles)
│   │   ├── 新增角色 (ROLE_CREATE, 按钮)
│   │   ├── 编辑角色 (ROLE_UPDATE, 按钮)
│   │   ├── 删除角色 (ROLE_DELETE, 按钮)
│   │   └── 分配权限 (ROLE_ASSIGN, 按钮)
│   ├── 公司管理 (COMPANY_MANAGE, 菜单, path=/company)
│   │   ├── 新增公司 (COMPANY_CREATE, 按钮)
│   │   ├── 编辑公司 (COMPANY_UPDATE, 按钮)
│   │   └── 删除公司 (COMPANY_DELETE, 按钮)
│   ├── 菜单管理 (MENU_MANAGE, 菜单, path=/menus)
│   │   ├── 新增菜单 (MENU_CREATE, 按钮)
│   │   ├── 编辑菜单 (MENU_UPDATE, 按钮)
│   │   └── 删除菜单 (MENU_DELETE, 按钮)
│   └── 基本设置 (SETTINGS, 菜单, path=/settings)
│       └── 保存设置 (SETTINGS_SAVE, 按钮)
├── 内容管理 (CONTENT, 目录)
│   ├── 文章管理 (ARTICLE_MANAGE, 菜单, path=/articles)
│   │   ├── 新增文章 (ARTICLE_CREATE, 按钮)
│   │   ├── 编辑文章 (ARTICLE_UPDATE, 按钮)
│   │   └── 删除文章 (ARTICLE_DELETE, 按钮)
│   └── 分类管理 (CATEGORY_MANAGE, 菜单, path=/categories)
│       ├── 新增分类 (CATEGORY_CREATE, 按钮)
│       ├── 编辑分类 (CATEGORY_UPDATE, 按钮)
│       └── 删除分类 (CATEGORY_DELETE, 按钮)
├── 媒体管理 (MEDIA, 目录)
│   ├── 视频管理 (VIDEO_MANAGE, 菜单, path=/media/video)
│   │   ├── 上传视频 (VIDEO_UPLOAD, 按钮)
│   │   └── 删除视频 (VIDEO_DELETE, 按钮)
│   └── 图片管理 (IMAGE_MANAGE, 菜单, path=/media/image)
│       ├── 上传图片 (IMAGE_UPLOAD, 按钮)
│       └── 删除图片 (IMAGE_DELETE, 按钮)
├── 开发工具 (TOOLS, 目录)
│   ├── 代码编辑器 (EDITOR, 菜单, path=/editor)
│   ├── 数据分析 (ANALYSIS, 菜单, path=/analysis)
│   ├── 数据库表管理 (DATABASE_TABLE, 菜单, path=/database-table)
│   ├── 智能体管理 (AGENTS, 菜单, path=/agents)
│   │   ├── 创建智能体 (AGENT_CREATE, 按钮)
│   │   ├── 编辑智能体 (AGENT_UPDATE, 按钮)
│   │   └── 删除智能体 (AGENT_DELETE, 按钮)
│   ├── 项目管理 (PROJECTS, 菜单, path=/projects)
│   │   ├── 创建项目 (PROJECT_CREATE, 按钮)
│   │   ├── 编辑项目 (PROJECT_UPDATE, 按钮)
│   │   └── 删除项目 (PROJECT_DELETE, 按钮)
│   └── 团队管理 (TEAM, 菜单, path=/team)
│       ├── 添加成员 (TEAM_MEMBER_ADD, 按钮)
│       ├── 编辑成员 (TEAM_MEMBER_UPDATE, 按钮)
│       └── 移除成员 (TEAM_MEMBER_REMOVE, 按钮)
```

**菜单统计**：2个独立菜单 + 4个目录 + 15个二级菜单 + 33个按钮 = 54个菜单项

---

### 4.6 sys_role_menu（角色菜单关联表）

#### 4.6.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `sys_role_menu` |
| 注释 | 角色菜单关联表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.6.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 关联ID | **主键**，自增 |
| `role_id` | bigint | NOT NULL | 无 | 角色ID | 逻辑外键→`roles.id`，联合唯一键 `role_menu_unique` |
| `menu_id` | bigint | NOT NULL | 无 | 菜单ID | 逻辑外键→`sys_menu.id`，联合唯一键 `role_menu_unique` |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |

#### 4.6.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `role_menu_unique` | 唯一索引 | `role_id`, `menu_id` | 角色菜单联合唯一 |
| `menu_id_index` | 普通索引 | `menu_id` | 提升根据菜单ID查询的效率 |

---

### 4.7 sys_company_menu（公司菜单授权表）

#### 4.7.1 表基本信息

| 项目 | 说明 |
|------|------|
| 表名 | `sys_company_menu` |
| 注释 | 公司菜单授权表 |
| 引擎 | InnoDB |
| 字符集 | utf8mb4 |

#### 4.7.2 字段详细列表

| 字段名 | 类型 | 是否允许空 | 默认值 | 注释 | 约束说明 |
|--------|------|------------|--------|------|----------|
| `id` | bigint | NOT NULL | AUTO_INCREMENT | 关联ID | **主键**，自增 |
| `company_id` | bigint | NOT NULL | 无 | 公司ID | 逻辑外键→`sys_company.company_id`，联合唯一键 `company_menu_unique` |
| `menu_id` | bigint | NOT NULL | 无 | 菜单ID | 逻辑外键→`sys_menu.id`，联合唯一键 `company_menu_unique` |
| `created_at` | datetime | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动填充 |
| `updated_at` | datetime | NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 | 自动更新 |

#### 4.7.3 索引信息

| 索引名 | 类型 | 字段 | 注释 |
|--------|------|------|------|
| `PRIMARY` | 主键索引 | `id` | 主键 |
| `company_menu_unique` | 唯一索引 | `company_id`, `menu_id` | 公司菜单联合唯一，同一公司不能重复授权同一菜单 |
| `menu_id_index` | 普通索引 | `menu_id` | 提升根据菜单ID查询的效率 |

#### 4.7.4 设计说明

`sys_company_menu` 是公司级菜单授权表，核心设计思路：

- **超级管理员**通过此表控制各公司可用的菜单范围
- **公司管理员**只能分配已授权给公司的菜单给本公司角色
- 用户查询菜单时需同时满足两个条件：**角色关联菜单** + **公司已授权菜单**，取交集
- 未被授权给公司的菜单，即使角色关联了也不会展示

**权限过滤流程**：

```
用户登录 → 获取用户角色 → 获取角色关联菜单 → 获取公司授权菜单 → 取交集 → 返回最终菜单
```

---

## 5. 角色权限矩阵

### 5.1 默认公司（company_id=1）角色权限

| 菜单/按钮 | SUPER_ADMIN | COMPANY_ADMIN(默认公司) | COMPANY_VIP(默认公司) | COMPANY_USER(默认公司) |
|-----------|:-----------:|:----------------------:|:--------------------:|:---------------------:|
| 仪表盘 | ✅ | ✅ | ✅ | ✅ |
| 文件管理 | ✅ | ✅ | ✅ | ✅ |
| 系统管理 | ✅ | ✅ | - | - |
| 用户管理 | ✅ | ✅ | - | - |
| 新增/编辑/删除用户 | ✅ | ✅ | - | - |
| 角色管理 | ✅ | ✅ | - | - |
| 新增/编辑/删除角色/分配权限 | ✅ | ✅ | - | - |
| 公司管理 | ✅ | ✅ | - | - |
| 新增/编辑/删除公司 | ✅ | ✅ | - | - |
| 菜单管理 | ✅ | - | - | - |
| 新增/编辑/删除菜单 | ✅ | - | - | - |
| 基本设置 | ✅ | ✅ | - | - |
| 保存设置 | ✅ | ✅ | - | - |
| 内容管理 | ✅ | ✅ | ✅ | - |
| 文章管理 | ✅ | ✅ | ✅ | - |
| 新增/编辑/删除文章 | ✅ | ✅ | ✅ | - |
| 分类管理 | ✅ | ✅ | ✅ | - |
| 新增/编辑/删除分类 | ✅ | ✅ | ✅ | - |
| 媒体管理 | ✅ | ✅ | ✅ | - |
| 视频管理 | ✅ | ✅ | ✅ | - |
| 上传/删除视频 | ✅ | ✅ | ✅ | - |
| 图片管理 | ✅ | ✅ | ✅ | - |
| 上传/删除图片 | ✅ | ✅ | ✅ | - |
| 开发工具 | ✅ | - | - | - |
| 代码编辑器/数据分析/数据库表管理 | ✅ | - | - | - |
| 智能体管理 | ✅ | - | - | - |
| 创建/编辑/删除智能体 | ✅ | - | - | - |
| 项目管理 | ✅ | - | - | - |
| 创建/编辑/删除项目 | ✅ | - | - | - |
| 团队管理 | ✅ | - | - | - |
| 添加/编辑/移除成员 | ✅ | - | - | - |

### 5.2 星辰科技（company_id=2）角色权限

| 菜单/按钮 | SUPER_ADMIN | COMPANY_ADMIN(星辰科技) | COMPANY_VIP(星辰科技) | COMPANY_USER(星辰科技) |
|-----------|:-----------:|:----------------------:|:--------------------:|:---------------------:|
| 仪表盘 | ✅ | ✅ | ✅ | ✅ |
| 文件管理 | ✅ | ✅ | ✅ | ✅ |
| 系统管理 | ✅ | ✅ | - | - |
| 用户管理 | ✅ | ✅ | - | - |
| 新增/编辑/删除用户 | ✅ | ✅ | - | - |
| 角色管理 | ✅ | ✅ | - | - |
| 新增/编辑/删除角色/分配权限 | ✅ | ✅ | - | - |
| 公司管理 | ✅ | - | - | - |
| 菜单管理 | ✅ | - | - | - |
| 基本设置 | ✅ | ✅ | - | - |
| 保存设置 | ✅ | ✅ | - | - |
| 内容管理 | ✅ | ✅ | ✅ | - |
| 文章管理 | ✅ | ✅ | ✅ | - |
| 新增/编辑/删除文章 | ✅ | ✅ | ✅ | - |
| 分类管理 | ✅ | ✅ | ✅ | - |
| 新增/编辑/删除分类 | ✅ | ✅ | ✅ | - |
| 媒体管理 | ✅ | ✅ | ✅ | - |
| 视频管理 | ✅ | ✅ | ✅ | - |
| 上传/删除视频 | ✅ | ✅ | ✅ | - |
| 图片管理 | ✅ | ✅ | ✅ | - |
| 上传/删除图片 | ✅ | ✅ | ✅ | - |
| 开发工具 | ✅ | - | - | - |

> **多角色合并规则**：用户拥有多个角色时，菜单和按钮权限取并集，去重后按 sort 排序。

---

## 6. 公司菜单授权详情

### 6.1 默认公司（company_id=1）授权菜单

| 授权范围 | 包含菜单 |
|----------|----------|
| 仪表盘 | 仪表盘 |
| 文件管理 | 文件管理 |
| 系统管理 | 用户管理、角色管理、公司管理、基本设置（含所有按钮权限，含保存设置） |
| 内容管理 | 文章管理、分类管理（含所有按钮权限） |
| 媒体管理 | 视频管理、图片管理（含所有按钮权限） |

**未授权菜单**：菜单管理（含按钮）、开发工具（含所有子菜单及按钮）

### 6.2 星辰科技（company_id=2）授权菜单

| 授权范围 | 包含菜单 |
|----------|----------|
| 仪表盘 | 仪表盘 |
| 文件管理 | 文件管理 |
| 系统管理 | 用户管理、角色管理、基本设置（含所有按钮权限，含保存设置） |
| 内容管理 | 文章管理、分类管理（含所有按钮权限） |
| 媒体管理 | 视频管理、图片管理（含所有按钮权限） |

**未授权菜单**：公司管理（含按钮）、菜单管理（含按钮）、开发工具（含所有子菜单及按钮）

### 6.3 授权差异对比

| 菜单 | 默认公司 | 星辰科技 | 说明 |
|------|:--------:|:--------:|------|
| 仪表盘 | ✅ | ✅ | 两家公司均授权 |
| 文件管理 | ✅ | ✅ | 两家公司均授权 |
| 用户管理 | ✅ | ✅ | 两家公司均授权 |
| 角色管理 | ✅ | ✅ | 两家公司均授权 |
| 公司管理 | ✅ | ❌ | 仅默认公司授权 |
| 菜单管理 | ❌ | ❌ | 两家公司均未授权（仅超级管理员可用） |
| 基本设置 | ✅ | ✅ | 两家公司均授权 |
| 内容管理 | ✅ | ✅ | 两家公司均授权 |
| 媒体管理 | ✅ | ✅ | 两家公司均授权 |
| 开发工具 | ❌ | ❌ | 两家公司均未授权（仅超级管理员可用） |
| 文件管理 | ✅ | ✅ | 两家公司均授权 |

---

## 7. 外键约束说明

> **设计决策**：本系统不使用数据库外键约束（FOREIGN KEY），关联关系通过业务逻辑层校验保证数据一致性。

**不使用外键的原因**：

| 原因 | 说明 |
|------|------|
| 软删除冲突 | `deleted_at` 软删除机制与外键 CASCADE 冲突，软删除记录仍占用外键引用 |
| 批量操作锁表 | 外键检查会导致批量插入/更新时锁表，影响性能 |
| 分布式不支持 | 微服务/分布式环境下跨库外键无法生效 |
| 运维成本高 | 数据迁移、恢复、清理时外键约束增加操作复杂度 |

**替代方案**：通过代码层逻辑校验保证数据一致性，包括：
- 删除主表记录前，先清理关联表中的对应记录
- 创建关联记录前，校验主表记录是否存在
- 使用唯一索引防止重复关联

---

## 8. 初始化数据

执行 `my_user_db.sql` 后，系统将自动创建以下默认数据：

### 8.1 数据总览

| 数据类型 | 详情 |
|----------|------|
| 公司 | 2 家：默认公司（company_id=1）、星辰科技（company_id=2） |
| 角色 | 7 个：SUPER_ADMIN + 每公司3个角色（COMPANY_ADMIN / COMPANY_VIP / COMPANY_USER） |
| 菜单 | 54 个：2个独立菜单 + 4个目录 + 15个二级菜单 + 33个按钮 |
| 用户 | 7 个：1个超级管理员 + 每公司3个用户 |
| 角色菜单关联 | 7个角色各自的菜单+按钮权限 |
| 公司菜单授权 | 2家公司各自的菜单授权范围 |

### 8.2 公司数据

| company_id | 公司名称 | 地址 | 联系人 | 电话 |
|------------|----------|------|--------|------|
| 1 | 默认公司 | 北京市朝阳区 | 张三 | 010-12345678 |
| 2 | 星辰科技 | 上海市浦东新区 | 李四 | 021-87654321 |

### 8.3 角色数据

| 角色ID | role_code | role_name | company_id | 说明 |
|--------|-----------|-----------|------------|------|
| 1 | SUPER_ADMIN | 超级管理员 | NULL | 全局角色，拥有系统所有权限 |
| 2 | COMPANY_ADMIN | 公司管理员 | 1 | 默认公司管理员 |
| 3 | COMPANY_VIP | 公司VIP用户 | 1 | 默认公司VIP用户 |
| 4 | COMPANY_USER | 公司普通用户 | 1 | 默认公司普通用户 |
| 5 | COMPANY_ADMIN | 公司管理员 | 2 | 星辰科技管理员 |
| 6 | COMPANY_VIP | 公司VIP用户 | 2 | 星辰科技VIP用户 |
| 7 | COMPANY_USER | 公司普通用户 | 2 | 星辰科技普通用户 |

### 8.4 测试账号列表

| 用户名 | 密码 | 昵称 | 邮箱 | 手机号 | 用户类型 | 所属公司 | 角色 |
|--------|------|------|------|--------|----------|----------|------|
| admin | 123456 | 超级管理员 | admin@example.com | 13800000001 | 超级管理员(9) | 无 | SUPER_ADMIN |
| admin_a | 123456 | 默认公司管理员 | admin_a@default.com | 13800000002 | 管理员(2) | 默认公司(1) | COMPANY_ADMIN |
| vip_a | 123456 | 默认公司VIP | vip_a@default.com | 13800000003 | 普通用户(1) | 默认公司(1) | COMPANY_VIP |
| user_a | 123456 | 默认公司用户 | user_a@default.com | 13800000004 | 普通用户(1) | 默认公司(1) | COMPANY_USER |
| admin_b | 123456 | 星辰科技管理员 | admin_b@startech.com | 13800000005 | 管理员(2) | 星辰科技(2) | COMPANY_ADMIN |
| vip_b | 123456 | 星辰科技VIP | vip_b@startech.com | 13800000006 | 普通用户(1) | 星辰科技(2) | COMPANY_VIP |
| user_b | 123456 | 星辰科技用户 | user_b@startech.com | 13800000007 | 普通用户(1) | 星辰科技(2) | COMPANY_USER |

> **密码加密方式**：MD5(密码 + 盐值)，每个用户拥有独立盐值。

---

> **文档版本**：v5.0
> **最后更新**：2026-04-29
> **维护人**：系统团队
