# 跨数据库表关联关系文档

> 最后更新时间：2026-04-27

## 一、数据库清单与分布说明

### 1.1 数据库概览

本项目采用 **多数据库架构**，将不同业务模块的数据分离到独立数据库中，以实现业务解耦和服务独立部署。

| 序号 | 数据库名 | 中文说明 | 表数量 | 主要用途 | 服务归属 |
|------|----------|----------|--------|----------|----------|
| 1 | `my_user_db` | 用户管理数据库 | 3 张 | 用户认证与权限管理 | auth-service |
| 2 | `my_sys_db` | 系统数据库 | 3 张 | 部门管理、用户部门关联、文件管理 | sys-service |
| 3 | `my_file_db` | 文件数据库 | 1 张 | 文件元数据管理 | file-service |

### 1.2 各数据库表清单

#### 1.2.1 `my_user_db`（用户管理数据库）

| 序号 | 表名 | 中文名称 | 主要用途 |
|------|------|----------|----------|
| 1 | `users` | 用户表 | 存储用户账号、个人信息、登录状态 |
| 2 | `roles` | 角色表 | 存储角色定义（角色编码、名称、描述） |
| 3 | `user_role_relation` | 用户角色关联表 | 实现用户与角色的多对多关联 |

**服务归属**：`auth-service`

**数据源配置**：`spring.datasource.user.*`

---

#### 1.2.2 `my_sys_db`（系统数据库）

| 序号 | 表名 | 中文名称 | 主要用途 |
|------|------|----------|----------|
| 1 | `departments` | 部门表 | 支持树形结构的部门管理 |
| 2 | `user_department_relation` | 用户部门关联表 | 实现用户与部门的多对多关联 |
| 3 | `files` | 文件表 | 存储文件元数据信息 |

**服务归属**：`sys-service`

**数据源配置**：`spring.datasource.sys.*`

---

#### 1.2.3 `my_file_db`（文件数据库）

| 序号 | 表名 | 中文名称 | 主要用途 |
|------|------|----------|----------|
| 1 | `files` | 文件表 | 存储文件元数据信息 |

**服务归属**：`file-service`

**数据源配置**：`spring.datasource.file.*`

---

## 二、核心关联关系清单

### 2.1 关联关系总览

| 序号 | 关系类型 | 表A | 表B | 关系强度 | 所属数据库 | 关联方式 | 说明 |
|------|----------|-----|-----|----------|------------|----------|------|
| 1 | 多对多（M:N） | `users` | `roles` | 强关联 | `my_user_db` | 通过 `user_role_relation` | 一个用户可拥有多个角色，一个角色可分配给多个用户 |
| 2 | 多对多（M:N） | `users`（my_user_db） | `departments`（my_sys_db） | 跨库关联 | 跨 my_user_db 和 my_sys_db | 通过 `user_department_relation` | 一个用户可属于多个部门，一个部门可有多个用户 |
| 3 | 多对一（N:1） | `files`（my_sys_db） | `users`（my_user_db） | 跨库关联 | 跨 my_sys_db 和 my_user_db | `files.upload_user_id` → `users.id` | 一个用户可上传多个文件 |
| 4 | 多对一（N:1） | `files` | 业务表 | 弱关联 | 所在数据库 | `files.business_type` + `files.business_id` | 文件关联到具体业务记录 |
| 5 | 自关联（树形） | `departments` | `departments` | 强关联 | `my_sys_db` | `departments.parent_id` → `departments.id` | 部门层级树形结构 |

### 2.2 关联关系详细说明

#### 2.2.1 `users` ↔ `roles`（多对多）

**数据库**：`my_user_db`

**关联方式**：通过中间表 `user_role_relation` 实现

| 属性 | 说明 |
|------|------|
| 关联类型 | 多对多（M:N） |
| 中间表 | `user_role_relation` |
| 关联字段 | `user_role_relation.user_id` → `users.id` |
| 关联字段 | `user_role_relation.role_id` → `roles.id` |
| 外键约束 | 有（`fk_user_role_user_id`、`fk_user_role_role_id`） |
| 级联策略 | ON DELETE CASCADE / ON UPDATE CASCADE |
| 唯一约束 | `user_role_unique`（user_id + role_id 联合唯一） |

**关联图**：
```
users ────< user_role_relation >──── roles
(用户)       (中间表)                 (角色)
```

---

#### 2.2.2 `users` ↔ `departments`（多对多，跨库）

**所属数据库**：`my_user_db` 和 `my_sys_db`

**关联方式**：通过中间表 `user_department_relation` 实现

| 属性 | 说明 |
|------|------|
| 关联类型 | 多对多（M:N），跨数据库 |
| 中间表 | `user_department_relation`（位于 my_sys_db） |
| 关联字段 | `user_department_relation.user_id` → `my_user_db.users.id` |
| 关联字段 | `user_department_relation.dept_id` → `my_sys_db.departments.id` |
| 外键约束 | 有（`fk_user_dept_user_id`、`fk_user_dept_dept_id`） |
| 级联策略 | ON DELETE CASCADE / ON UPDATE CASCADE |
| 唯一约束 | `user_dept_unique`（user_id + dept_id 联合唯一） |
| 额外字段 | `is_primary`：标记用户的主部门（1=是，0=否） |

**关联图**：
```
my_user_db.users ────< user_department_relation >──── my_sys_db.departments
     (用户)                   (中间表)                     (部门)
```

**跨库查询说明**：
- 微服务架构下，跨库关联查询应通过 **Feign 调用** 实现
- 不建议直接跨库 JOIN，会破坏服务边界

---

#### 2.2.3 `files` ↔ `users`（多对一）

**所属数据库**：`my_sys_db`（files） 和 `my_user_db`（users）

**关联方式**：通过文件表的 `upload_user_id` 字段关联

| 属性 | 说明 |
|------|------|
| 关联类型 | 多对一（N:1），跨数据库 |
| 关联字段 | `files.upload_user_id` → `users.id` |
| 外键约束 | 无（逻辑关联） |
| 空值允许 | 允许 NULL（部分文件可能没有上传者） |

**关联图**：
```
users ──────< files（my_sys_db）
(用户)        (文件表，通过 upload_user_id 关联)
```

---

#### 2.2.4 `files` ↔ 业务表（多对一，泛型关联）

**关联方式**：通过 `business_type` + `business_id` 实现泛型关联

| 属性 | 说明 |
|------|------|
| 关联类型 | 多对一（N:1），泛型关联 |
| 关联字段 | `files.business_type`（业务类型，如：avatar、document、image） |
| 关联字段 | `files.business_id`（业务记录 ID） |
| 外键约束 | 无（逻辑关联） |
| 空值允许 | 允许 NULL（文件可以不属于任何业务） |

**关联示例**：
```
business_type = 'user' + business_id = 1  →  users.id = 1（用户头像）
business_type = 'document' + business_id = 5  →  documents.id = 5（文档附件）
business_type = 'image' + business_id = 10  →  images.id = 10（图片关联）
```

---

#### 2.2.5 `departments` 自关联（树形结构）

**数据库**：`my_sys_db`

**关联方式**：通过 `parent_id` 字段实现自关联

| 属性 | 说明 |
|------|------|
| 关联类型 | 自关联（树形） |
| 关联字段 | `departments.parent_id` → `departments.id` |
| 根节点标识 | `parent_id = 0` 表示顶级部门 |
| 外键约束 | 无（逻辑关联） |

**树形示例**：
```
总部 (id=1, parent_id=0)
├── 技术部 (id=2, parent_id=1)
│   ├── 前端组 (id=5, parent_id=2)
│   └── 后端组 (id=6, parent_id=2)
├── 人力资源部 (id=3, parent_id=1)
└── 财务部 (id=4, parent_id=1)
```

---

## 三、关联查询示例 SQL

### 3.1 查询用户及其所有角色

**同库查询（my_user_db）**

```sql
-- 查询指定用户的角色列表
SELECT 
    u.id AS user_id,
    u.username,
    u.nickname,
    u.email,
    r.id AS role_id,
    r.role_code,
    r.role_name,
    r.role_desc
FROM users u
LEFT JOIN user_role_relation urr ON u.id = urr.user_id
LEFT JOIN roles r ON urr.role_id = r.id
WHERE u.id = 1
  AND u.deleted_at IS NULL
  AND r.deleted_at IS NULL;
```

**查询结果示例**：
```
| user_id | username | nickname | email          | role_id | role_code   | role_name | role_desc                          |
|---------|----------|----------|----------------|---------|-------------|-----------|------------------------------------|
| 1       | user1    | 张三     | user1@test.com | 1       | SUPER_ADMIN | 超级管理员 | 拥有系统所有操作权限               |
```

---

### 3.2 查询用户及其所有部门

**跨库查询（需通过服务调用或分布式查询实现）**

```sql
-- 在 my_sys_db 中查询（假设可通过跨库连接）
SELECT 
    u.id AS user_id,
    u.username,
    u.nickname,
    d.id AS dept_id,
    d.dept_code,
    d.dept_name,
    d.dept_desc,
    urd.is_primary
FROM my_sys_db.user_department_relation urd
JOIN my_user_db.users u ON urd.user_id = u.id
JOIN my_sys_db.departments d ON urd.dept_id = d.id
WHERE u.id = 2
  AND u.deleted_at IS NULL
  AND d.deleted_at IS NULL;
```

**微服务架构下的实现方式**：
```java
// 1. 通过 Feign 调用获取用户信息
UserDTO user = userFeignClient.getUserById(userId);

// 2. 通过本地服务查询用户部门关联
List<UserDepartmentRelation> deptRelations = 
    userDepartmentRelationService.getByUserId(userId);

// 3. 组装数据
List<DepartmentDTO> departments = deptRelations.stream()
    .map(rel -> departmentService.getById(rel.getDeptId()))
    .collect(Collectors.toList());
```

---

### 3.3 查询部门及其所有用户

```sql
-- 查询指定部门下的所有用户
SELECT 
    d.id AS dept_id,
    d.dept_code,
    d.dept_name,
    u.id AS user_id,
    u.username,
    u.nickname,
    u.email,
    urd.is_primary
FROM my_sys_db.departments d
JOIN my_sys_db.user_department_relation urd ON d.id = urd.dept_id
JOIN my_user_db.users u ON urd.user_id = u.id
WHERE d.id = 2
  AND u.deleted_at IS NULL
  AND d.deleted_at IS NULL
ORDER BY u.username;
```

---

### 3.4 查询用户上传的所有文件

```sql
-- 查询指定用户上传的所有文件
SELECT 
    u.id AS user_id,
    u.username,
    u.nickname,
    f.id AS file_id,
    f.file_name,
    f.file_path,
    f.file_size,
    f.file_type,
    f.storage_type,
    f.business_type,
    f.created_at
FROM my_user_db.users u
LEFT JOIN my_sys_db.files f ON u.id = f.upload_user_id
WHERE u.id = 1
  AND u.deleted_at IS NULL
  AND f.deleted_at IS NULL
ORDER BY f.created_at DESC;
```

---

### 3.5 查询用户及其部门和角色（综合查询）

**同库部分（角色）+ 跨库部分（部门）组合查询**

```sql
-- 查询用户基本信息、角色列表和部门列表
-- 注意：跨库查询需要数据库支持跨库 JOIN，或使用应用层组装

-- 步骤1：查询用户基本信息和角色（my_user_db）
SELECT 
    u.id,
    u.username,
    u.nickname,
    u.email,
    u.phone,
    u.status,
    u.user_type,
    r.id AS role_id,
    r.role_code,
    r.role_name
FROM users u
LEFT JOIN user_role_relation urr ON u.id = urr.user_id
LEFT JOIN roles r ON urr.role_id = r.id
WHERE u.id = 1
  AND u.deleted_at IS NULL
  AND r.deleted_at IS NULL;

-- 步骤2：查询用户部门（my_sys_db）
SELECT 
    d.id AS dept_id,
    d.dept_code,
    d.dept_name,
    d.dept_desc,
    urd.is_primary
FROM user_department_relation urd
JOIN departments d ON urd.dept_id = d.id
WHERE urd.user_id = 1
  AND d.deleted_at IS NULL;
```

**应用层组装示例（Java）**：
```java
// 综合查询用户信息（包含角色和部门）
public UserDetailVO getUserDetail(Long userId) {
    // 1. 查询用户基本信息（本地）
    User user = userService.getById(userId);
    
    // 2. 查询用户角色列表（本地）
    List<Role> roles = roleService.getRolesByUserId(userId);
    
    // 3. 查询用户部门列表（跨服务调用）
    List<DepartmentDTO> departments = sysFeignClient.getDepartmentsByUserId(userId);
    
    // 4. 组装 VO
    UserDetailVO vo = new UserDetailVO();
    vo.setUser(user);
    vo.setRoles(roles);
    vo.setDepartments(departments);
    return vo;
}
```

---

### 3.6 按业务类型查询文件

```sql
-- 按业务类型查询文件
SELECT 
    f.id,
    f.file_name,
    f.file_path,
    f.file_size,
    f.file_type,
    f.business_type,
    f.business_id,
    u.username AS uploader,
    f.created_at
FROM files f
LEFT JOIN users u ON f.upload_user_id = u.id
WHERE f.business_type = 'avatar'
  AND f.deleted_at IS NULL
ORDER BY f.created_at DESC;

-- 按业务类型分组统计文件数量
SELECT 
    f.business_type,
    COUNT(*) AS file_count,
    SUM(f.file_size) AS total_size
FROM files f
WHERE f.business_type IS NOT NULL
  AND f.deleted_at IS NULL
GROUP BY f.business_type
ORDER BY file_count DESC;
```

---

## 四、外键约束说明

### 4.1 user_role_relation 外键约束

| 属性 | 说明 |
|------|------|
| 表名 | `user_role_relation`（my_user_db） |
| 外键名 | `fk_user_role_user_id` |
| 外键字段 | `user_id` |
| 参照表 | `users` |
| 参照字段 | `id` |
| 删除策略 | `ON DELETE CASCADE`（级联删除） |
| 更新策略 | `ON UPDATE CASCADE`（级联更新） |

| 外键名 | `fk_user_role_role_id` |
|--------|------------------------|
| 外键字段 | `role_id` |
| 参照表 | `roles` |
| 参照字段 | `id` |
| 删除策略 | `ON DELETE CASCADE`（级联删除） |
| 更新策略 | `ON UPDATE CASCADE`（级联更新） |

**级联行为说明**：
- **删除用户**：当 `users` 表删除用户时，`user_role_relation` 中该用户的所有关联记录自动删除
- **删除角色**：当 `roles` 表删除角色时，`user_role_relation` 中该角色的所有关联记录自动删除
- **更新主键**：当 `users.id` 或 `roles.id` 更新时，关联表中的对应外键值自动同步更新

---

### 4.2 user_department_relation 外键约束

| 属性 | 说明 |
|------|------|
| 表名 | `user_department_relation`（my_sys_db） |
| 外键名 | `fk_user_dept_user_id` |
| 外键字段 | `user_id` |
| 参照表 | `users`（my_user_db） |
| 参照字段 | `id` |
| 删除策略 | `ON DELETE CASCADE`（级联删除） |
| 更新策略 | `ON UPDATE CASCADE`（级联更新） |

| 外键名 | `fk_user_dept_dept_id` |
|--------|------------------------|
| 外键字段 | `dept_id` |
| 参照表 | `departments`（my_sys_db） |
| 参照字段 | `id` |
| 删除策略 | `ON DELETE CASCADE`（级联删除） |
| 更新策略 | `ON UPDATE CASCADE`（级联更新） |

**级联行为说明**：
- **删除用户**：当 `users` 表删除用户时，`user_department_relation` 中该用户的所有关联记录自动删除
- **删除部门**：当 `departments` 表删除部门时，`user_department_relation` 中该部门的所有关联记录自动删除
- **更新主键**：当 `users.id` 或 `departments.id` 更新时，关联表中的对应外键值自动同步更新

---

### 4.3 级联策略汇总表

| 中间表 | 外键字段 | 参照表 | 删除策略 | 更新策略 | 影响范围 |
|--------|----------|--------|----------|----------|----------|
| `user_role_relation` | `user_id` | `users.id` | CASCADE | CASCADE | 删除用户时自动清理角色关联 |
| `user_role_relation` | `role_id` | `roles.id` | CASCADE | CASCADE | 删除角色时自动清理用户关联 |
| `user_department_relation` | `user_id` | `users.id` | CASCADE | CASCADE | 删除用户时自动清理部门关联 |
| `user_department_relation` | `dept_id` | `departments.id` | CASCADE | CASCADE | 删除部门时自动清理用户关联 |

---

## 五、AI 开发引导说明

### 5.1 如何根据关联关系生成代码

#### 5.1.1 关联查询代码生成规则

| 关联类型 | 代码实现方式 | 说明 |
|----------|--------------|------|
| **同库多对多**（users ↔ roles） | MyBatis-Plus + XML 映射 | 使用 LEFT JOIN 或 IN 查询 |
| **跨库多对多**（users ↔ departments） | Feign 调用 + 应用层组装 | 通过服务间调用获取关联数据 |
| **跨库多对一**（files ↔ users） | Feign 调用或缓存 | 查询文件时获取上传者信息 |
| **自关联树形**（departments） | MyBatis-Plus + 递归查询 | 使用 CTE 或应用层递归构建树 |
| **泛型关联**（files ↔ 业务表） | MyBatis-Plus 条件查询 | 根据 business_type 和 business_id 过滤 |

#### 5.1.2 查询用户信息时的关联加载策略

**基础查询**（仅用户信息）：
```java
User user = userService.getById(userId);
```

**扩展查询**（用户 + 角色）：
```java
// 适用于同库查询，性能较好
UserWithRolesVO vo = userService.getUserWithRoles(userId);
```

**完整查询**（用户 + 角色 + 部门）：
```java
// 跨库查询，需要通过 Feign 调用
UserDetailVO vo = new UserDetailVO();
vo.setUser(userService.getById(userId));
vo.setRoles(roleService.getRolesByUserId(userId));
vo.setDepartments(sysFeignClient.getDepartmentsByUserId(userId));
```

**关联加载时机**：
- **立即加载（Eager）**：查询用户时同步加载角色和部门（适用于详情接口）
- **延迟加载（Lazy）**：先查询用户，按需加载角色/部门（适用于列表接口）

---

### 5.2 使用 @TableField(exist = false) 处理关联查询

在 MyBatis-Plus 中，关联查询返回的字段如果不在数据库表中，需要使用 `@TableField(exist = false)` 注解。

**示例 1：用户实体类中添加角色列表字段**
```java
@Data
@TableName("users")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    private String password;
    private String nickname;
    private String email;
    
    /**
     * 关联查询字段：用户拥有的角色列表
     * 注意：此字段不在 users 表中，必须标注 exist = false
     */
    @TableField(exist = false)
    private List<Role> roles;
    
    /**
     * 关联查询字段：用户所属的部门列表
     * 注意：此字段不在 users 表中，必须标注 exist = false
     */
    @TableField(exist = false)
    private List<Department> departments;
}
```

**示例 2：文件实体类中添加上传者信息**
```java
@Data
@TableName("files")
public class File {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Long uploadUserId;
    private String businessType;
    private Long businessId;
    
    /**
     * 关联查询字段：上传者信息
     * 注意：此字段不在 files 表中，必须标注 exist = false
     */
    @TableField(exist = false)
    private User uploader;
}
```

**示例 3：部门实体类中添加用户列表**
```java
@Data
@TableName("departments")
public class Department {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long parentId;
    private String deptCode;
    private String deptName;
    private String deptDesc;
    private Long leaderId;
    
    /**
     * 关联查询字段：部门下的用户列表
     * 注意：此字段不在 departments 表中，必须标注 exist = false
     */
    @TableField(exist = false)
    private List<User> users;
    
    /**
     * 关联查询字段：子部门列表（树形结构）
     * 注意：此字段不在 departments 表中，必须标注 exist = false
     */
    @TableField(exist = false)
    private List<Department> children;
}
```

---

### 5.3 跨数据库查询注意事项

#### 5.3.1 微服务架构下的跨库查询原则

| 原则 | 说明 |
|------|------|
| **禁止直接跨库 JOIN** | 微服务架构下，每个服务只能访问自己的数据库，禁止直接跨库 JOIN |
| **通过 Feign 调用获取数据** | 跨库关联查询应通过 Feign 客户端调用其他服务获取数据 |
| **数据冗余策略** | 对于高频查询的关联数据，可以考虑适当冗余（如缓存用户名到文件表） |
| **分布式事务** | 跨库更新操作需要考虑分布式事务（如 Seata）或最终一致性 |
| **接口幂等性** | 跨服务调用应保证接口幂等性，避免重复操作导致数据不一致 |

#### 5.3.2 Feign 调用示例

**定义 Feign 客户端**：
```java
@FeignClient(name = "auth-service", path = "/api/users")
public interface UserFeignClient {
    
    @GetMapping("/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);
    
    @GetMapping("/{id}/roles")
    Result<List<RoleDTO>> getUserRoles(@PathVariable("id") Long id);
}

@FeignClient(name = "sys-service", path = "/api/departments")
public interface DepartmentFeignClient {
    
    @GetMapping("/user/{userId}")
    Result<List<DepartmentDTO>> getDepartmentsByUserId(@PathVariable("userId") Long userId);
}
```

**调用示例**：
```java
@Service
public class UserDetailService {
    
    @Autowired
    private UserFeignClient userFeignClient;
    
    @Autowired
    private DepartmentFeignClient departmentFeignClient;
    
    public UserDetailVO getUserDetail(Long userId) {
        // 1. 获取用户基本信息
        UserDTO user = userFeignClient.getUserById(userId).getData();
        
        // 2. 获取用户角色
        List<RoleDTO> roles = userFeignClient.getUserRoles(userId).getData();
        
        // 3. 获取用户部门
        List<DepartmentDTO> departments = departmentFeignClient
            .getDepartmentsByUserId(userId).getData();
        
        // 4. 组装数据
        UserDetailVO vo = new UserDetailVO();
        vo.setUser(user);
        vo.setRoles(roles);
        vo.setDepartments(departments);
        return vo;
    }
}
```

#### 5.3.3 跨库查询性能优化

| 优化方式 | 说明 |
|----------|------|
| **批量查询** | 使用 IN 查询批量获取关联数据，避免 N+1 问题 |
| **缓存策略** | 对高频查询的关联数据使用 Redis 缓存（如用户角色映射） |
| **异步加载** | 使用 CompletableFuture 并行加载多个关联数据 |
| **分页优化** | 跨库分页查询时，先获取主表 ID，再批量查询关联数据 |

---

### 5.4 AI 提示词示例

以下是可以直接发送给 AI 智能体的完整提示词，用于生成关联查询代码。

#### 5.4.1 生成用户详情查询代码

```
请基于以下数据库结构，生成 Spring Boot + MyBatis-Plus 的用户详情查询代码。

数据库结构：
- my_user_db.users：id, username, nickname, email, phone, status, user_type
- my_user_db.roles：id, role_code, role_name, role_desc
- my_user_db.user_role_relation：id, user_id, role_id（多对多关联表）
- my_sys_db.departments：id, dept_code, dept_name, parent_id
- my_sys_db.user_department_relation：id, user_id, dept_id, is_primary（多对多关联表）

要求：
1. 生成 User 实体类，包含关联字段 @TableField(exist = false) private List<Role> roles
2. 生成 UserDetailVO 类，包含用户信息、角色列表、部门列表
3. 生成 UserService 的 getUserDetail(Long userId) 方法
4. 同库查询（用户+角色）使用 MyBatis-Plus + XML 映射
5. 跨库查询（部门）使用 Feign 调用 sys-service
6. 所有查询需过滤软删除（deleted_at IS NULL）
7. 返回统一格式：Result<UserDetailVO>

请生成完整的实体类、Service、Mapper、Controller 代码。
```

#### 5.4.2 生成文件列表查询代码（包含上传者信息）

```
请基于以下数据库结构，生成文件列表查询代码。

数据库结构：
- my_sys_db.files：id, file_name, file_path, file_size, file_type, upload_user_id, business_type, business_id
- my_user_db.users：id, username, nickname（上传者信息）

要求：
1. 生成 File 实体类，包含关联字段 @TableField(exist = false) private User uploader
2. 生成 FileService 的 getFileList 方法，支持分页和条件查询
3. 上传者信息通过 Feign 调用 auth-service 获取
4. 批量查询用户信息，避免 N+1 问题
5. 支持按 business_type 和 upload_user_id 过滤
6. 返回统一格式：Result<Page<File>>

请生成完整的实体类、Service、Mapper 代码。
```

#### 5.4.3 生成部门树查询代码

```
请基于以下数据库结构，生成部门树查询代码。

数据库结构：
- my_sys_db.departments：id, parent_id, dept_code, dept_name, dept_desc, leader_id, sort, status, deleted_at

要求：
1. 生成 Department 实体类，包含关联字段 @TableField(exist = false) private List<Department> children
2. 生成 DepartmentService 的 getDeptTree 方法，返回完整部门树
3. 使用递归或 CTE 查询构建树形结构
4. 过滤软删除和禁用状态的部门
5. 按 sort 字段排序
6. 返回统一格式：Result<List<Department>>

请生成完整的实体类、Service、Mapper 代码。
```

---

### 5.5 常见开发场景与最佳实践

#### 5.5.1 场景一：用户登录时加载角色信息

```java
@Service
public class AuthService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleService roleService;
    
    public LoginVO login(String username, String password) {
        // 1. 验证用户
        User user = userService.getByUsername(username);
        
        // 2. 校验密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        // 3. 加载用户角色
        List<Role> roles = roleService.getRolesByUserId(user.getId());
        
        // 4. 组装登录结果
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRoles(roles.stream().map(Role::getRoleCode).collect(Collectors.toList()));
        vo.setToken(JwtUtil.generateToken(user.getId(), user.getUsername()));
        return vo;
    }
}
```

#### 5.5.2 场景二：批量查询文件列表并加载上传者

```java
@Service
public class FileService {
    
    @Autowired
    private FileMapper fileMapper;
    
    @Autowired
    private UserFeignClient userFeignClient;
    
    public Page<File> getFileList(FileQueryDTO query) {
        // 1. 分页查询文件列表
        Page<File> page = new Page<>(query.getPage(), query.getSize());
        fileMapper.selectPage(page, buildQueryWrapper(query));
        
        // 2. 批量获取上传者 ID
        List<Long> userIds = page.getRecords().stream()
            .map(File::getUploadUserId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        
        // 3. 批量查询用户信息（避免 N+1）
        Map<Long, UserDTO> userMap = userFeignClient
            .getUsersByIds(userIds)
            .getData()
            .stream()
            .collect(Collectors.toMap(UserDTO::getId, u -> u));
        
        // 4. 填充上传者信息
        page.getRecords().forEach(file -> {
            if (file.getUploadUserId() != null) {
                file.setUploader(userMap.get(file.getUploadUserId()));
            }
        });
        
        return page;
    }
}
```

#### 5.5.3 场景三：为用户分配角色

```java
@Service
public class UserRoleService {
    
    @Autowired
    private UserRoleRelationMapper relationMapper;
    
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 1. 检查用户是否存在
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 检查角色是否存在
        List<Role> roles = roleService.listByIds(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new BusinessException("部分角色不存在");
        }
        
        // 3. 删除用户原有角色
        relationMapper.delete(new QueryWrapper<UserRoleRelation>()
            .eq("user_id", userId));
        
        // 4. 批量插入新角色关联
        List<UserRoleRelation> relations = roleIds.stream()
            .map(roleId -> {
                UserRoleRelation relation = new UserRoleRelation();
                relation.setUserId(userId);
                relation.setRoleId(roleId);
                return relation;
            })
            .collect(Collectors.toList());
        
        // 5. 批量保存
        relationMapper.insertBatch(relations);
    }
}
```

---

## 六、附录

### 6.1 数据库表字段速查表

#### 6.1.1 users 表

| 字段 | 类型 | 注释 |
|------|------|------|
| id | bigint | 用户ID（主键） |
| username | varchar(50) | 用户名（唯一） |
| password | varchar(100) | 密码（加密存储） |
| salt | varchar(32) | 密码加密盐值 |
| nickname | varchar(50) | 昵称 |
| email | varchar(100) | 邮箱（唯一） |
| phone | varchar(20) | 手机号（唯一） |
| avatar | bigint | 头像ID |
| gender | tinyint | 性别（0=未知 1=男 2=女） |
| birthday | date | 生日 |
| status | tinyint | 状态（1=正常 0=禁用 2=未激活） |
| user_type | tinyint | 类型（1=普通用户 2=管理员 9=超级管理员） |
| last_login_ip | varchar(50) | 最后登录IP |
| last_login_time | datetime | 最后登录时间 |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |
| deleted_at | datetime | 删除时间（软删除） |

#### 6.1.2 roles 表

| 字段 | 类型 | 注释 |
|------|------|------|
| id | bigint | 角色ID（主键） |
| role_code | varchar(50) | 角色编码（唯一） |
| role_name | varchar(50) | 角色名称 |
| role_desc | varchar(255) | 角色描述 |
| status | tinyint | 状态（1=正常 0=禁用） |
| sort | int | 排序（默认100） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |
| deleted_at | datetime | 删除时间（软删除） |

#### 6.1.3 departments 表

| 字段 | 类型 | 注释 |
|------|------|------|
| id | bigint | 部门ID（主键） |
| parent_id | bigint | 父部门ID（0=顶级） |
| dept_code | varchar(50) | 部门编码（唯一） |
| dept_name | varchar(100) | 部门名称 |
| dept_desc | varchar(255) | 部门描述 |
| leader_id | bigint | 部门负责人ID |
| sort | int | 排序（默认100） |
| status | tinyint | 状态（1=正常 0=禁用） |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |
| deleted_at | datetime | 删除时间（软删除） |

#### 6.1.4 files 表

| 字段 | 类型 | 注释 |
|------|------|------|
| id | bigint | 文件ID（主键） |
| file_name | varchar(255) | 原始文件名 |
| file_path | varchar(500) | 文件存储路径 |
| file_size | bigint | 文件大小（字节） |
| file_type | varchar(100) | 文件MIME类型 |
| file_ext | varchar(20) | 文件扩展名 |
| md5 | varchar(32) | 文件MD5值 |
| storage_type | tinyint | 存储类型（1=本地 2=OSS 3=MinIO） |
| upload_user_id | bigint | 上传用户ID |
| business_type | varchar(50) | 业务类型 |
| business_id | bigint | 业务ID |
| created_at | datetime | 创建时间 |
| updated_at | datetime | 更新时间 |
| deleted_at | datetime | 删除时间（软删除） |

---

### 6.2 关联关系图（文本版）

```
┌─────────────────────────────────────────────────────────────────────┐
│                          my_user_db                                 │
│  ┌────────────┐     ┌──────────────────────┐     ┌────────────┐   │
│  │   users    │────<│ user_role_relation   │>────│   roles    │   │
│  │  (用户)    │     │   (用户角色关联)      │     │  (角色)    │   │
│  └─────┬──────┘     └──────────────────────┘     └────────────┘   │
│        │                                                          │
└────────┼──────────────────────────────────────────────────────────┘
         │ 跨库关联
         │
┌────────┼──────────────────────────────────────────────────────────┐
│        │                         my_sys_db                        │
│  ┌─────▼──────┐     ┌──────────────────────┐     ┌────────────┐  │
│  │ departments│────<│user_department_relation│   │   files    │  │
│  │  (部门)    │     │  (用户部门关联)       │     │  (文件)    │  │
│  └─────┬──────┘     └──────────────────────┘     └─────┬──────┘  │
│        │                                              │           │
│        └───────────── self-join ──────────────────────┘           │
│                     (parent_id → id)                              │
└───────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                          my_file_db                                 │
│  ┌────────────┐                                                     │
│  │   files    │ ← 与 my_sys_db.files 结构相同，独立存储             │
│  │  (文件)    │                                                     │
│  └────────────┘                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

> **文档版本**：v1.0  
> **最后更新**：2026-04-27  
> **维护人**：系统团队  
> **适用范围**：auth-service、sys-service、file-service 三个微服务的跨库关联查询开发
