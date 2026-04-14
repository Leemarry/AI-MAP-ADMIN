# 地图对话系统 - 文件上传 AI 辅助功能规格

## Why
当前文件上传功能只做简单解析，没有智能的数据校验和格式转换能力。用户上传非标准 GeoJSON 数据时无法自动修复，影响使用体验。

## What Changes
- 前端新增文件数据预览和确认交互
- 后端新增 GeoJSON 校验和处理智能体
- 新增文件数据处理接口 `/map/geojson/process`

## Impact
- Affected specs: map-chat-ai-integration（扩展地图对话能力）
- Affected code:
  - `ChatPanel.vue` - 前端上传交互
  - `MapController.java` - 新增接口
  - `MapAgentConfig.java` - 新增智能体

## ADDED Requirements

### Requirement: 文件数据预览
系统 SHALL 提供文件数据预览功能，在上传后显示数据概要信息

#### Scenario: 有效 GeoJSON 数据上传
- **WHEN** 用户上传 .json/.geojson 文件
- **THEN** 解析数据并显示要素数量、类型等信息，询问用户是否要上图

#### Scenario: 无效数据上传
- **WHEN** 用户上传格式错误的 JSON 文件
- **THEN** 提示"数据异常，是否进行数据纠正？"

### Requirement: GeoJSON 数据处理接口
系统 SHALL 提供后端接口，用于校验和处理伪 GeoJSON 数据

#### Scenario: 伪 GeoJSON 字符串转换
- **WHEN** 前端发送 `{ "data": "伪 GeoJSON 字符串" }` 到 `/map/geojson/process`
- **THEN** 返回标准化 GeoJSON FeatureCollection 或错误信息

### Requirement: 数据校验智能体
系统 SHALL 提供数据校验智能体，用于判断 GeoJSON 数据是否有意义

#### Scenario: 有意义数据
- **WHEN** 智能体分析 GeoJSON 数据
- **THEN** 返回 `{ "valid": true, "message": "数据有效" }`

#### Scenario: 无意义数据
- **WHEN** 智能体分析无效或无意义的 GeoJSON 数据
- **THEN** 返回 `{ "valid": false, "message": "数据无意义，原因..." }`

## MODIFIED Requirements

### Requirement: 文件上传交互
原有的 `handleFileUpload` 函数需要增强交互逻辑

#### Scenario: 数据可上图
- **WHEN** 用户上传有效 GeoJSON 数据
- **THEN** 弹出确认对话框，用户选择"确认"则执行 `emit('mapActions', actions)`，选择"取消"则关闭对话框

#### Scenario: 数据需纠正
- **WHEN** 用户上传无效数据
- **THEN** 弹出确认对话框，用户选择"确认"则发送到后端处理，选择"取消"则关闭对话框

## 接口设计

### POST /ai/map/geojson/process

**请求体：**
```json
{
  "data": "用户上传的原始数据字符串",
  "mode": "validate_only | process"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "valid": true,
    "processed": {
      "type": "FeatureCollection",
      "features": [...]
    },
    "message": "数据已处理为标准 GeoJSON"
  }
}
```

## 数据流

```
1. 用户上传文件
2. 前端解析 JSON
   ├─ 解析成功 → 显示预览 → 询问是否上图
   └─ 解析失败 → 询问是否纠正
         └─ 确认 → POST /map/geojson/process
                   └─ 智能体校验处理 → 返回标准数据 → 询问是否上图
```
