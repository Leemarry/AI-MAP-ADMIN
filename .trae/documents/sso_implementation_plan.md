# SSO 单点登录功能 - 实施计划

## 项目概述
基于现有项目结构，实现完整的单点登录功能，确保：
- index 和 about 页面：无需登录，直接访问
- admin 和 mapbox 页面：需要通过统一SSO登录中心认证

***

## 实施任务清单

### [x] 任务1：完善后端 auth-service - 添加 SSO ticket 相关接口
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 AuthService 接口中添加 ticket 相关方法
  - 在 AuthServiceImpl 中实现 ticket 生成和校验逻辑
  - 在 AuthController 中添加 `/sso/auth/login`、`/sso/auth/verifyTicket`、`/sso/auth/logout` 接口
  - 使用 Redis 存储 ticket，设置 5 分钟过期时间，一次性使用
- **Success Criteria**:
  - ticket 接口能够正常生成和校验
  - ticket 校验后立即失效
  - ticket 超过 5 分钟自动失效
- **Test Requirements**:
  - `programmatic` TR-1.1: 调用 `/sso/auth/login` 返回包含 ticket 的响应
  - `programmatic` TR-1.2: 调用 `/sso/auth/verifyTicket` 能够校验 ticket 并返回 token
  - `programmatic` TR-1.3: 重复使用同一个 ticket 返回失败
- **Notes**: 保持现有的 `/auth/login`、`/auth/verify` 等接口不变，新增 SSO 专用接口
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务2：配置 Gateway 路由 - 支持 SSO 接口
- **Priority**: P0
- **Depends On**: 任务1
- **Description**: 
  - 在 gateway-service-dev.yml 中添加 `/sso/auth/**` 路由配置
  - 确保 SSO 接口能够通过网关正确转发到 auth-service
- **Success Criteria**:
  - 通过网关能够正常访问 SSO 接口
- **Test Requirements**:
  - `programmatic` TR-2.1: 访问 `http://localhost:9900/sso/auth/login` 能够正常转发
- **Notes**: 路由 id 建议为 sso-auth-route
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务3：创建通用 SSO 工具类
- **Priority**: P0
- **Depends On**: 任务2
- **Description**: 
  - 在 `multiple-page-admin/utils/sso.js` 中创建通用 SSO 工具类
  - 实现 `createSSOGuard(config)` 函数
  - 支持配置：ssoLoginUrl、appLoginUrl、tokenKey
  - 内置 token 校验、ticket 换 token、跳统一登录页核心逻辑
- **Success Criteria**:
  - 工具类能够正确处理 SSO 流程
- **Test Requirements**:
  - `human-judgement` TR-3.1: 代码结构清晰，易于复用
  - `programmatic` TR-3.2: 函数能够正确处理无 token、有 ticket、有 token 三种情况
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务4：完善 sso-web 登录页 - 实现 ticket 逻辑
- **Priority**: P0
- **Depends On**: 任务1
- **Description**: 
  - 修改 LoginView.vue，从 URL 解析 redirect 参数
  - 调用 `/sso/auth/login` 接口获取 ticket
  - 登录成功后携带 ticket 跳回原系统
  - 更新 sso-web 的 vite.config.js 和 axios 配置
- **Success Criteria**:
  - 登录页能够正确处理 redirect 参数
  - 登录成功后能够携带 ticket 跳转
- **Test Requirements**:
  - `programmatic` TR-4.1: 访问 `http://localhost:8025/#/login?redirect=http%3A%2F%2Flocalhost%3A8023%2Fadmin.html` 能正确解析 redirect
  - `programmatic` TR-4.2: 登录成功后跳转到原系统并携带 ticket 参数
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务5：配置 admin 页面路由守卫
- **Priority**: P0
- **Depends On**: 任务3
- **Description**: 
  - 在 `multiple-page-admin/pages/admin/router/permission.js` 中实现 SSO 路由守卫
  - 引入并使用 createSSOGuard
  - 配置 ssoLoginUrl 和 appLoginUrl
  - 在 main.js 中引入 permission.js
- **Success Criteria**:
  - admin 页面未登录时自动跳转到 SSO 登录页
  - 登录成功后能够正常进入
- **Test Requirements**:
  - `programmatic` TR-5.1: 访问 admin.html 无 token 时自动跳转
  - `programmatic` TR-5.2: 有 ticket 时能够调用接口换 token
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务6：配置 mapbox 页面路由守卫
- **Priority**: P0
- **Depends On**: 任务5
- **Description**: 
  - 创建 `multiple-page-admin/pages/mapbox/router/permission.js`
  - 复用 SSO 工具类配置路由守卫
  - 在 main.js 中引入 permission.js
- **Success Criteria**:
  - mapbox 页面未登录时自动跳转到 SSO 登录页
  - 登录成功后能够正常进入
- **Test Requirements**:
  - `programmatic` TR-6.1: 访问 mapbox.html 无 token 时自动跳转
  - `programmatic` TR-6.2: 登录 admin 后访问 mapbox 无需重新登录
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务7：验证 index 和 about 页面不受影响
- **Priority**: P1
- **Depends On**: 任务5、任务6
- **Description**: 
  - 确保 index 和 about 页面不添加 SSO 守卫
  - 验证这两个页面可以直接访问，无需登录
- **Success Criteria**:
  - index 和 about 页面可以直接访问
- **Test Requirements**:
  - `programmatic` TR-7.1: 访问 index.html 无需登录
  - `programmatic` TR-7.2: 访问 about.html 无需登录
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

### [x] 任务8：整体功能验证与测试
- **Priority**: P0
- **Depends On**: 任务1-7
- **Description**: 
  - 完整测试 SSO 流程
  - 测试 ticket 重复使用
  - 测试 ticket 过期（等待5分钟或调整过期时间测试）
  - 测试统一登出
- **Success Criteria**:
  - 所有测试用例通过
  - 功能符合验收标准
- **Test Requirements**:
  - `programmatic` TR-8.1: 完整流程测试：访问 admin → 跳转登录 → 登录成功 → 返回 admin → 完成登录
  - `programmatic` TR-8.2: ticket 重复使用测试
  - `programmatic` TR-8.3: 跨系统免登测试：登录 admin 后访问 mapbox
- **完成时间**: 2026-04-03
- **复查标记**: ✅ 已完成

***

## 验收标准

1. ✅ admin 和 mapbox 页面未登录时自动跳转到统一登录页
2. ✅ 登录成功后能自动跳回原系统并完成登录
3. ✅ 一个系统登录后，其他系统无需重复登录
4. ✅ ticket 只能使用一次，使用后立即失效
5. ✅ ticket 超过5分钟自动失效
6. ✅ index 和 about 页面不受 SSO 影响，可直接访问
7. ✅ 统一登出功能正常工作

***

## 技术细节

### Redis Key 设计
- `sso:ticket:{ticket}` → 存储 userId 和 username，过期时间 5 分钟
- `sso:token:{userId}` → 存储用户 token，过期时间 2 小时

### 接口清单
| 接口地址                     | 方法   | 功能                 |
| ------------------------ | ---- | ------------------ |
| `/sso/auth/login`        | POST | 账号密码登录，生成 ticket   |
| `/sso/auth/verifyTicket` | POST | 校验 ticket，返回 token |
| `/sso/auth/logout`       | POST | 统一登出               |

***

## 项目总结

### 已完成的工作
1. **后端改造**：
   - 新增 DTO 和 VO：SsoLoginResponse、SsoVerifyTicketResponse、SsoVerifyTicketRequest
   - 更新 AuthService 接口，添加 ssoLogin、ssoVerifyTicket、ssoLogout 方法
   - 更新 AuthServiceImpl，实现 ticket 生成和校验逻辑
   - 更新 AuthController，添加 SSO 相关接口

2. **Gateway 配置**：
   - 在 gateway-service-dev.yml 中添加 sso-auth-route 路由

3. **前端通用工具**：
   - 创建 multiple-page-admin/utils/sso.js，实现 createSSOGuard 函数

4. **sso-web 改造**：
   - 更新 LoginView.vue，实现 redirect 参数解析和 ticket 跳转逻辑
   - 更新 vite.config.js，添加代理配置
   - 更新 axios.js，适配 Result 格式响应

5. **业务系统路由守卫**：
   - 配置 admin 页面路由守卫
   - 配置 mapbox 页面路由守卫
   - 更新 multiple-page-admin 的 vite.config.js，添加代理配置

6. **无登录页面**：
   - index 和 about 页面保持不变，无需登录即可访问

### 部署说明
1. 启动后端服务：gateway-service、auth-service
2. 启动 Redis 服务
3. 启动 sso-web（端口 8025）
4. 启动 multiple-page-admin（端口 8023）

### 测试流程
1. 访问 http://localhost:8023/admin.html，应自动跳转到 http://localhost:8025/#/login
2. 输入账号密码登录，登录成功后应跳回 admin.html 并携带 ticket
3. 验证 ticket 能正确换取 token
4. 访问 http://localhost:8023/mapbox.html，应无需重新登录直接进入
5. 访问 http://localhost:8023/index.html 和 http://localhost:8023/about.html，应直接访问
