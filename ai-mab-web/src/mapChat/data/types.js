/**
 * 前端地图对话系统 - 数据类型定义
 * 统一的数据结构，供前端 Mock 和 AI 大模型输出使用
 */

/**
 * @typedef {Object} ChatMapResponse
 * @property {string} reply - 左侧聊天回复文本
 * @property {string} [requestId] - 请求ID（可选）
 * @property {MapAction[]} actions - 地图动作列表
 */

/**
 * @typedef {'FLY_TO' | 'MARKER' | 'POLYLINE' | 'POLYGON' | 'HEATMAP' | 'RESET' | 'RESET_MAP' | 'CLEAR_LAYERS' | 'HIDE_ALL' | 'SHOW_ALL'} ActionType
 */

/**
 * @typedef {Object} MapAction
 * @property {string} id - 唯一ID
 * @property {ActionType} type - 动作类型
 * @property {ActionData} data - 核心数据
 * @property {PopupConfig} [popup] - 弹窗配置（点击显示）
 * @property {LabelConfig} [label] - 文本标签（线/面/点上文字）
 * @property {Object} metadata - 元数据
 * @property {boolean} [metadata.animate] - 是否开启动画
 * @property {boolean} [metadata.fitBounds] - 是否自动缩放视野
 * @property {*} [metadata.*] - 扩展字段
 */

/**
 * @typedef {FlyToData | MarkerData | PolylineData | PolygonData | HeatmapData | ResetData | ClearLayersData} ActionData
 */

/**
 * 飞行定位数据
 * @typedef {Object} FlyToData
 * @property {[number, number]} center - 经纬度 [lng, lat]
 * @property {number} zoom - 缩放级别
 * @property {number} [pitch] - 倾斜角（3D）
 * @property {number} [bearing] - 旋转角
 */

/**
 * 标记点数据（支持纯DOM / 图标 / 图片）
 * @typedef {Object} MarkerData
 * @property {[number, number]} coordinates - 经纬度 [lng, lat]
 * @property {'dom' | 'icon' | 'image'} markerType - 点样式三选一
 * @property {string} [color] - 颜色
 * @property {string} [icon] - 图标名
 * @property {string} [imageUrl] - 图片地址
 * @property {number} [size] - 大小
 * @property {[number, number]} [offset] - 偏移
 */

/**
 * 线数据
 * @typedef {Object} PolylineData
 * @property {[number, number][]} coordinates - 路径点集合
 * @property {string} [color] - 颜色
 * @property {number} [width] - 宽度
 * @property {number} [opacity] - 透明度
 * @property {number[]} [dashArray] - 虚线
 */

/**
 * 面数据
 * @typedef {Object} PolygonData
 * @property {[number, number][][]} coordinates - 面坐标
 * @property {string} [fillColor] - 填充色
 * @property {number} [fillOpacity] - 填充透明度
 * @property {string} [strokeColor] - 边框色
 * @property {number} [strokeWidth] - 边框宽度
 * @property {number} [strokeOpacity] - 边框透明度
 */

/**
 * 热力图数据
 * @typedef {Object} HeatmapData
 * @property {*} [geojson] - 数据
 * @property {number} [radius] - 半径
 * @property {number} [intensity] - 强度
 * @property {number} [minIntensity] - 最小强度
 * @property {number} [maxIntensity] - 最大强度
 * @property {string[]} [colorScale] - 渐变色
 */

/**
 * 重置地图数据
 * @typedef {Object} ResetData
 */

/**
 * 清除图层数据
 * @typedef {Object} ClearLayersData
 */

/**
 * 弹窗配置（点击黄鹤楼/故宫显示）
 * @typedef {Object} PopupConfig
 * @property {string} title - 标题
 * @property {string} [description] - 描述
 * @property {string} [imageUrl] - 图片地址
 * @property {boolean} [closeButton] - 是否显示关闭按钮
 * @property {number} [offset] - 偏移
 */

/**
 * 文本标签配置（点/线/面上显示文字）
 * @typedef {Object} LabelConfig
 * @property {string} text - 文本
 * @property {string} [color] - 颜色
 * @property {number} [fontSize] - 字号
 * @property {string} [fontWeight] - 字重
 * @property {string} [bgColor] - 背景色
 * @property {number} [padding] - 内边距
 * @property {number} [borderRadius] - 圆角
 * @property {[number, number]} [offset] - 偏移
 */

/**
 * 聊天消息
 * @typedef {Object} ChatMessage
 * @property {string} id - 消息ID
 * @property {'user' | 'ai'} role - 角色
 * @property {string} content - 内容
 * @property {MapAction[]} [mapActions] - 地图动作
 * @property {number} timestamp - 时间戳
 */

/**
 * 规则定义
 * @typedef {Object} RuleDefinition
 * @property {string} id - 规则ID
 * @property {string[]} patterns - 匹配模式
 * @property {ChatMapResponse} response - 响应
 */

export default {};
