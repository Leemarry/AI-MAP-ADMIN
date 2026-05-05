export const MAP_CONFIG = {
  accessToken: import.meta.env.VITE_MAPBOX_ACCESS_TOKEN || null,
  style: 'mapbox://styles/mapbox/streets-v12',
  defaultCenter: [120.153576, 30.287459],
  defaultZoom: 5,
  minZoom: 2,
  maxZoom: 18
}

export const CHAT_CONFIG = {
  placeholder: '输入地点或问题，如"杭州西湖"',
  welcomeMessage: '你好！我是地图助手，你可以问我关于地点、路线等问题，也可以上传 GeoJSON 文件。',
  aiResponseDelay: 300
}

export const RULE_DEFINITIONS = [
  {
    id: 'hangzhou',
    patterns: ['杭州', '西湖', '灵隐寺'],
    response: {
      reply: '杭州是中国浙江省省会，以西湖闻名于世。以下为你标注了杭州的主要景点。',
      actions: [
        {
          id: 'action_hangzhou_1',
          type: 'FLY_TO',
          data: { center: [120.1551, 30.2741], zoom: 12 },
          metadata: { animate: true }
        },
        {
          id: 'action_hangzhou_2',
          type: 'MARKER',
          data: { coordinates: [120.1487, 30.2593], markerType: 'dom', color: '#ef4444', size: 20 },
          popup: { title: '西湖', description: '杭州西湖，世界文化遗产' },
          label: { text: '西湖', color: '#374151', fontSize: 13, fontWeight: '600' },
          metadata: { animate: true }
        },
        {
          id: 'action_hangzhou_3',
          type: 'MARKER',
          data: { coordinates: [120.1006, 30.2697], markerType: 'dom', color: '#f59e0b', size: 18 },
          popup: { title: '灵隐寺', description: '杭州著名古刹' },
          label: { text: '灵隐寺', color: '#374151', fontSize: 12 },
          metadata: { animate: true }
        }
      ]
    }
  },
  {
    id: 'beijing',
    patterns: ['北京', '故宫', '天安门'],
    response: {
      reply: '北京是中国的首都，拥有故宫、天安门等众多历史名胜。以下为你标注了北京的主要景点。',
      actions: [
        {
          id: 'action_beijing_1',
          type: 'FLY_TO',
          data: { center: [116.4074, 39.9042], zoom: 12 },
          metadata: { animate: true }
        },
        {
          id: 'action_beijing_2',
          type: 'MARKER',
          data: { coordinates: [116.3975, 39.9176], markerType: 'dom', color: '#ef4444', size: 20 },
          popup: { title: '故宫', description: '明清两代皇家宫殿，世界文化遗产' },
          label: { text: '故宫', color: '#374151', fontSize: 13, fontWeight: '600' },
          metadata: { animate: true }
        },
        {
          id: 'action_beijing_3',
          type: 'MARKER',
          data: { coordinates: [116.3975, 39.9054], markerType: 'dom', color: '#f59e0b', size: 18 },
          popup: { title: '天安门', description: '中华人民共和国象征' },
          label: { text: '天安门', color: '#374151', fontSize: 12 },
          metadata: { animate: true }
        }
      ]
    }
  },
  {
    id: 'shanghai',
    patterns: ['上海', '外滩', '东方明珠'],
    response: {
      reply: '上海是中国最大的城市，以东方明珠和外滩闻名。以下为你标注了上海的主要景点。',
      actions: [
        {
          id: 'action_shanghai_1',
          type: 'FLY_TO',
          data: { center: [121.4737, 31.2304], zoom: 12 },
          metadata: { animate: true }
        },
        {
          id: 'action_shanghai_2',
          type: 'MARKER',
          data: { coordinates: [121.4997, 31.2397], markerType: 'dom', color: '#ef4444', size: 20 },
          popup: { title: '东方明珠', description: '上海标志性建筑' },
          label: { text: '东方明珠', color: '#374151', fontSize: 13, fontWeight: '600' },
          metadata: { animate: true }
        }
      ]
    }
  },
  {
    id: 'reset',
    patterns: ['重置', '复位', '回到默认'],
    response: {
      reply: '地图已重置到默认视图。',
      actions: [
        {
          id: 'action_reset',
          type: 'RESET_MAP',
          data: {},
          metadata: { animate: true }
        }
      ]
    }
  },
  {
    id: 'clear',
    patterns: ['清除', '清空', '删除标注'],
    response: {
      reply: '已清除地图上所有标注和图层。',
      actions: [
        {
          id: 'action_clear',
          type: 'CLEAR_LAYERS',
          data: {},
          metadata: {}
        }
      ]
    }
  }
]
