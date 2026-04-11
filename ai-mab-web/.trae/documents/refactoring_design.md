# AI Map ChatBox 重构设计文档

## 一、问题分析

### 现有代码问题

| 问题 | 描述 |
|-----|------|
| **数据格式不统一** | 点、线、面、热力图、缩放、重置等操作没有统一的数据结构 |
| **前后端耦合** | 地图操作逻辑硬编码在前端，难以接入真实后端 |
| **聊天消息混乱** | 没有统一的消息数据结构，难以存储聊天记录 |
| **弹窗设计简陋** | 地图弹窗缺少交互优化和视觉层次 |
| **地图交互生硬** | 缺少平滑动画，用户体验突兀 |

---

## 二、数据规范设计

### 2.1 统一地图操作数据格式规范

后端返回统一的 `MapAction` 对象，前端根据 `type` 字段做对应的处理：

```typescript
interface MapAction {
  id: string;
  type: MapActionType;
  data: MapActionData;
  metadata: MapActionMetadata;
  timestamp: number;
}

type MapActionType = 
  | 'FLY_TO'           // 地图飞行动画
  | 'MARKER'           // 标记点
  | 'POLYLINE'         // 路线（线）
  | 'POLYGON'          // 区域（面）
  | 'HEATMAP'          // 热力图
  | 'TERRAIN_3D'       // 3D地形
  | 'DATA_TABLE'       // 数据表格
  | 'CLEAR_LAYERS'     // 清除图层
  | 'RESET_MAP';       // 重置地图

interface MapActionMetadata {
  fitBounds?: [[number, number], [number, number]];  // 自动适配视野
  zoom?: number;
  pitch?: number;
  bearing?: number;
  animate?: boolean;  // 是否启用动画（默认 true）
  animationDuration?: number;  // 动画时长（毫秒）
  layerId?: string;  // 图层唯一标识，用于后续清除
}

// 各 type 对应的 data 结构
interface FlyToData {
  center: [number, number];  // [lng, lat]
  zoom?: number;
}

interface MarkerData {
  coordinates: [number, number];
  title?: string;
  description?: string;
  imageUrl?: string;
  color?: string;  // 标记颜色（默认 #2563eb）
  popup?: PopupConfig;
}

interface PolylineData {
  coordinates: Array<[number, number]>;
  color?: string;  // 线条颜色
  width?: number;  // 线条宽度
}

interface PolygonData {
  coordinates: Array<Array<[number, number]>>;
  fillColor?: string;
  strokeColor?: string;
  strokeWidth?: number;
  fillOpacity?: number;
}

interface HeatmapData {
  geojson: GeoJSON.FeatureCollection;
  radius?: number;
  intensityProperty?: string;  // 属性字段名，默认 'intensity'
  colors?: string[];
}

interface Terrain3DData {
  enabled: boolean;
  exaggeration?: number;  // 地形夸张倍数
}

interface DataTableData {
  columns: Array<{ key: string; label: string; width?: number }>;
  rows: Array<Record<string, any>>;
}

// 弹窗配置
interface PopupConfig {
  title: string;
  content?: string;
  imageUrl?: string;
  actions?: Array<{
    label: string;
    type: 'link' | 'button';
    url?: string;
    actionId?: string;
  }>;
}

type MapActionData = 
  | FlyToData
  | MarkerData
  | PolylineData
  | PolygonData
  | HeatmapData
  | Terrain3DData
  | DataTableData
  | Record<string, never>;  // 对于 CLEAR_LAYERS 和 RESET_MAP
```

### 2.2 聊天消息数据规范

```typescript
interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  type: ChatMessageType;
  content: string;
  attachments?: Array<MessageAttachment>;
  mapActions?: Array<MapAction>;  // 关联的地图操作
  timestamp: number;
  metadata?: Record<string, any>;
}

type ChatMessageType = 
  | 'text'           // 纯文本
  | 'image'          // 图片
  | 'file'           // 文件
  | 'map_actions'    // 地图操作集
  | 'error'          // 错误消息
  | 'loading';       // 加载状态

interface MessageAttachment {
  id: string;
  type: 'image' | 'file' | 'geojson';
  name: string;
  url?: string;
  data?: any;  // 内联数据（如 GeoJSON）
  size?: number;
  mimeType?: string;
}
```

---

## 三、数据库表设计

### 3.1 聊天会话表（chat_sessions）

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| id | UUID | PK | 会话ID |
| user_id | UUID | FK | 用户ID |
| title | VARCHAR(255) | | 会话标题 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |
| is_archived | BOOLEAN | DEFAULT false | 是否归档 |

### 3.2 聊天消息表（chat_messages）

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| id | UUID | PK | 消息ID |
| session_id | UUID | FK | 会话ID |
| role | ENUM('user','assistant') | NOT NULL | 角色 |
| type | VARCHAR(50) | NOT NULL | 消息类型 |
| content | TEXT | | 文本内容 |
| attachments | JSONB | | 附件数组 |
| map_actions | JSONB | | 地图操作数组 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| **索引** | | | |
| idx_session_created | | | (session_id, created_at) |

### 3.3 地图操作记录表（map_action_logs）

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| id | UUID | PK | 记录ID |
| message_id | UUID | FK | 关联的消息ID |
| action_type | VARCHAR(50) | NOT NULL | 操作类型 |
| action_data | JSONB | NOT NULL | 操作数据 |
| metadata | JSONB | | 元数据 |
| executed_at | TIMESTAMP | NOT NULL | 执行时间 |
| layer_id | VARCHAR(255) | | 生成的图层ID |

### 3.4 规则定义表（rule_definitions）

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| id | UUID | PK | 规则ID |
| keyword | VARCHAR(255) | NOT NULL | 关键词 |
| patterns | JSONB | NOT NULL | 匹配模式数组 |
| action_type | VARCHAR(50) | NOT NULL | 映射的操作类型 |
| action_template | JSONB | NOT NULL | 操作数据模板 |
| reply_template | TEXT | NOT NULL | 回复模板 |
| priority | INT | DEFAULT 0 | 优先级 |
| is_active | BOOLEAN | DEFAULT true | 是否启用 |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |

---

## 四、交互设计优化

### 4.1 弹窗设计优化

**现有问题**：
- 弹窗位置固定，可能遮挡重要信息
- 没有关闭按钮和最小化按钮
- 缺少动画过渡
- 内容层次不清晰

**优化方案**：

```vue
<!-- 优化后的弹窗组件 -->
<template>
  <div class="map-popup" :class="{ 'is-minimized': isMinimized }">
    <!-- 头部 -->
    <div class="popup-header">
      <div class="popup-title">{{ title }}</div>
      <div class="popup-actions">
        <button @click="toggleMinimize" class="popup-btn" title="最小化">
          {{ isMinimized ? '□' : '−' }}
        </button>
        <button @click="close" class="popup-btn" title="关闭">×</button>
      </div>
    </div>
    
    <!-- 内容区 -->
    <transition name="popup-content">
      <div v-if="!isMinimized" class="popup-content">
        <div v-if="imageUrl" class="popup-image">
          <img :src="imageUrl" :alt="title" @load="onImageLoad" />
        </div>
        <div v-if="content" class="popup-text">{{ content }}</div>
        <div v-if="actions && actions.length" class="popup-footer">
          <button 
            v-for="action in actions" 
            :key="action.actionId || action.url"
            class="popup-action-btn"
            @click="handleAction(action)"
          >
            {{ action.label }}
          </button>
        </div>
      </div>
    </transition>
    
    <!-- 拖拽手柄 -->
    <div class="popup-drag-handle" @mousedown="startDrag"></div>
  </div>
</template>

<style scoped>
.map-popup {
  position: absolute;
  background: #ffffff;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  min-width: 240px;
  max-width: 360px;
  z-index: 1000;
  transform-origin: bottom center;
  transition: transform 0.25s ease, opacity 0.25s ease;
}

.map-popup.is-minimized {
  max-height: 44px;
  overflow: hidden;
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-bottom: 1px solid #e5e7eb;
  background: #f9fafb;
  border-radius: 8px 8px 0 0;
}

.popup-title {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
  flex: 1;
}

.popup-btn {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background: transparent;
  color: #6b7280;
  font-size: 16px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.popup-btn:hover {
  background: #e5e7eb;
  color: #111827;
}

.popup-content {
  padding: 12px;
}

.popup-image {
  margin-bottom: 10px;
  border-radius: 6px;
  overflow: hidden;
}

.popup-image img {
  width: 100%;
  height: auto;
  display: block;
}

.popup-text {
  font-size: 13px;
  line-height: 1.6;
  color: #4b5563;
}

.popup-footer {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f3f4f6;
}

.popup-action-btn {
  flex: 1;
  padding: 8px 12px;
  background: #f3f4f6;
  border-radius: 6px;
  font-size: 13px;
  color: #374151;
}

.popup-action-btn:hover {
  background: #e5e7eb;
}

/* 动画 */
.popup-content-enter-active,
.popup-content-leave-active {
  transition: max-height 0.25s ease, opacity 0.25s ease;
  max-height: 500px;
  opacity: 1;
}

.popup-content-enter-from,
.popup-content-leave-to {
  max-height: 0;
  opacity: 0;
  overflow: hidden;
}
</style>
```

### 4.2 地图交互动画优化

| 交互场景 | 现有方案 | 优化方案 |
|---------|---------|---------|
| 地图飞行 | 无配置，直接 flyTo | 统一动画参数，支持 easing 曲线 |
| 标记添加 | 立即出现 | 从底部滑入 + 缩放淡入 |
| 弹窗显示 | 瞬间弹出 | 从底部 scale 出现 |
| 清除图层 | 瞬间消失 | 淡出动画后移除 |

**动画曲线配置**：

```javascript
// 使用 easing 函数
const EASINGS = {
  easeOutCubic: 'cubic-bezier(0.215, 0.61, 0.355, 1)',
  easeOutQuart: 'cubic-bezier(0.165, 0.84, 0.44, 1)',
  easeOutBack: 'cubic-bezier(0.175, 0.885, 0.32, 1.275)'
};

// 地图飞行统一配置
map.flyTo({
  center,
  zoom,
  duration: 800,
  essential: true,
  easing: (t) => 1 - Math.pow(1 - t, 3)  // easeOutCubic
});
```

---

## 五、实现计划

| 阶段 | 任务 | 优先级 |
|-----|-----|-------|
| **阶段一：数据层重构** | 1. 定义 TypeScript 接口<br>2. 重构 mockData.js 为标准数据<br>3. 实现 MapAction 处理器 | P0 |
| **阶段二：前端渲染重构** | 1. MapPanel 统一渲染逻辑<br>2. ChatPanel 消息标准化<br>3. 新增 Popup 组件 | P0 |
| **阶段三：交互优化** | 1. 地图动画优化<br>2. 弹窗交互增强<br>3. 响应式优化 | P1 |
| **阶段四：文档 & 验证** | 1. 写使用文档<br>2. 功能测试验证<br>3. 性能测试 | P2 |

---

## 六、文件变更清单

| 文件 | 变更类型 | 说明 |
|-----|---------|------|
| `src/data/types.ts` | 新增 | TypeScript 类型定义 |
| `src/data/mockData.js` | 重构 | 改为标准 MapAction 格式 |
| `src/utils/mapActionHandler.js` | 新增 | 统一地图操作处理器 |
| `src/components/MapPanel.vue` | 重构 | 使用统一数据格式 |
| `src/components/ChatPanel.vue` | 重构 | 消息标准化 |
| `src/components/MapPopup.vue` | 新增 | 优化后的弹窗组件 |
| `src/assets/styles/animations.css` | 新增 | 动画样式 |
