# 单点登录（SSO）开发需求文档

## 文档说明

本文档基于指定链接的聊天内容整理，为AI开发**Vue3 + Vite前端 + Spring Cloud后端**架构的单点登录（SSO）功能提供完整、可落地的需求依据、技术方案、核心代码及实施要求，所有开发需贴合本文档的架构设计、流程逻辑和代码规范。

## 一、开发背景与需求目标

### 1. 开发背景

现有多个独立业务系统（admin后台,imapbox后台、ai-mab-web-待开发等），各系统需单独登录，用户体验差，需实现**一处登录、多系统免登**的单点登录能力。

### 2. 需求目标

搭建统一登录中心（SSO），实现所有业务系统跳转到统一登录页完成登录，登录成功后各系统自动完成身份校验并登录，无需重复输入账号密码；同时保证登录安全性，支持统一登出。

## 二、整体技术架构

采用**前后端分离**架构，核心由**独立统一登录系统（sso-web）** + **各业务前端系统** + **Spring Cloud微服务后端（含SSO认证服务、业务服务、网关）** 组成。

### 核心架构逻辑

1. 所有业务系统无独立登录页，未登录时自动跳转到统一登录中心；

2. 统一登录中心验证账号密码后生成**一次性、短时效**的全局凭证ticket；

3. 浏览器携带ticket跳回原业务系统，业务系统前端拿ticket调用后端接口；

4. 业务后端向SSO认证服务校验ticket，校验通过后生成本系统本地token；

5. 业务前端保存本地token，完成登录，后续访问直接使用本地token鉴权。

## 三、前端开发要求（Vue3 + Vite）

所有前端开发需遵循Vue3组合式API规范，基于Vite构建，核心实现**通用SSO工具类**、**路由守卫**、**统一登录页**三大模块，且各业务前端系统需复用通用SSO逻辑。

### 1. 通用SSO工具类（所有Vue3项目通用）

**文件路径**：`/utils/sso.js` `（所有 Vue3 项目通用）

```
import axios from 'axios'

export function createSSOGuard(config = {}) {
  const {
    ssoLoginUrl,
    appLoginUrl = '/sso/antu/login-by-ticket',
    tokenKey = 'TOKEN'
  } = config

  return async (to, from, next) => {
    const token = localStorage.getItem(tokenKey)

    // 1. 已经有 token → 直接过
    if (token) {
      return next()
    }

    // 2. 看地址栏有没有 ticket
    const ticket = to.query.ticket
    if (ticket) {
      try {
        // 拿 ticket 换当前系统 token
        const { data } = await axios.post(appLoginUrl, { ticket })
        localStorage.setItem(tokenKey, data.token)
        // 去掉 ticket 参数，跳转
        return next({ path: to.path, query: {} })
      } catch (e) {
        console.error('ticket 登录失败', e)
      }
    }

    // 3. 跳统一登录
    const redirect = encodeURIComponent(location.href)
    location.href = `${ssoLoginUrl}?redirect=${redirect}`
  }
}
```



每个项目的 `/permission.js`

```
import router from './router'
import { createSSOGuard } from '@/utils/sso'

const ssoGuard = createSSOGuard({
  ssoLoginUrl: 'http://sso.xxx.com/login',
  appLoginUrl: '/api/sso/login-by-ticket'
})

router.beforeEach(ssoGuard)
```



**开发要求**：封装可复用的SSO守卫创建方法`createSSOGuard`，支持自定义配置参数，内置**token校验**、**ticket换token**、**跳统一登录页**核心逻辑，基于axios实现接口请求，包含异常捕获。

**核心功能点**：

- 从localStorage获取本地token，存在则直接放行；

- 从路由参数中获取ticket，存在则调用换token接口，成功后保存token并清除路由中的ticket参数；

- 无token无ticket时，拼接当前系统地址为redirect参数，跳转到统一登录页。

### 2. 各业务前端路由守卫（permission.js）

**开发要求**：每个业务前端系统需单独配置，仅需引入通用SSO工具类，3行代码实现路由守卫，无需重复编写核心逻辑；支持自定义统一登录地址、本系统换token接口、token存储的key值。

**核心配置点**：

- 引入`createSSOGuard`工具方法；

- 配置统一登录中心地址`ssoLoginUrl`、本系统换token接口`appLoginUrl`；

- 将SSO守卫挂载到Vue Router的`beforeEach`钩子。

### 3. 统一登录页（独立SSO前端项目：sso-web）

**文件路径**：`/src/views/Login.vue`

**开发要求**：实现简易、通用的登录表单，支持账号/密码输入、登录按钮点击，内置**redirect参数解析**、**登录接口调用**、**携带ticket跳回原系统**逻辑。

**核心功能点**：

- 从地址栏URL中解析redirect参数（原业务系统地址），无则默认跳转到根路径；

- 账号密码提交后，调用SSO后端登录接口，获取全局ticket；

- 拼接ticket为路由参数，跳转到解析后的redirect地址。

### 4. 前端通用依赖

需统一引入`axios`（接口请求）、`vue-router`（路由守卫），确保各项目版本兼容，localStorage用于持久化存储本地token。

## 四、后端开发要求（Spring Cloud）

后端基于Spring Cloud微服务架构开发，核心包含**auth-service认证服务**、**各业务服务**、**Spring Cloud Gateway网关**三大模块，需实现指定接口并完成网关路由配置，所有接口返回规范的JSON格式数据（含code、data、msg）实体Result。

### 1. auth-service认证服务（核心微服务）

**核心职责**：处理登录逻辑、生成全局ticket、校验ticket有效性、处理统一登出，是所有系统的统一身份认证中心，所有业务系统均信任该服务的校验结果。

**必须实现2个核心接口**：

|接口地址|请求方式|接口功能|入参|出参（成功）|备注|
|---|---|---|---|---|---|
|`/sso/auth/login`|POST|账号密码登录，生成ticket|{username: 字符串, password: 字符串}|{code:200, data:{ticket: 字符串 }, msg:"登录成功"}|ticket为**一次性、短时效（几分钟）** 随机字符串，生成后需存入缓存（如Redis）并设置过期时间|
|`/sso/auth/verifyTicket`|POST|校验ticket有效性|{ticket: 字符串}|{code:200, data:{userId: 字符串, username: 字符串}, msg:"校验通过"}|校验通过后立即将ticket标记为作废，防止重复使用|
|**额外接口**：`/sso/auth/logout`（POST），实现统一登出，清除缓存中的ticket及各业务系统的关联token。||||||
### 2. 各业务服务

**核心职责**：不处理任何登录逻辑，仅对接本系统前端，完成**ticket换本地token**的逻辑，基于SSO认证服务的校验结果生成本地token。

**必须实现1个接口**：

|接口地址|请求方式|接口功能|入参|出参（成功）|备注|
|---|---|---|---|---|---|
|`/sso/auth/login-by-ticket`|POST|接收前端ticket，校验并生成本地token|{ticket: 字符串}|{code:200, data:{token: 字符串}, msg:"登录成功"}|接口内部需调用SSO认证服务的`/sso/auth/verifyTicket`接口，校验通过后生成符合本系统鉴权规则的本地token，返回给前端|
### 3. Spring Cloud Gateway网关

**核心职责**：实现微服务路由转发，统一管理所有接口请求，将SSO相关请求转发到SSO认证服务，业务相关请求转发到对应业务服务。

**配置要求**：采用yaml配置，配置路由id、转发目标uri（基于服务发现lb://）、路径匹配规则Path；

**核心路由配置**：

- SSO认证服务路由：匹配`/api/sso/**`路径，转发到`sso-server`；

- 各业务服务路由：如反诈平台匹配`/api/warn/**`，转发到`warn-server`（按实际业务服务命名）。

### 4. 后端核心规范

1. ticket需存储在Redis中，设置**过期时间（几分钟）** + **一次性使用**（校验后立即删除/标记）；

2. 本地token需符合各业务系统原有鉴权规范，可采用JWT等方式生成；

3. 所有微服务需注册到服务注册中心（如Nacos/Eureka），网关通过服务名实现负载均衡；

4. 接口异常时返回统一格式（如code:500, msg:"校验失败/登录失败"），便于前端捕获处理。

## 五、核心业务流程开发要求

需严格按照以下**8步核心流程**开发，确保各模块衔接无问题，流程闭环：

1. 用户打开某业务系统（如反诈平台），前端路由守卫检测到localStorage无本地token，且路由无ticket参数；

2. 前端拼接当前系统地址为redirect参数（encodeURIComponent编码），跳转到统一登录中心地址：`http://sso.xxx.com/login?redirect=编码后的业务地址`；

3. 用户在统一登录页输入账号密码，点击登录，前端调用SSO认证服务的`/api/sso/login`接口；

4. SSO认证服务校验账号密码成功，生成一次性、短时效的ticket，存入Redis并返回给前端；

5. 统一登录页前端携带ticket跳回原业务系统：`原业务地址?ticket=xxx`；

6. 业务系统前端路由守卫检测到路由有ticket参数，调用本系统的`/api/sso/login-by-ticket`接口，传入ticket；

7. 业务系统后端接收到ticket后，调用SSO认证服务的`/api/sso/verifyTicket`接口校验，校验通过后生成本地token，返回给前端；

8. 业务系统前端将本地token存入localStorage，清除路由中的ticket参数，跳转到目标页面，完成登录。

## 六、安全性开发要求

所有开发需严格遵循以下安全规则，确保单点登录功能的安全性，符合企业级应用标准：

1. **ticket特性**：必须为**一次性使用**（校验后立即作废）、**短时效**（缓存过期时间设置为几分钟），防止被窃取后滥用；

2. **参数编码**：redirect参数必须通过`encodeURIComponent`编码，防止URL注入攻击；

3. **跨域处理**：后端需配置跨域允许（CORS），允许统一登录中心和各业务系统的跨域请求，网关层统一处理跨域更优；

4. **接口鉴权**：SSO认证服务的接口需做基础防刷处理，防止暴力请求；

5. **token存储**：前端本地token存储在localStorage，后端可根据需求配置token过期时间，支持刷新机制；

6. **统一登出**：实现全局统一登出接口，登出时清除SSO的ticket缓存及各业务系统的本地token缓存。

## 七、代码开发规范

1. **前端**：

    - 变量/方法命名采用小驼峰式，如`ssoLoginUrl`、`createSSOGuard`；

    - 接口请求统一使用axios，封装请求拦截器/响应拦截器，处理统一的异常和请求头；

    - 统一登录页的表单做基础的非空校验，提升用户体验；

2. **后端**：

    - 接口入参做合法性校验（如ticket非空、账号密码非空）；

    - 采用RESTful接口规范，请求方式与路径严格匹配本文档要求；

    - 缓存操作（Redis）封装成工具类，统一处理缓存的增删改查及过期时间；

    - 所有服务的日志需打印关键节点（如登录成功、ticket校验、token生成），便于问题排查。

## 八、交付物要求

1. **前端交付物**：

    - 独立统一登录系统（sso-web）的完整Vue3 + Vite项目代码（含登录页、接口请求、跳转逻辑）；

    - 通用SSO工具类`/utils/sso.js`代码；

    - 业务前端系统的路由守卫`permission.js`示例代码；

    - 前端开发说明文档（含依赖安装、配置修改步骤）；

2. **后端交付物**：

    - SSO认证服务的完整Spring Cloud代码（含登录、校验ticket、登出接口，Redis配置）；

    - 业务服务的ticket换token接口示例代码；

    - Spring Cloud Gateway的yaml路由配置文件；

    - 后端微服务配置说明（服务注册、Redis、跨域、网关配置）；

3. **整体交付物**：

    - 单点登录功能部署文档（含前后端部署步骤、配置项修改、测试流程）；

    - 功能测试用例（含正常登录、ticket重复使用、过期ticket、统一登出等场景）。

我可以基于这份文档，帮你生成**前端全量可运行代码**（含SSO工具类、登录页、路由守卫）和**后端核心接口代码**（SSO认证服务、业务服务、网关配置），直接复制即可部署测试，需要吗？