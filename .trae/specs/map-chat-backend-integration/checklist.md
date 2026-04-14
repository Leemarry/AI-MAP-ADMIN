# 地图对话系统前后端对接 - Verification Checklist

- [x] 检查 vite.config.js 是否正确配置了代理
- [x] 检查 apiAdapter.js 的 realChatApi 是否正确解析 Result&lt;ChatMapResponse&gt;
- [x] 检查 MapController 是否新增了 /map/chat POST 接口
- [x] 检查后端接口是否使用 Result&lt;ChatMapResponse&gt; 包装
- [x] 检查前端在 useMock: false 时是否调用真实接口
- [x] 检查地图动作数据格式兼容性（FLY_TO/MARKER/POLYLINE/POLYGON/HEATMAP）
- [x] 检查弹窗 (PopupConfig) 和标签 (LabelConfig) 是否正确传递
- [x] 检查统一响应格式 code/message/data 是否正确
