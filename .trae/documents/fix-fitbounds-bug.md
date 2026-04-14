# 修复 mapActionHandler.js fitBounds 问题

## 问题分析

**错误信息：**
```
Uncaught Error: `LngLatLike` argument must be specified as a LngLat instance, an object {lng: <lng>, lat: <lat>}, an object {lon: <lng>, lat: <lat>}, or an array of [<lng>, <lat>]
at handlePolyline (mapActionHandler.js:221:16)
```

**根本原因：**
- `handlePolyline` 第 220-221 行：
  ```javascript
  if (fitBounds) {
    currentMap.fitBounds(fitBounds, { padding: 80, duration: animate ? 800 : 0 })
  }
  ```
- `fitBounds` 来自 `metadata.fitBounds`，值为 `true`（boolean）而不是边界数组
- Mapbox 的 `fitBounds` 需要有效的边界坐标 `[[lng1, lat1], [lng2, lat2]]`

**触发场景：**
- 用户输入"马驹桥到故宫怎么走"
- 后端返回 `POLYLINE` 类型 action，`metadata.fitBounds: true` 但未提供有效边界

## 修复方案

**核心思路：** 当 `fitBounds` 为 `true` 时，根据 `coordinates` 自动计算边界

```javascript
// 修复后的代码
if (fitBounds && coordinates && coordinates.length >= 2) {
  const bounds = coordinates.reduce((bounds, coord) => {
    return bounds.extend(coord)
  }, new mapboxgl.LngLatBounds())
  currentMap.fitBounds(bounds, { padding: 80, duration: animate ? 800 : 0 })
}
```

## 修改文件

- `e:\Amireux\Music\LearningProject\SandboxLearn\MPA\ai-mab-web\src\mapChat\utils\mapActionHandler.js`

## 修改位置

1. `handlePolyline` 函数（约第 220 行）
2. `handlePolygon` 函数（约第 279 行）

## 实现步骤

1. 读取 mapActionHandler.js
2. 修改 `handlePolyline` 函数中的 fitBounds 处理逻辑
3. 修改 `handlePolygon` 函数中的 fitBounds 处理逻辑
4. 验证代码逻辑正确
