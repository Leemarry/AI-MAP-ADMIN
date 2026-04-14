# GeoJSON 高效修复组合方案及相关代码

我给你**生产可用、直接解决“GeoJSON太大→大模型超限报错”**的 4 个实战方案，按优先级用，**立刻解决 400 长度超限**。

# 核心问题

前端传的 **GeoJSON 字符串太长** → 大模型输入长度限制（131072 字符）→ 直接报错。

# 最佳实战方案（从上到下用）

## 方案1：前端先压缩（最推荐、零成本）

前端发送前用 **pako 压缩**，后端解压后再送 AI。

```JavaScript

// 前端安装 pako：npm i pako
import pako from 'pako'
function compressGeoJSON(geojson) {
  const str = JSON.stringify(geojson)
  const uint8 = pako.gzip(str)
  return btoa(String.fromCharCode(...uint8)) // 转 base64
}
```

后端用 Java 解压：

```Java

// 解压后再送AI，体积通常缩小 60%~90%
```


