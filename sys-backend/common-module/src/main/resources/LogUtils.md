# LogUtils 使用指南

## 1. 工具类介绍

LogUtils 是一个基于 SLF4J 和 Logback 的日志工具类，提供了统一的日志记录方法，方便在各模块中使用。

### 主要特性：
- 支持 DEBUG、INFO、WARN、ERROR 四个日志级别
- 提供静态方法，使用简单
- 基于 SLF4J 接口，可灵活切换日志实现
- 支持异常信息记录

## 2. 依赖配置

由于 LogUtils 位于 common-module 中，所有依赖 common-module 的模块都可以直接使用。

common-module 的依赖配置已包含：
- SLF4J 日志接口
- Logback 日志实现

## 3. 使用方法

### 3.1 导入 LogUtils

```java
import org.example.utils.LogUtils;
```

### 3.2 记录不同级别的日志

#### DEBUG 级别（调试信息）
```java
// 基本用法
LogUtils.debug(YourClass.class, "调试信息");

// 带异常信息
LogUtils.debug(YourClass.class, "调试信息", exception);
```

#### INFO 级别（业务信息）
```java
// 基本用法
LogUtils.info(YourClass.class, "业务信息");

// 带异常信息
LogUtils.info(YourClass.class, "业务信息", exception);
```

#### WARN 级别（警告信息）
```java
// 基本用法
LogUtils.warn(YourClass.class, "警告信息");

// 带异常信息
LogUtils.warn(YourClass.class, "警告信息", exception);
```

#### ERROR 级别（错误信息）
```java
// 基本用法
LogUtils.error(YourClass.class, "错误信息");

// 带异常信息
LogUtils.error(YourClass.class, "错误信息", exception);
```

### 3.3 示例代码

```java
import org.example.utils.LogUtils;

public class UserService {
    public void login(String username) {
        LogUtils.info(UserService.class, "用户登录: " + username);
        
        try {
            // 登录逻辑
            LogUtils.debug(UserService.class, "验证用户凭据");
            // 登录成功
            LogUtils.info(UserService.class, "登录成功: " + username);
        } catch (Exception e) {
            LogUtils.error(UserService.class, "登录失败", e);
        }
    }
}
```

## 4. 日志级别控制

### 4.1 开发环境

在开发环境中，通常需要看到详细的调试信息，可以在 `application-dev.yml` 中配置：

```yaml
logging:
  level:
    org.example: debug
```

### 4.2 生产环境（打包后）

在生产环境中，为了性能和安全性，通常只需要记录 INFO 及以上级别的日志，关闭 DEBUG 日志。

在 `application-prod.yml` 中配置：

```yaml
logging:
  level:
    org.example: info
```

### 4.3 自定义 logback 配置

如果需要更详细的日志配置，可以在各模块的 `src/main/resources` 目录下创建 `logback.xml` 文件：

#### 开发环境配置（logback-dev.xml）

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="info">
        <appender-ref ref="CONSOLE" />
    </root>
    
    <!-- 开发环境开启 debug 日志 -->
    <logger name="org.example" level="debug" />
</configuration>
```

#### 生产环境配置（logback-prod.xml）

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="info">
        <appender-ref ref="CONSOLE" />
    </root>
    
    <!-- 生产环境关闭 debug 日志 -->
    <logger name="org.example" level="info" />
</configuration>
```

### 4.4 打包时的日志控制

在 Maven 打包时，可以通过激活不同的 profile 来使用不同的日志配置：

1. 在 `pom.xml` 中配置 profile：

```xml
<profiles>
    <profile>
        <id>dev</id>
        <properties>
            <logback.config>logback-dev.xml</logback.config>
        </properties>
    </profile>
    <profile>
        <id>prod</id>
        <properties>
            <logback.config>logback-prod.xml</logback.config>
        </properties>
    </profile>
</profiles>
```

2. 在打包时指定 profile：

```bash
# 开发环境打包（包含 debug 日志）
mvn package -P dev

# 生产环境打包（不包含 debug 日志）
mvn package -P prod
```

## 5. 最佳实践

1. **合理使用日志级别**：
   - DEBUG：详细的调试信息，仅在开发和测试环境使用
   - INFO：重要的业务信息，如用户操作、系统状态等
   - WARN：警告信息，如参数错误、配置异常等
   - ERROR：错误信息，如系统异常、数据库连接失败等

2. **日志内容规范**：
   - 日志内容要清晰明了，包含必要的上下文信息
   - 避免记录敏感信息，如密码、token 等
   - 对于异常信息，要同时记录异常消息和堆栈跟踪

3. **性能考虑**：
   - 避免在循环中记录大量日志
   - 对于复杂的日志内容，先检查日志级别再记录
   - 生产环境关闭 DEBUG 级别日志

4. **日志格式统一**：
   - 使用 LogUtils 工具类，确保所有模块的日志格式一致
   - 遵循项目的日志规范

## 6. 常见问题

### 6.1 日志不显示

- 检查日志级别配置是否正确
- 检查是否导入了正确的 LogUtils 类
- 检查 common-module 是否正确依赖

### 6.2 打包后日志过多

- 确保生产环境配置中关闭了 DEBUG 级别日志
- 使用正确的 profile 进行打包

### 6.3 日志性能问题

- 生产环境关闭 DEBUG 级别日志
- 避免在高频调用的方法中记录大量日志
- 对于复杂的日志内容，使用条件判断

## 7. 总结

LogUtils 工具类提供了简单易用的日志记录方法，通过合理配置日志级别，可以在开发环境获得详细的调试信息，在生产环境保持日志的简洁性和性能。

使用 LogUtils 可以统一各模块的日志记录方式，提高代码的可维护性和可读性。