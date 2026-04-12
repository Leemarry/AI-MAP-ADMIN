# 地图对话系统后端模型实现计划

## 一、需求分析

根据前端数据结构，需要在 `sys-backend\ai-service` 模块中创建对应的 Java 模型类，供 AI 大模型结构化输出使用。

### 前端数据结构

| 前端类型 | 说明 |
|---------|------|
| `ChatMapResponse` | 核心响应（reply + actions） |
| `MapAction` | 单个地图动作 |
| `ActionType` | 动作类型枚举 |
| `FlyToData` | 飞行定位数据 |
| `MarkerData` | 标记点数据 |
| `PolylineData` | 折线数据 |
| `PolygonData` | 多边形数据 |
| `HeatmapData` | 热力图数据 |
| `ResetData` | 重置地图数据 |
| `ClearLayersData` | 清除图层数据 |
| `PopupConfig` | 弹窗配置 |
| `LabelConfig` | 标签配置 |

---

## 二、后端包结构

```
org.example.model.map
├── enums
│   └── ActionTypeEnum.java          # 动作类型枚举
├── data
│   ├── FlyToData.java               # 飞行定位数据
│   ├── MarkerData.java              # 标记点数据
│   ├── PolylineData.java            # 折线数据
│   ├── PolygonData.java             # 多边形数据
│   ├── HeatmapData.java             # 热力图数据
│   └── ResetData.java               # 重置/清除数据
├── config
│   ├── PopupConfig.java             # 弹窗配置
│   ├── LabelConfig.java             # 标签配置
│   └── ActionMetadata.java          # 动作元数据
├── ChatMapResponse.java             # 核心响应
├── MapAction.java                    # 地图动作
└── ChatMapRequest.java              # 对话请求（可选）
```

---

## 三、具体实现步骤

### Step 1: 创建动作类型枚举 `ActionTypeEnum.java`

路径: `org.example.model.map.enums.ActionTypeEnum`

```java
/**
 * 地图动作类型枚举
 * 对应前端 ActionType
 */
public enum ActionTypeEnum {
    FLY_TO,      // 飞行定位
    MARKER,      // 标记点
    POLYLINE,    // 折线
    POLYGON,     // 多边形
    HEATMAP,     // 热力图
    RESET_MAP,   // 重置地图
    CLEAR_LAYERS,// 清除图层
    HIDE_ALL,    // 隐藏所有
    SHOW_ALL     // 显示所有
}
```

### Step 2: 创建动作数据类

#### 2.1 `FlyToData.java` - 飞行定位数据

```java
/**
 * 飞行定位数据
 * 用于控制地图飞行到指定位置
 */
@Data
public class FlyToData {
    /** 经纬度坐标 [经度, 纬度] */
    private double[] center;

    /** 缩放级别 */
    private Integer zoom;

    /** 倾斜角（3D） */
    private Integer pitch;

    /** 旋转角 */
    private Integer bearing;
}
```

#### 2.2 `MarkerData.java` - 标记点数据

```java
/**
 * 标记点数据
 * 支持三种模式：DOM自定义 / 图标 / 图片
 */
@Data
public class MarkerData {
    /** 经纬度坐标 */
    private double[] coordinates;

    /** 标记类型：dom / icon / image */
    private String markerType;

    /** 颜色 */
    private String color;

    /** 图标名 */
    private String icon;

    /** 图片地址 */
    private String imageUrl;

    /** 大小 */
    private Integer size;

    /** 偏移量 [x, y] */
    private double[] offset;
}
```

#### 2.3 `PolylineData.java` - 折线数据

```java
/**
 * 折线数据
 * 用于绘制路线等线性元素
 */
@Data
public class PolylineData {
    /** 路径点集合 [[lng, lat], ...] */
    private double[][] coordinates;

    /** 线条颜色 */
    private String color;

    /** 线条宽度 */
    private Integer width;

    /** 透明度 */
    private Double opacity;

    /** 虚线样式 */
    private Integer[] dashArray;
}
```

#### 2.4 `PolygonData.java` - 多边形数据

```java
/**
 * 多边形数据
 * 用于绘制区域/范围等多边形元素
 */
@Data
public class PolygonData {
    /** 面坐标 [[[lng, lat], ...]] */
    private double[][][] coordinates;

    /** 填充颜色 */
    private String fillColor;

    /** 填充透明度 */
    private Double fillOpacity;

    /** 边框颜色 */
    private String strokeColor;

    /** 边框宽度 */
    private Integer strokeWidth;

    /** 边框透明度 */
    private Double strokeOpacity;
}
```

#### 2.5 `HeatmapData.java` - 热力图数据

```java
/**
 * 热力图数据
 * 用于展示人口/热度等分布
 */
@Data
public class HeatmapData {
    /** GeoJSON 格式数据 */
    private Object geojson;

    /** 热力点半径 */
    private Integer radius;

    /** 强度属性名 */
    private String intensityProperty;

    /** 最小强度 */
    private Double minIntensity;

    /** 最大强度 */
    private Double maxIntensity;
}
```

#### 2.6 `ResetData.java` - 重置/清除数据

```java
/**
 * 重置/清除地图数据
 * 用于 RESET_MAP / CLEAR_LAYERS 等动作
 * 这些动作不需要额外数据
 */
@Data
public class ResetData {
    // 无需字段，作为空数据对象
}
```

### Step 3: 创建配置类

#### 3.1 `PopupConfig.java` - 弹窗配置

```java
/**
 * 弹窗配置
 * 点击标记点等元素时显示的信息弹窗
 */
@Data
public class PopupConfig {
    /** 弹窗标题 */
    private String title;

    /** 弹窗描述 */
    private String description;

    /** 图片地址 */
    private String imageUrl;

    /** 是否显示关闭按钮 */
    private Boolean closeButton;

    /** 偏移量 */
    private Integer offset;

    /** 自定义 HTML 内容 */
    private String customHtml;
}
```

#### 3.2 `LabelConfig.java` - 标签配置

```java
/**
 * 文本标签配置
 * 用于在线/面/点上显示文字标签
 */
@Data
public class LabelConfig {
    /** 标签文本 */
    private String text;

    /** 文字颜色 */
    private String color;

    /** 字体大小 */
    private Integer fontSize;

    /** 字体粗细 */
    private String fontWeight;

    /** 背景颜色 */
    private String bgColor;

    /** 内边距 */
    private Integer padding;

    /** 圆角 */
    private Integer borderRadius;

    /** 偏移量 [x, y] */
    private double[] offset;
}
```

#### 3.3 `ActionMetadata.java` - 动作元数据

```java
/**
 * 动作元数据
 * 控制动画、视野适配等通用配置
 */
@Data
public class ActionMetadata {
    /** 是否开启动画 */
    private Boolean animate;

    /** 是否自动缩放视野 */
    private Boolean fitBounds;

    /** 扩展字段（用于兼容前端 [key: string]: any） */
    private Map<String, Object> extra;
}
```

### Step 4: 创建核心动作类

#### 4.1 `MapAction.java` - 地图动作

```java
/**
 * 地图动作
 * 核心结构单元，包含一个完整的地图操作指令
 */
@Data
public class MapAction {
    /** 唯一标识符 */
    private String id;

    /** 动作类型 */
    private ActionTypeEnum type;

    /** 动作数据（具体类型由 type 决定） */
    private Object data;

    /** 弹窗配置（可选） */
    private PopupConfig popup;

    /** 标签配置（可选） */
    private LabelConfig label;

    /** 元数据 */
    private ActionMetadata metadata;
}
```

### Step 5: 创建响应和请求类

#### 5.1 `ChatMapResponse.java` - 核心响应

```java
/**
 * 地图对话核心响应
 * AI 大模型返回的标准格式
 */
@Data
public class ChatMapResponse {
    /** 左侧聊天回复文本 */
    private String reply;

    /** 请求ID（可选） */
    private String requestId;

    /** 地图动作列表 */
    private List<MapAction> actions;
}
```

#### 5.2 `ChatMapRequest.java` - 对话请求

```java
/**
 * 地图对话请求
 * 前端发送给后端的请求格式
 */
@Data
public class ChatMapRequest {
    /** 用户输入的查询文本 */
    private String query;

    /** 会话ID（可选） */
    private String sessionId;

    /** 用户ID（可选） */
    private String userId;
}
```

---

## 四、JSON 序列化配置

为确保前端 JSON 数据正确解析，需要配置 Jackson：

```json
// 坐标数组序列化配置
double[] -> [114.305393, 30.593099]  // 标准 JSON 数组

// 枚举序列化配置
ActionTypeEnum.FLY_TO -> "FLY_TO"    // 字符串形式
```

---

## 五、实现顺序

1. `ActionTypeEnum.java` - 枚举类
2. `FlyToData.java`, `MarkerData.java`, `PolylineData.java`, `PolygonData.java`, `HeatmapData.java`, `ResetData.java` - 数据类
3. `PopupConfig.java`, `LabelConfig.java`, `ActionMetadata.java` - 配置类
4. `MapAction.java` - 核心动作类
5. `ChatMapResponse.java`, `ChatMapRequest.java` - 请求响应类

---

## 六、文件清单

| 文件名 | 路径 | 说明 |
|-------|------|------|
| ActionTypeEnum.java | org.example.model.map.enums | 动作类型枚举 |
| FlyToData.java | org.example.model.map.data | 飞行定位数据 |
| MarkerData.java | org.example.model.map.data | 标记点数据 |
| PolylineData.java | org.example.model.map.data | 折线数据 |
| PolygonData.java | org.example.model.map.data | 多边形数据 |
| HeatmapData.java | org.example.model.map.data | 热力图数据 |
| ResetData.java | org.example.model.map.data | 重置数据 |
| PopupConfig.java | org.example.model.map.config | 弹窗配置 |
| LabelConfig.java | org.example.model.map.config | 标签配置 |
| ActionMetadata.java | org.example.model.map.config | 元数据 |
| MapAction.java | org.example.model.map | 地图动作 |
| ChatMapResponse.java | org.example.model.map | 核心响应 |
| ChatMapRequest.java | org.example.model.map | 对话请求 |
