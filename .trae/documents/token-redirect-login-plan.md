# Token过期重定向登录页 - 修复计划

## 问题分析

1. **网关 AuthFilter.java** - Token无效或过期时返回401状态码和JSON响应，但没有返回重定向URL
2. **前端 userAxios.js** - 401处理的代码被注释掉了
3. **配置已存在** - application.yml 中已配置 `redirecturl: http://localhost:8025/#/login`

## 修复方案

### 1. 修改 AuthFilter.java（网关）

**文件**: `E:\Amireux\Music\LearningProject\SandboxLearn\MPA\sys-backend\gateway-service\src\main\java\org\example\config\AuthFilter.java`

**修改点**:
- 注入配置中的 `redirecturl`
- 在 `unauthorized` 方法中，除了返回401和JSON外，还要添加一个自定义响应头 `X-Redirect-Url`
- 这样前端可以读取这个响应头获取重定向URL

### 2. 修改 userAxios.js（前端）

**文件**: `E:\Amireux\Music\LearningProject\SandboxLearn\MPA\multiple-page-admin\services\userAxios.js`

**修改点**:
- 取消注释401处理代码
- 读取响应头中的 `X-Redirect-Url`
- 如果有重定向URL，则跳转并清除token
- 如果没有，则使用默认的 `/login` 路径

### 3. 其他 axios 文件（可选）

如果 `sysAxios.js` 和 `aiAxios.js` 也会遇到401问题，也需要添加相同的处理逻辑。

## 实施步骤

### Step 1: 修改 AuthFilter.java
1. 添加 `@Value` 注入 `redirecturl`
2. 在 `unauthorized` 方法中添加 `response.getHeaders().add("X-Redirect-Url", redirectUrl);`

### Step 2: 修改 userAxios.js
1. 取消401处理代码注释
2. 添加读取 `X-Redirect-Url` 响应头的逻辑
3. 使用响应头中的URL进行重定向

### Step 3: 修改 sysAxios.js 和 aiAxios.js（如果需要）
1. 添加相同的401处理逻辑

## 预期效果

1. 当后端返回401时，前端会自动清除token
2. 前端会自动跳转到配置的登录页面
3. 用户登录后可以继续使用系统
