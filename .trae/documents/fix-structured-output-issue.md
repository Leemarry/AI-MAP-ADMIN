# 修复结构化输出问题计划

## 问题分析

根据用户反馈和参考示例，发现以下问题：

### 当前问题
1. **outputType 和 outputSchema 冲突**：同时使用可能导致 JSON 解析失败
2. **AI 返回正确结构但解析报错**：说明 JSON 解析环节有问题

### 参考示例分析
SAA-Agent12-Multi01 中虽然同时使用了 `outputType` 和 `outputSchema`，但它的 schema 是手写的，可能与 `outputType` 的自动生成产生冲突。

## 解决方案

根据 Spring AI Alibaba 官方文档（https://java2ai.com/docs/frameworks/agent-framework/tutorials/structured-output）：

**推荐做法**：只使用 `outputType`，让系统自动使用 `BeanOutputConverter` 生成 JSON schema，既保证类型安全，又避免冲突。

## 修复步骤

### 1. 修改 AgentConfig.java
- 移除 `tableCheckAgent` 中的 `outputSchema` 配置，只保留 `outputType`
- 移除 `sqlGenerateAgent` 中的 `outputSchema` 配置，只保留 `outputType`

### 2. 验证 TableAgentCheckResult 和 TableAgentGenerateResult
- 确保字段使用 `@JsonProperty` 与 JSON key 对应
- 确保字段类型与 schema 期望一致

### 3. 测试验证
- 测试信息不足场景（canCreate=false）
- 测试信息充足场景（canCreate=true）
- 验证 JSON 解析成功

## 关键代码修改

```java
// tableCheckAgent - 移除 outputSchema
return ReactAgent.builder()
    .name("table_check_agent")
    .model(chatModel)
    .outputType(TableAgentCheckResult.class)  // 只保留 outputType
    .outputKey("check_result")
    .instruction(...)
    .saver(redisSaver)
    .includeContents(true)
    .returnReasoningContents(false)
    .build();

// sqlGenerateAgent - 移除 outputSchema
return ReactAgent.builder()
    .name("sql_generate_agent")
    .model(chatModel)
    .outputType(TableAgentGenerateResult.class)  // 只保留 outputType
    .outputKey("generate_result")
    .instruction(...)
    .saver(redisSaver)
    .includeContents(false)
    .returnReasoningContents(true)
    .build();
```
