# Mapbox 学习 Demo

这是一个 Mapbox GL JS 的学习示例，帮助您快速上手 Mapbox 地图开发。

## 功能说明

本示例演示了以下功能：

1. **地图初始化**：创建并显示一个基本的 Mapbox 地图
2. **导航控件**：添加缩放按钮和指南针控件
3. **比例尺控件**：显示地图比例尺

## 核心代码解析

### 1. 导入依赖

```javascript
import mapboxgl from "mapbox-gl";
import "mapbox-gl/dist/mapbox-gl.css";
```

使用 ES 模块语法导入 Mapbox GL JS 和其样式文件。

### 2. 设置访问令牌

```javascript
mapboxgl.accessToken = "YOUR_ACCESS_TOKEN";
```

您需要将此替换为您自己的 Mapbox 访问令牌。

### 3. 初始化地图

```javascript
const map = new mapboxgl.Map({
  container: "map",
  style: "mapbox://styles/mapbox/streets-v11",
  center: [116.404, 39.915],
  zoom: 12,
});
```

参数说明：
- `container`: 地图容器的 ID
- `style`: 地图样式，这里使用街道样式
- `center`: 地图中心点坐标（经度, 纬度）
- `zoom`: 初始缩放级别

### 4. 添加导航控件

```javascript
map.addControl(new mapboxgl.NavigationControl());
```

添加缩放按钮和指南针控件到地图右上角。

### 5. 添加比例尺控件

```javascript
map.addControl(
  new mapboxgl.ScaleControl({
    maxWidth: 200,
    unit: "metric",
  }),
);
```

在地图左下角显示比例尺，使用公制单位。

## 使用方法

1. 在中间的代码编辑器中修改代码
2. 点击 **"运行代码"** 按钮查看效果
3. 如果想恢复到初始状态，点击 **"还原代码"** 按钮

## 扩展练习

您可以尝试以下修改：

- 修改地图中心点，显示您所在的城市
- 更改地图样式为 `mapbox://styles/mapbox/satellite-v9` 查看卫星图
- 调整缩放级别
- 添加更多的控件，如全屏控件等

## 更多资源

- [Mapbox 官方文档](https://docs.mapbox.com/mapbox-gl-js/)
- [Mapbox 样式参考](https://docs.mapbox.com/mapbox-gl-js/style-spec/)
- [示例代码库](https://docs.mapbox.com/mapbox-gl-js/examples/)
