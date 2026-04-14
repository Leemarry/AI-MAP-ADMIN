# 地图对话系统 - 文件上传 AI 辅助功能 Verification Checklist

- [x] GeoJsonProcessRequest 模型类存在且字段正确（data, mode）
- [x] GeoJsonProcessResponse 模型类存在且字段正确（valid, processed, message）
- [x] geoJsonProcessAgent Bean 在 MapAgentConfig 中创建
- [x] /map/geojson/process 接口存在且正确处理请求
- [x] 接口返回 Result<GeoJsonProcessResponse> 格式
- [x] ChatPanel.vue 的 handleFileUpload 增强交互
- [x] 前端显示数据预览和确认对话框
- [x] 前端调用后端 /map/geojson/process 接口
- [x] 后端编译通过
