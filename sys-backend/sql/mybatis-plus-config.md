# MyBatis-Plus 配置与开发规范

## 1. 全局配置说明

### application.yml 配置项

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deletedAt
      logic-delete-value: "NOW()"
      logic-not-delete-value: "NULL"
```

### 1.1 驼峰映射配置（map-underscore-to-camel-case）

| 配置项 | 值 | 说明 |
|--------|-----|------|
| map-underscore-to-camel-case | true | 开启数据库字段下划线命名到 Java 驼峰命名的自动映射 |

**作用：**

- 数据库字段 `user_name` 自动映射到实体类属性 `userName`
- 数据库字段 `created_at` 自动映射到实体类属性 `createdAt`
- 数据库字段 `deleted_at` 自动映射到实体类属性 `deletedAt`

**示例：**

```sql
-- 数据库表字段
id, user_name, created_at, updated_at, deleted_at
```

```java
// 自动映射到实体类
private Long id;
private String userName;
private LocalDateTime createdAt;
private LocalDateTime updatedAt;
private LocalDateTime deletedAt;
```

### 1.2 日志配置（log-impl）

| 配置项 | 值 | 说明 |
|--------|-----|------|
| log-impl | org.apache.ibatis.logging.stdout.StdOutImpl | 使用标准输出打印 SQL 日志 |

**作用：**

- 在控制台输出完整的 SQL 语句及参数
- 便于开发调试阶段查看 SQL 执行情况
- 生产环境建议关闭或替换为更高效的日志实现

**输出示例：**

```text
==>  Preparing: SELECT id, username, email, created_at FROM users WHERE id = ?
==> Parameters: 1(Long)
<==      Total: 1
```

---

## 2. 逻辑删除配置

### 2.1 配置项说明

| 配置项 | 值 | 说明 |
|--------|-----|------|
| logic-delete-field | deletedAt | 全局逻辑删除字段名 |
| logic-delete-value | NOW() | 标记为删除时的值（当前时间戳） |
| logic-not-delete-value | NULL | 未删除状态的值 |

### 2.2 逻辑删除的使用规则

**核心原则：**

1. 所有业务表应包含 `deleted_at` 字段，类型为 `DATETIME` 或 `TIMESTAMP`
2. 默认值为 `NULL`，表示记录未被删除
3. 删除操作时，字段值被设置为 `NOW()`，记录删除时间
4. 查询时自动过滤 `deleted_at IS NOT NULL` 的记录

**数据库表设计规范：**

```sql
ALTER TABLE table_name
  ADD COLUMN deleted_at DATETIME DEFAULT NULL COMMENT '逻辑删除时间，NULL表示未删除';
```

**注意事项：**

- 使用 `deleteById()` 方法时，实际执行的是 `UPDATE` 操作
- 使用 `selectList()`、`selectById()` 等方法时，自动追加 `WHERE deleted_at IS NULL` 条件
- 如果需要查询包含已删除的记录，需使用自定义 SQL 或 `@TableLogic` 注解控制

---

## 3. 各服务配置差异说明

### 3.1 当前项目服务列表

| 服务名称 | 端口 | 是否使用 MyBatis-Plus | 配置差异 |
|----------|------|----------------------|----------|
| auth-service | 7703 | 是 | 标准配置（参考基准） |
| sys-service | 待定 | 是 | 与 auth-service 配置一致 |
| ai-service | 待定 | 否 | 主要使用 Spring AI，不依赖 MyBatis-Plus |
| file-service | 待定 | 是 | 可能有独立配置 |
| gateway-service | 待定 | 否 | 网关服务，无数据库操作 |

### 3.2 通用配置模板

各服务如需使用 MyBatis-Plus，应在 `application.yml` 中添加以下配置：

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true       # 驼峰映射
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # SQL日志
  global-config:
    db-config:
      id-type: auto                          # 主键自增
      logic-delete-field: deletedAt          # 逻辑删除字段
      logic-delete-value: "NOW()"            # 删除值
      logic-not-delete-value: "NULL"         # 未删除值
```

---

## 4. Mapper 接口编写规范

### 4.1 基本要求

- 所有 Mapper 接口必须继承 `BaseMapper<T>`
- 必须添加 `@Mapper` 注解
- 接口命名规范：`[实体名]Mapper`，如 `UserMapper`、`ChatSessionMapper`

### 4.2 标准模板

```java
package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.YourEntity;

/**
 * [表名] Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 [表名] 表的数据访问层
 */
@Mapper
public interface YourEntityMapper extends BaseMapper<YourEntity> {
    // 自定义方法可在此添加
}
```

### 4.3 常用方法说明

| 方法名 | 说明 | 返回值 |
|--------|------|--------|
| insert(T entity) | 插入一条记录 | int（影响行数） |
| deleteById(Serializable id) | 根据 ID 删除（逻辑删除） | int |
| deleteBatchIds(Collection idList) | 批量删除 | int |
| updateById(T entity) | 根据 ID 更新 | int |
| selectById(Serializable id) | 根据 ID 查询 | T |
| selectList(Wrapper queryWrapper) | 条件查询列表 | List |
| selectPage(Page page, Wrapper queryWrapper) | 分页查询 | Page |
| selectCount(Wrapper queryWrapper) | 根据条件查询总数 | Long |

### 4.4 自定义 SQL 示例

如需复杂查询，可使用 `@Select` 注解或 XML 映射：

```java
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据邮箱查询用户
     */
    @Select("SELECT * FROM users WHERE email = #{email} AND deleted_at IS NULL")
    User selectByEmail(@Param("email") String email);
    
    /**
     * 查询用户及其部门信息（复杂关联查询）
     */
    @Select("SELECT u.*, d.name AS dept_name " +
            "FROM users u " +
            "LEFT JOIN user_department_relation udr ON u.id = udr.user_id " +
            "LEFT JOIN departments d ON udr.department_id = d.id " +
            "WHERE u.id = #{userId} AND u.deleted_at IS NULL")
    Map<String, Object> selectUserWithDepartment(@Param("userId") Long userId);
}
```

---

## 5. Entity 实体类注解规范

### 5.1 基本要求

- 实体类必须放在 `org.example.entity` 包下
- 使用 `@Data` 注解简化 Getter/Setter
- 使用 `@TableName` 指定表名
- 使用 `@TableId` 指定主键策略
- 逻辑删除字段使用 `@TableLogic` 注解

### 5.2 标准模板

```java
package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * [表名] 实体类
 * 对应数据库表 [table_name]
 */
@Data
@TableName("table_name")
public class YourEntity {
    
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    // 其他业务字段...
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 删除时间（软删除，NULL 表示未删除）
     */
    @TableLogic
    private LocalDateTime deletedAt;
}
```

### 5.3 常用注解说明

#### @TableName

| 属性 | 说明 | 示例 |
|------|------|------|
| value | 指定数据库表名 | @TableName("users") |

#### @TableId

| 属性 | 说明 | 示例 |
|------|------|------|
| type | 主键生成策略 | @TableId(type = IdType.AUTO) |

**主键生成策略（IdType）：**

| 枚举值 | 说明 | 适用场景 |
|--------|------|----------|
| AUTO | 数据库自增 | 主键为自增整型 |
| ASSIGN_ID | 雪花算法分配 ID | 分布式系统，主键为 Long |
| ASSIGN_UUID | UUID | 主键为字符串 |
| NONE | 无策略，跟随全局 | 默认值 |
| INPUT | 手动输入 | 业务主键 |

#### @TableField

| 属性 | 说明 | 示例 |
|------|------|------|
| value | 指定数据库字段名 | @TableField("user_name") |
| exist | 是否为数据库字段 | @TableField(exist = false) |
| fill | 自动填充策略 | @TableField(fill = FieldFill.INSERT) |

**自动填充策略（FieldFill）：**

| 枚举值 | 说明 |
|--------|------|
| DEFAULT | 不处理 |
| INSERT | 插入时填充 |
| UPDATE | 更新时填充 |
| INSERT_UPDATE | 插入和更新时都填充 |

#### @TableLogic

用于标记逻辑删除字段，配合全局配置实现软删除：

```java
@TableLogic
private LocalDateTime deletedAt;
```

### 5.4 参考示例

#### User 实体（auth-service）

```java
@Data
@TableName("users")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    private String password;
    private String salt;
    private String nickname;
    private String email;
    private String phone;
    private Long avatar;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private Integer userType;
    private String lastLoginIp;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableLogic
    private LocalDateTime deletedAt;
}
```

#### ChatSession 实体（common-module）

```java
@Data
@TableName("chat_session")
public class ChatSession {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    private Long userId;
    private String sessionName;
    private Integer isPinned;
    private Integer reportCount;
    private String sessionType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableLogic
    private LocalDateTime deletedAt;
}
```

---

## 6. 常用 CRUD 示例

### 6.1 插入示例

```java
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public boolean createUser(User user) {
        // 方式 1：使用 insert
        int rows = userMapper.insert(user);
        return rows > 0;
    }
    
    @Override
    public boolean batchCreateUsers(List<User> users) {
        // 方式 2：批量插入（循环）
        int totalRows = 0;
        for (User user : users) {
            totalRows += userMapper.insert(user);
        }
        return totalRows > 0;
    }
}
```

**注意事项：**

- 如果主键使用 `AUTO`，插入后 `user.getId()` 会自动填充生成的 ID
- 如果主键使用 `ASSIGN_ID`，MyBatis-Plus 会自动生成雪花 ID

### 6.2 查询示例

#### 根据 ID 查询

```java
// 自动添加 WHERE deleted_at IS NULL 条件
User user = userMapper.selectById(1L);
```

#### 条件查询

```java
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

// 查询单个用户
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq("username", "admin")
       .eq("status", 1);
User user = userMapper.selectOne(wrapper);

// 查询列表
QueryWrapper<User> listWrapper = new QueryWrapper<>();
listWrapper.like("email", "@example.com")
           .orderByDesc("created_at")
           .last("LIMIT 10");
List<User> users = userMapper.selectList(listWrapper);

// 查询总数
QueryWrapper<User> countWrapper = new QueryWrapper<>();
countWrapper.eq("gender", 1);
Long count = userMapper.selectCount(countWrapper);
```

#### 使用 LambdaQueryWrapper（推荐）

```java
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getUsername, "admin")
       .eq(User::getStatus, 1)
       .orderByDesc(User::getCreatedAt);
List<User> users = userMapper.selectList(wrapper);
```

### 6.3 更新示例

```java
// 方式 1：根据 ID 更新（推荐）
User user = userMapper.selectById(1L);
user.setNickname("新昵称");
user.setEmail("new@example.com");
userMapper.updateById(user);

// 方式 2：使用 UpdateWrapper
LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
wrapper.eq(User::getId, 1L)
       .set(User::getNickname, "新昵称")
       .set(User::getUpdatedAt, LocalDateTime.now());
userMapper.update(null, wrapper);
```

### 6.4 删除示例

#### 逻辑删除（推荐）

```java
// 单条逻辑删除（实际执行 UPDATE 设置 deleted_at = NOW()）
userMapper.deleteById(1L);

// 批量逻辑删除
List<Long> ids = Arrays.asList(1L, 2L, 3L);
userMapper.deleteBatchIds(ids);

// 条件逻辑删除
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getStatus, 0); // 删除状态为 0 的用户
userMapper.delete(wrapper);
```

**生成的 SQL：**

```sql
-- 实际执行的 SQL（逻辑删除）
UPDATE users SET deleted_at = NOW() WHERE id = 1 AND deleted_at IS NULL;
```

#### 物理删除（慎用）

如需物理删除，需自定义 SQL：

```java
@Delete("DELETE FROM users WHERE id = #{id}")
int physicalDeleteById(@Param("id") Long id);
```

### 6.5 分页查询示例

#### 配置分页插件

```java
@Configuration
public class MybatisPlusConfig {
    
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
```

#### 使用分页查询

```java
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public Page<User> getUserPage(int pageNum, int pageSize) {
        // 创建分页对象
        Page<User> page = new Page<>(pageNum, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreatedAt);
        
        // 执行分页查询
        return userMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<User> searchUsers(String keyword, int pageNum, int pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(User::getUsername, keyword)
               .or()
               .like(User::getEmail, keyword)
               .orderByDesc(User::getCreatedAt);
        
        return userMapper.selectPage(page, wrapper);
    }
}
```

#### 分页结果处理

```java
Page<User> page = userService.getUserPage(1, 10);

// 获取分页数据
List<User> users = page.getRecords();

// 获取分页信息
long total = page.getTotal();           // 总记录数
long pages = page.getPages();           // 总页数
long current = page.getCurrent();       // 当前页码
long size = page.getSize();             // 每页条数

// 构建响应
Map<String, Object> result = new HashMap<>();
result.put("records", users);
result.put("total", total);
result.put("pages", pages);
result.put("current", current);
result.put("size", size);
```

---

## 7. 附录

### 7.1 依赖配置

```xml
<!-- MyBatis-Plus -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.5.5</version>
</dependency>

<!-- MySQL 驱动 -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

### 7.2 自动填充处理器（可选）

如需自动填充 `createdAt` 和 `updatedAt`，可添加以下配置：

```java
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
    
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime::now, LocalDateTime.class);
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime::now, LocalDateTime.class);
    }
    
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime::now, LocalDateTime.class);
    }
}
```

### 7.3 快速检查清单

开发新实体和 Mapper 时，请检查以下项目：

- [ ] 实体类添加 `@TableName` 注解
- [ ] 主键字段添加 `@TableId` 注解，并指定正确的策略
- [ ] 逻辑删除字段添加 `@TableLogic` 注解
- [ ] Mapper 接口继承 `BaseMapper<T>`
- [ ] Mapper 接口添加 `@Mapper` 注解
- [ ] 数据库表包含 `deleted_at` 字段
- [ ] 数据库表包含 `created_at` 和 `updated_at` 字段（推荐）
