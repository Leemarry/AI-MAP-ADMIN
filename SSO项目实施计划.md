# 单点登录（SSO）项目实施计划

## 一、项目概述

### 1.1 项目背景

基于现有多页面应用（index、admin、about、mapbox），实现单点登录功能，确保：

- **index和about页面**：无需登录，直接访问
- **admin和mapbox页面**：需要认证登录，通过统一SSO登录中心

### 1.2 项目范围

- 前端：multiple-page-admin（多页面应用）、sso-web（统一登录中心）
- 后端：Spring Cloud微服务架构（auth-service、sys-service、gateway-service等）

***

## 二、架构设计

### 2.1 整体架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        用户浏览器                                   │
└────────────────────────┬────────────────────────────────────────┘
                         │
         ┌───────────────┴───────────────┐
         │                               │
         ▼                               ▼
┌──────────────────┐          ┌──────────────────┐
│  业务系统前端     │          │  统一登录中心     │
│  (admin/mapbox)  │          │    (sso-web)     │
└────────┬─────────┘          └────────┬─────────┘
         │                               │
         └───────────────┬───────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Spring Cloud Gateway                        │
│                      (端口: 9900)                              │
└───────────────────────────┬─────────────────────────────────┘
         ┌──────────────────┼──────────────────┐
         ▼                  ▼                  ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   auth-service  │ │   sys-service   │ │  file-service   │
│   (SSO认证)     │ │   (业务服务)     │ │   (文件服务)     │
└─────────────────┘ └─────────────────┘ └─────────────────┘
         │
         ▼
┌─────────────────┐
│     Redis       │
│  (ticket缓存)    │
└─────────────────┘
```

### 2.2 SSO核心流程
1. 用户访问admin/mapbox页面，检测无token且无ticket
2. 跳转到sso-web登录页（携带redirect参数）
3. 用户在sso-web输入账号密码，调用auth-service登录
4. auth-service生成ticket，存入Redis（一次性、5分钟过期）
5. sso-web携带ticket跳回原业务系统
6. 业务系统前端拿ticket直接通过网关调用auth-service的verifyTicket接口
7. auth-service校验ticket成功后，直接返回token给前端
8. 前端保存token，完成登录

***

## 三、实施步骤

### 阶段一：后端改造（优先完成）

#### 3.1 完善 auth-service（SSO认证服务）

**文件位置**: `sys-backend/auth-service/`

**需要新增/修改的文件**:

1. `dto/TicketRequest.java` - ticket校验请求DTO
2. `vo/TicketResponse.java` - ticket响应VO
3. `controller/AuthController.java` - 新增SSO接口
4. `service/AuthService.java` - 新增ticket方法
5. `service/impl/AuthServiceImpl.java` - 实现ticket逻辑

**新增接口**:

| 接口地址                     | 方法   | 功能              |
| ------------------------ | ---- | --------------- |
| `/sso/auth/login`        | POST | 账号密码登录，生成ticket |
| `/sso/auth/verifyTicket` | POST | 校验ticket有效性     |
| `/sso/auth/logout`       | POST | 统一登出            |

**Redis Key设计**:

- `sso:ticket:{ticket}` → 存储userId和username，过期时间5分钟

#### 3.2 完善业务服务（以sys-service为例）

**文件位置**: `sys-backend/sys-service/`

**需要新增/修改的文件**:

1. `controller/SsoController.java` - ticket换token接口
2. `feignClient/AuthFeignClient.java` - 调用auth-service的Feign客户端

**新增接口**:

| 接口地址                   | 方法   | 功能                    |
| ---------------------- | ---- | --------------------- |
| `/sso/login-by-ticket` | POST | 接收ticket，校验并生成本地token |

#### 3.3 配置 Gateway 路由

**文件位置**: `sys-backend/gateway-service/src/main/resources/gateway-service-dev.yml`

**新增路由配置**:

```yaml
- id: sso-auth-route
  uri: lb://auth-service
  predicates:
    - Path=/sso/auth/**
```

***

### 阶段二：前端改造

#### 3.4 创建通用SSO工具类

**文件位置**: `multiple-page-admin/utils/sso.js`

**功能**:

- `createSSOGuard(config)` - 创建SSO路由守卫
- 支持配置：ssoLoginUrl、appLoginUrl、tokenKey

#### 3.5 完善 sso-web 登录页

**文件位置**: `sso-web/src/views/LoginView.vue`

**修改内容**:

1. 从URL解析redirect参数
2. 登录成功后获取ticket而不是token
3. 携带ticket跳回原系统

#### 3.6 配置各页面路由守卫

| 页面     | 是否需要SSO | 文件位置                                |
| ------ | ------- | ----------------------------------- |
| index  | 否       | 无需配置                                |
| about  | 否       | 无需配置                                |
| admin  | 是       | `pages/admin/router/permission.js`  |
| mapbox | 是       | `pages/mapbox/router/permission.js` |

***

## 四、详细任务清单

| 序号 | 任务描述                                     | 负责人 | 预计工时 | 状态  |
| -- | ---------------------------------------- | --- | ---- | --- |
| 1  | 后端：创建TicketRequest和TicketResponse DTO/VO | -   | 0.5h | 待开始 |
| 2  | 后端：在AuthService添加ticket生成和校验方法           | -   | 1h   | 待开始 |
| 3  | 后端：在AuthController添加SSO相关接口              | -   | 0.5h | 待开始 |
| 4  | 后端：在sys-service添加login-by-ticket接口       | -   | 1h   | 待开始 |
| 5  | 后端：配置Gateway路由支持SSO                      | -   | 0.5h | 待开始 |
| 6  | 前端：创建通用SSO工具类sso.js                      | -   | 1h   | 待开始 |
| 7  | 前端：完善sso-web的LoginView\.vue              | -   | 1h   | 待开始 |
| 8  | 前端：配置admin路由守卫                           | -   | 0.5h | 待开始 |
| 9  | 前端：配置mapbox路由守卫                          | -   | 0.5h | 待开始 |
| 10 | 测试完整SSO流程                                | -   | 1h   | 待开始 |

***

## 五、配置项清单

### 5.1 后端配置

| 配置项                   | 说明             | 示例值       |
| --------------------- | -------------- | --------- |
| spring.redis.host     | Redis地址        | localhost |
| spring.redis.port     | Redis端口        | 6379      |
| spring.redis.password | Redis密码        | 123456    |
| ticket.expire.minutes | ticket过期时间（分钟） | 5         |

### 5.2 前端配置

| 配置项         | 说明           | 示例值                             |
| ----------- | ------------ | ------------------------------- |
| ssoLoginUrl | 统一登录中心地址     | <http://localhost:8025/#/login> |
| appLoginUrl | 本系统换token接口  | /api/sso/login-by-ticket        |
| tokenKey    | 本地token存储key | TOKEN                           |

***

## 六、安全性要求

1. **ticket特性**：
   - 一次性使用：校验后立即从Redis删除
   - 短时效：过期时间设置为5分钟
2. **参数编码**：
   - redirect参数必须使用encodeURIComponent编码
3. **跨域处理**：
   - Gateway已配置CORS，允许所有域名
4. **日志记录**：
   - 记录所有ticket生成、校验、登录成功/失败日志

***

## 七、测试用例

| 用例编号  | 测试场景             | 预期结果                  |
| ----- | ---------------- | --------------------- |
| TC001 | 首次访问admin页面      | 自动跳转到sso-web登录页       |
| TC002 | 正确账号密码登录         | 返回ticket，跳回admin，完成登录 |
| TC003 | 错误账号密码登录         | 提示错误，停留在登录页           |
| TC004 | ticket重复使用       | 校验失败，重新登录             |
| TC005 | ticket过期（超过5分钟）  | 校验失败，重新登录             |
| TC006 | 登录admin后访问mapbox | 无需重新登录，直接进入           |
| TC007 | 访问index和about页面  | 直接访问，无需登录             |
| TC008 | 统一登出             | 清除所有token，需要重新登录      |

***

## 八、风险与应对

| 风险          | 影响 | 概率 | 应对措施             |
| ----------- | -- | -- | ---------------- |
| Redis服务不可用  | 高  | 低  | 增加Redis高可用配置     |
| 跨域问题        | 中  | 中  | Gateway层统一处理CORS |
| ticket被窃取   | 高  | 低  | 短时效+一次性使用        |
| 各系统token不一致 | 中  | 低  | 统一token生成规范      |

***

## 九、验收标准

1. ✅ admin和mapbox页面未登录时自动跳转到统一登录页
2. ✅ 登录成功后能自动跳回原系统并完成登录
3. ✅ 一个系统登录后，其他系统无需重复登录
4. ✅ ticket只能使用一次，使用后立即失效
5. ✅ ticket超过5分钟自动失效
6. ✅ index和about页面不受SSO影响，可直接访问
7. ✅ 统一登出功能正常工作

***

**文档版本**: v1.1
**最后更新**: 2026-04-03
**创建人**: AI Assistant
**更新说明**: 移除业务服务改造部分，所有接口直接通过网关调用
