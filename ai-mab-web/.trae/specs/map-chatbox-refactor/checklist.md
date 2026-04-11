# AI Map ChatBox 重构 - 验证清单

## 数据结构验证
- [ ] MapAction 包含 id、type、data、metadata 字段
- [ ] popup 和 label 字段可选存在
- [ ] 所有数据属性有默认值
- [ ] 类型定义完整（JSDoc）

## 动作处理器验证
- [ ] 动作处理器注册制实现
- [ ] FLY_TO 支持 center、zoom、pitch、bearing
- [ ] MARKER 支持三种模式：dom、icon、image
- [ ] POLYLINE 支持 color、width、opacity、dashArray
- [ ] POLYGON 支持 fillColor、strokeColor、strokeWidth、fillOpacity、strokeOpacity
- [ ] HEATMAP 支持 radius、intensity、minIntensity、maxIntensity、colorScale
- [ ] RESET_MAP 正常工作
- [ ] CLEAR_LAYERS 正常工作
- [ ] 缺少字段时使用默认值不报错
- [ ] popup 正确渲染
- [ ] label 正确渲染

## Mock 数据验证
- [ ] 所有 RULE_DEFINITIONS 的 mapActions 符合新格式
- [ ] MARKER 的 title/description/imageUrl 移到 popup
- [ ] 黄鹤楼规则有 popup 配置
- [ ] 武汉定位规则正常
- [ ] 北京面积规则正常
- [ ] 北京到武汉路线规则正常
- [ ] 热力图规则正常
- [ ] 重置地图规则正常

## 组件验证
- [ ] MapPanel.vue 与新 mapActionHandler 兼容
- [ ] isMapLoaded 和 pendingActions 逻辑正常
- [ ] executeActions 正常工作
- [ ] ChatPanel.vue 数据结构正确
- [ ] 消息发送正常
- [ ] mapActions 正确传递

## 功能测试验证
- [ ] 输入"黄鹤楼"显示标记点和 popup
- [ ] 输入"武汉在哪里"飞行定位到武汉
- [ ] 输入"北京面积"显示多边形区域
- [ ] 输入"北京到武汉"显示路线
- [ ] 输入"热力图"显示热力图
- [ ] 输入"重置"清除所有元素并重置地图
- [ ] 点击标记点显示 popup
- [ ] 所有动画流畅

## API 接口验证
- [ ] chatApi.js 文件存在
- [ ] sendMessage 函数接口清晰
- [ ] Mock 版本正常工作
- [ ] 易于切换到真实 API
- [ ] 返回格式统一：{ reply, actions }

## AI 大模型输出规范验证
- [ ] ai-prompt-spec.md 文件存在
- [ ] JSON 格式定义清晰
- [ ] 各 action 类型示例正确
- [ ] 规则说明明确
- [ ] 可以直接交给 AI 训练人员

## 代码质量验证
- [ ] 代码结构清晰，易维护
- [ ] 代码风格一致
- [ ] 必要的注释完整
- [ ] 未使用的代码已清理
- [ ] 错误处理完善

## 后期对接验证
- [ ] 只需修改接口地址即可切换到真实后端
- [ ] 业务代码 0 改动
- [ ] 数据结构与后端 API 兼容
- [ ] AI 大模型输出格式与前端兼容
