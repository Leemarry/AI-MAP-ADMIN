# AI Service Context-Path 修复计划

## 问题分析
- ai-service 配置了 `server.servlet.context-path: /ai`
- 但测试时请求路径变成了 `http://localhost:7799/sql/generate`（缺少 /ai）
- file-service 同样配置了 context-path，但没有这个问题

## 可能原因
1. **IDE HTTP Client 自动生成的测试文件没有识别 context-path**
2. 需要手动在 .http 文件中添加 baseURL 或前缀

## 解决方案

### 方案 1：为 ai-service 创建手动 HTTP 测试文件
在 `ai-service/src/test/resources/` 或项目根目录创建 `test-ai.http` 文件，内容如下：

```http
### AI Service 测试
@baseUrl = http://localhost:7799/ai

### 测试 SQL 生成接口
POST {{baseUrl}}/sql/generate
Content-Type: application/json

{
  "userDescription": "创建一个用户表"
}

### 测试 Agent MCP 接口
GET {{baseUrl}}/agent/mcp?message=你好
```

### 方案 2：检查并修复 IDE 生成的文件
如果找到了 `generated-requests.http`，需要：
1. 在文件顶部添加 `@baseUrl = http://localhost:7799/ai`
2. 将所有请求路径从 `/sql/generate` 改为 `{{baseUrl}}/sql/generate`
3. 或将所有请求路径从 `/sql/generate` 改为 `/ai/sql/generate`

## 验证步骤
1. 确认 ai-service 和 file-service 的配置对比
2. 找到并检查 generated-requests.http 文件
3. 修复测试文件
4. 验证测试请求是否正常工作

## 注意事项
- ai-service 的后端代码本身配置是正确的
- 问题只存在于测试文件中
- 实际通过网关访问时（通过 /ai/** 路径）应该正常工作