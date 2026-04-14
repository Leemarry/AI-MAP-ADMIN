# 修复 GeoJSON Polygon 数据上图问题

## 问题分析

**错误信息：** `Cannot read properties of undefined (reading 'length')`

**根本原因：** `convertGeometryData` 函数对 Polygon 的 coordinates 处理有误

```javascript
// 当前错误代码
} else if (geometry.type === 'Polygon') {
  return {
    coordinates: [geometry.coordinates],  // 错误：多包装了一层
    ...
  }
}
```

GeoJSON Polygon 的 coordinates 格式本身就是 `[[[lng, lat], [lng, lat], ...]]`（数组的数组）

当执行 `coordinates: [geometry.coordinates]` 后，变成了 `[[[lng, lat], ...]]`，多了一层数组。

然后在 `handlePolygon` 中：
```javascript
const flatCoords = coordinates.reduce((arr, ring) => arr.concat(ring), [])
```
- coordinates 是 `[[[lng, lat], ...]]`
- reduce 第一次迭代：ring = `[[lng, lat], [lng, lat], ...]`
- concat 后 flatCoords = `[[lng, lat], [lng, lat], ...]`（还是嵌套的）
- 最终 bounds.extend() 收到的是数组而不是 [lng, lat]，导致错误

## 修复方案

**修改文件：** `e:\Amireux\Music\LearningProject\SandboxLearn\MPA\ai-mab-web\src\mapchat\components\ChatPanel.vue`

**修改位置：** `convertGeometryData` 函数

```javascript
// 修复后
} else if (geometry.type === 'Polygon') {
  return {
    coordinates: geometry.coordinates,  // 直接使用，不包装
    fillColor: 'rgba(37, 99, 235, 0.15)',
    strokeColor: '#2563eb',
    strokeWidth: 2
  }
}
```

## 验证文件

检查 `handlePolygon` 中 fitBounds 的 flatten 逻辑是否能正确处理 Polygon coordinates

Polygon coordinates 格式：`[[ring1], [ring2]]` 其中 ring = `[[lng, lat], [lng, lat], ...]`

```javascript
// 正确 flatten
const flatCoords = coordinates.reduce((arr, ring) => arr.concat(ring), [])
```

- coordinates = `[[[lng, lat], [lng, lat]], [[lng, lat], [lng, lat]]]`
- 第一次 reduce: arr = [], ring = `[[lng, lat], [lng, lat]]` → concat → `[[lng, lat], [lng, lat]]`
- 第二次 reduce: arr = `[[lng, lat], [lng, lat]]`, ring = `[[lng, lat], [lng, lat]]` → concat → `[[lng, lat], [lng, lat], [lng, lat], [lng, lat]]`

这样 flatten 后的 flatCoords 是正确的格式，可以用于 fitBounds。

## 实现步骤

1. 读取 ChatPanel.vue
2. 修改 `convertGeometryData` 函数中 Polygon 的处理
3. 验证修复
