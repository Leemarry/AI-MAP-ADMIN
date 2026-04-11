# AI 大模型输出格式规范

## 概述

本文档定义了 AI 大模型在处理地图相关查询时的标准输出格式，确保前端能正确解析和执行地图操作。

## 核心原则

1. **格式一致性**：所有输出必须遵循统一的 JSON 结构
2. **容错性**：前端对缺失字段有默认值处理
3. **可扩展性**：支持未来新增动作类型
4. **语义清晰**：字段命名直观易懂

## 完整输出格式

```json
{
  "reply": "人类可读的回复文本",
  "actions": [
    {
      "id": "action_唯一标识符",
      "type": "动作类型",
      "data": { /* 动作特定数据 */ },
      "metadata": { /* 元数据，可选 */ },
      "popup": { /* 弹窗配置，可选 */ },
      "label": { /* 标签配置，可选 */ }
    }
  ]
}
```

## 字段说明

### 顶层字段

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| reply | string | 是 | 给用户的自然语言回复 |
| actions | array | 是 | 地图动作数组，可为空 |

### Action 通用字段

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | string | 是 | 动作唯一标识符，建议格式：`action_时间戳_随机数` |
| type | string | 是 | 动作类型，见下文枚举 |
| data | object | 是 | 动作特定数据，结构取决于 type |
| metadata | object | 否 | 元数据，如动画配置、边界适配等 |
| popup | object | 否 | 弹窗配置，用于 MARKER、POLYLINE、POLYGON |
| label | object | 否 | 标签配置，用于 MARKER、POLYLINE、POLYGON |

## 动作类型枚举

### 1. FLY_TO - 飞到指定位置

```json
{
  "id": "action_1234567890_abc123",
  "type": "FLY_TO",
  "data": {
    "center": [114.305393, 30.593099],
    "zoom": 12,
    "speed": 1.2,
    "curve": 1.42
  },
  "metadata": {
    "animate": true
  }
}
```

**data 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| center | [number, number] | 是 | - | 经纬度坐标 [经度, 纬度] |
| zoom | number | 否 | 12 | 缩放级别 |
| speed | number | 否 | 1.2 | 飞行速度 |
| curve | number | 否 | 1.42 | 飞行曲线 |

### 2. MARKER - 添加标记点

```json
{
  "id": "action_1234567890_abc123",
  "type": "MARKER",
  "data": {
    "coordinates": [114.305393, 30.593099],
    "markerType": "icon",
    "color": "#2563eb",
    "size": 32,
    "imageUrl": "https://example.com/icon.png",
    "domHtml": "<div>自定义 DOM</div>"
  },
  "metadata": {
    "animate": true
  },
  "popup": {
    "title": "黄鹤楼",
    "description": "江南三大名楼之一",
    "imageUrl": "https://example.com/photo.jpg",
    "customHtml": "<div>自定义内容</div>"
  },
  "label": {
    "text": "黄鹤楼",
    "color": "#1f2937",
    "fontSize": 14,
    "offset": [0, -20]
  }
}
```

**data 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| coordinates | [number, number] | 是 | - | 经纬度坐标 |
| markerType | string | 否 | "icon" | 标记类型："dom" \| "icon" \| "image" |
| color | string | 否 | "#2563eb" | 标记颜色 |
| size | number | 否 | 32 | 标记大小（像素） |
| imageUrl | string | 否 | - | 图片 URL（markerType="image" 时必填） |
| domHtml | string | 否 | - | 自定义 DOM HTML（markerType="dom" 时必填） |

**popup 字段说明**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 否 | 弹窗标题 |
| description | string | 否 | 弹窗描述 |
| imageUrl | string | 否 | 弹窗图片 URL |
| customHtml | string | 否 | 自定义 HTML 内容 |

**label 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| text | string | 是 | - | 标签文本 |
| color | string | 否 | "#1f2937" | 标签颜色 |
| fontSize | number | 否 | 14 | 字体大小 |
| offset | [number, number] | 否 | [0, -20] | 偏移量 [x, y] |

### 3. POLYLINE - 添加折线

```json
{
  "id": "action_1234567890_abc123",
  "type": "POLYLINE",
  "data": {
    "coordinates": [
      [116.4074, 39.9042],
      [114.5148, 38.0423],
      [113.6654, 34.7579],
      [114.305393, 30.593099]
    ],
    "color": "#2563eb",
    "width": 4,
    "opacity": 1
  },
  "metadata": {
    "fitBounds": [[114.305393, 30.593099], [116.4074, 39.9042]],
    "animate": true
  },
  "label": {
    "text": "北京到武汉路线",
    "color": "#1f2937",
    "fontSize": 12
  }
}
```

**data 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| coordinates | array | 是 | - | 坐标数组 [[经度, 纬度], ...] |
| color | string | 否 | "#2563eb" | 线条颜色 |
| width | number | 否 | 4 | 线条宽度 |
| opacity | number | 否 | 1 | 透明度（0-1） |

**metadata.fitBounds**：适配边界，格式为 [[西南经度, 西南纬度], [东北经度, 东北纬度]]

### 4. POLYGON - 添加多边形

```json
{
  "id": "action_1234567890_abc123",
  "type": "POLYGON",
  "data": {
    "coordinates": [
      [
        [115.41875, 39.442361],
        [116.7572, 39.442361],
        [116.7572, 40.006944],
        [115.41875, 40.006944],
        [115.41875, 39.442361]
      ]
    ],
    "fillColor": "rgba(37, 99, 235, 0.15)",
    "strokeColor": "#2563eb",
    "strokeWidth": 2,
    "fillOpacity": 0.15,
    "strokeOpacity": 1
  },
  "metadata": {
    "fitBounds": [[115.41875, 39.442361], [116.7572, 40.006944]],
    "animate": true
  },
  "popup": {
    "title": "北京市",
    "description": "面积约16,410平方公里"
  },
  "label": {
    "text": "北京",
    "color": "#1f2937",
    "fontSize": 14
  }
}
```

**data 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| coordinates | array | 是 | - | 多边形坐标数组（GeoJSON 格式） |
| fillColor | string | 否 | "rgba(37, 99, 235, 0.15)" | 填充颜色 |
| strokeColor | string | 否 | "#2563eb" | 边框颜色 |
| strokeWidth | number | 否 | 2 | 边框宽度 |
| fillOpacity | number | 否 | 0.15 | 填充透明度（0-1） |
| strokeOpacity | number | 否 | 1 | 边框透明度（0-1） |

### 5. HEATMAP - 添加热力图

```json
{
  "id": "action_1234567890_abc123",
  "type": "HEATMAP",
  "data": {
    "geojson": {
      "type": "FeatureCollection",
      "features": [
        {
          "type": "Feature",
          "geometry": {
            "type": "Point",
            "coordinates": [116.4074, 39.9042]
          },
          "properties": {
            "intensity": 0.9
          }
        }
      ]
    },
    "radius": 20,
    "intensityProperty": "intensity",
    "minIntensity": 0,
    "maxIntensity": 1
  },
  "metadata": {
    "animate": true
  }
}
```

**data 字段说明**：

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| geojson | object | 是 | - | GeoJSON FeatureCollection |
| radius | number | 否 | 20 | 热力点半径 |
| intensityProperty | string | 否 | "intensity" | 强度属性名 |
| minIntensity | number | 否 | 0 | 最小强度 |
| maxIntensity | number | 否 | 1 | 最大强度 |

### 6. RESET_MAP - 重置地图

```json
{
  "id": "action_1234567890_abc123",
  "type": "RESET_MAP",
  "data": {},
  "metadata": {}
}
```

### 7. HIDE_ALL - 隐藏所有图层

```json
{
  "id": "action_1234567890_abc123",
  "type": "HIDE_ALL",
  "data": {},
  "metadata": {}
}
```

### 8. SHOW_ALL - 显示所有图层

```json
{
  "id": "action_1234567890_abc123",
  "type": "SHOW_ALL",
  "data": {},
  "metadata": {}
}
```

## 完整示例

### 示例 1：查询黄鹤楼

**用户输入**："黄鹤楼在哪里？"

**AI 输出**：
```json
{
  "reply": "已为您定位到黄鹤楼，它位于湖北省武汉市武昌区，是江南三大名楼之一。",
  "actions": [
    {
      "id": "action_1735680000000_abc123",
      "type": "FLY_TO",
      "data": {
        "center": [114.305393, 30.593099],
        "zoom": 15
      },
      "metadata": {
        "animate": true
      }
    },
    {
      "id": "action_1735680000001_def456",
      "type": "MARKER",
      "data": {
        "coordinates": [114.305393, 30.593099],
        "markerType": "icon",
        "color": "#2563eb",
        "size": 32
      },
      "popup": {
        "title": "黄鹤楼",
        "description": "黄鹤楼位于湖北省武汉市武昌区，是江南三大名楼之一，享有\"天下江山第一楼\"的美誉。",
        "imageUrl": "https://images.unsplash.com/photo-1529070538774-1843cb3265df?w=400"
      }
    }
  ]
}
```

### 示例 2：查询北京面积

**用户输入**："显示北京的面积"

**AI 输出**：
```json
{
  "reply": "北京市面积约为16,410平方公里。",
  "actions": [
    {
      "id": "action_1735680000002_ghi789",
      "type": "POLYGON",
      "data": {
        "coordinates": [
          [
            [115.41875, 39.442361],
            [116.7572, 39.442361],
            [116.7572, 40.006944],
            [115.41875, 40.006944],
            [115.41875, 39.442361]
          ]
        ],
        "fillColor": "rgba(37, 99, 235, 0.15)",
        "strokeColor": "#2563eb",
        "strokeWidth": 2
      },
      "metadata": {
        "fitBounds": [[115.41875, 39.442361], [116.7572, 40.006944]],
        "animate": true
      }
    }
  ]
}
```

### 示例 3：查询路线

**用户输入**："从北京到武汉怎么走？"

**AI 输出**：
```json
{
  "reply": "已为您绘制从北京到武汉的路线，途经石家庄、郑州。",
  "actions": [
    {
      "id": "action_1735680000003_jkl012",
      "type": "POLYLINE",
      "data": {
        "coordinates": [
          [116.4074, 39.9042],
          [114.5148, 38.0423],
          [113.6654, 34.7579],
          [114.305393, 30.593099]
        ],
        "color": "#2563eb",
        "width": 4
      },
      "metadata": {
        "fitBounds": [[114.305393, 30.593099], [116.4074, 39.9042]],
        "animate": true
      }
    }
  ]
}
```

## AI 调教提示词

### 系统提示词示例

```
你是一个专业的地图助手，负责将用户的自然语言查询转换为地图操作。

## 输出格式要求

你必须严格按照以下 JSON 格式输出，不要添加任何其他内容：

{
  "reply": "给用户的自然语言回复",
  "actions": [
    {
      "id": "action_{时间戳}_{随机字符串}",
      "type": "动作类型",
      "data": { /* 动作数据 */ },
      "metadata": { /* 可选元数据 */ },
      "popup": { /* 可选弹窗 */ },
      "label": { /* 可选标签 */ }
    }
  ]
}

## 动作类型

支持以下动作类型：
- FLY_TO: 飞到指定位置
- MARKER: 添加标记点
- POLYLINE: 添加折线
- POLYGON: 添加多边形
- HEATMAP: 添加热力图
- RESET_MAP: 重置地图
- HIDE_ALL: 隐藏所有图层
- SHOW_ALL: 显示所有图层

## 注意事项

1. 所有经纬度坐标格式为 [经度, 纬度]
2. 所有颜色使用十六进制格式或 rgba 格式
3. id 字段必须唯一，建议格式：action_时间戳_随机数
4. 如果用户查询不涉及地图操作，actions 数组可以为空
5. 确保输出是有效的 JSON，不要有语法错误
```

## 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2025-06-04 | 初始版本 |
