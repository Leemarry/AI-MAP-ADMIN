/**
 * 高德 AMap 地图操作处理器
 * 将 ChatMapResponse.actions 转换为高德地图 API 调用
 * 从旧 mapbox mapActionHandler.js 迁移而来
 */

// 当前活跃的覆盖物列表，用于统一管理生命周期
let activeOverlays = []

/**
 * 执行单个地图操作
 * @param {AMap.Map} map - 高德地图实例
 * @param {Object} action - 地图动作对象
 */
export const executeMapAction = (map, action) => {
  if (!map || !action) return

  const handlers = {
    FLY_TO: handleFlyTo,
    MARKER: handleMarker,
    POLYLINE: handlePolyline,
    POLYGON: handlePolygon,
    HEATMAP: handleHeatmap,
    RESET_MAP: handleResetMap,
    CLEAR_LAYERS: handleClearLayers,
    HIDE_ALL: handleHideAll,
    SHOW_ALL: handleShowAll
  }

  const handler = handlers[action.type]
  if (handler) {
    handler(map, action)
  } else {
    console.warn('[AMapActionHandler] 未知操作类型:', action.type)
  }
}

/**
 * 批量执行地图操作
 * @param {AMap.Map} map - 高德地图实例
 * @param {Array} actions - 地图动作数组
 */
export const executeMapActions = (map, actions) => {
  if (!map || !actions || !actions.length) return
  actions.forEach(action => executeMapAction(map, action))
}

/**
 * 飞行定位 - 使用 setZoomAndCenter 实现平滑过渡
 */
function handleFlyTo(map, action) {
  const { data = {} } = action
  const { center, zoom = 12 } = data

  if (!center) return

  // 高德使用 setZoomAndCenter 实现飞行定位
  map.setZoomAndCenter(zoom, center, false, 800)
}

/**
 * 标记点 - 使用 AMap.Marker + AMap.InfoWindow
 */
function handleMarker(map, action) {
  const { data = {}, popup, label } = action
  const {
    coordinates,
    color = '#2563eb',
    size = 32
  } = data

  if (!coordinates) return

  // 构建标记点 DOM 元素
  const markerContent = document.createElement('div')
  markerContent.style.width = size + 'px'
  markerContent.style.height = size + 'px'
  markerContent.style.background = color
  markerContent.style.borderRadius = '50%'
  markerContent.style.boxShadow = '0 2px 8px rgba(0,0,0,0.25)'
  markerContent.style.border = '2px solid white'

  const marker = new AMap.Marker({
    position: coordinates,
    content: markerContent,
    offset: new AMap.Pixel(-size / 2, -size / 2)
  })

  map.add(marker)
  activeOverlays.push(marker)

  // 弹窗配置 - 使用 AMap.InfoWindow
  if (popup) {
    const popupHtml = buildPopupHtml(popup)
    const infoWindow = new AMap.InfoWindow({
      content: popupHtml,
      offset: new AMap.Pixel(0, -size / 2 - 5),
      anchor: 'bottom-center'
    })

    // 点击标记点时打开弹窗
    marker.on('click', () => {
      infoWindow.open(map, coordinates)
    })

    activeOverlays.push(infoWindow)
  }

  // 标签配置 - 在标记点下方显示文字
  if (label) {
    const labelMarker = new AMap.Marker({
      position: coordinates,
      content: buildLabelContent(label),
      offset: new AMap.Pixel(0, size / 2 + 4)
    })

    map.add(labelMarker)
    activeOverlays.push(labelMarker)
  }
}

/**
 * 构建弹窗 HTML 内容
 */
function buildPopupHtml(popup) {
  let html = '<div style="padding: 8px 4px; max-width: 300px;">'

  if (popup.title) {
    html += '<h3 style="margin:0 0 8px 0;font-size:14px;font-weight:600;">' + popup.title + '</h3>'
  }

  if (popup.imageUrl) {
    html += '<img src="' + popup.imageUrl + '" style="width:100%;border-radius:6px;margin-bottom:8px;max-height:160px;object-fit:cover;">'
  }

  if (popup.description) {
    html += '<p style="margin:0;font-size:13px;line-height:1.5;">' + popup.description + '</p>'
  }

  html += '</div>'
  return html
}

/**
 * 构建标签 DOM 内容
 */
function buildLabelContent(label) {
  const el = document.createElement('div')
  el.textContent = label.text || ''
  el.style.whiteSpace = 'nowrap'
  el.style.textAlign = 'center'
  el.style.transform = 'translateX(-50%)'

  if (label.color) el.style.color = label.color
  if (label.fontSize) el.style.fontSize = label.fontSize + 'px'
  if (label.fontWeight) el.style.fontWeight = label.fontWeight
  if (label.bgColor) {
    el.style.background = label.bgColor
    el.style.padding = (label.padding || 4) + 'px ' + (label.padding || 8) + 'px'
    el.style.borderRadius = (label.borderRadius || 4) + 'px'
  }

  return el
}

/**
 * 折线 - 使用 AMap.Polyline
 */
function handlePolyline(map, action) {
  const { data = {}, metadata = {} } = action
  const {
    coordinates,
    color = '#2563eb',
    width = 4,
    opacity = 1,
    dashArray
  } = data

  if (!coordinates || coordinates.length < 2) return

  // 高德 Polyline 使用 path 参数
  const polyline = new AMap.Polyline({
    path: coordinates,
    strokeColor: color,
    strokeWeight: width,
    strokeOpacity: opacity,
    strokeStyle: dashArray ? 'dashed' : 'solid',
    strokeDasharray: dashArray || null,
    lineJoin: 'round',
    lineCap: 'round',
    zIndex: 50
  })

  map.add(polyline)
  activeOverlays.push(polyline)

  // 自动适配视野
  if (metadata.fitBounds) {
    map.setFitView([polyline], false, [80, 80, 80, 80])
  }
}

/**
 * 多边形 - 使用 AMap.Polygon
 */
function handlePolygon(map, action) {
  const { data = {}, metadata = {} } = action
  const {
    coordinates,
    fillColor = 'rgba(37, 99, 235, 0.15)',
    strokeColor = '#2563eb',
    strokeWidth = 2,
    fillOpacity = 0.15,
    strokeOpacity = 1
  } = data

  if (!coordinates) return

  // 高德 Polygon 使用 path 参数
  const polygon = new AMap.Polygon({
    path: coordinates,
    fillColor: fillColor.startsWith('rgba') ? fillColor : fillColor,
    fillOpacity: fillOpacity,
    strokeColor: strokeColor,
    strokeWeight: strokeWidth,
    strokeOpacity: strokeOpacity,
    zIndex: 50
  })

  map.add(polygon)
  activeOverlays.push(polygon)

  // 自动适配视野
  if (metadata.fitBounds) {
    map.setFitView([polygon], false, [60, 60, 60, 60])
  }
}

/**
 * 热力图 - 使用 AMap.HeatMap 插件
 */
function handleHeatmap(map, action) {
  const { data = {} } = action
  const {
    geojson,
    radius = 20,
    opacity = 0.8
  } = data

  if (!geojson) return

  // 将 GeoJSON 转换为高德热力图数据格式
  const heatData = convertGeoJsonToHeatData(geojson)

  map.plugin(['AMap.HeatMap'], () => {
    const heatmap = new AMap.HeatMap(map, {
      radius: radius,
      opacity: opacity,
      gradient: {
        0.2: '#2196F3',
        0.4: '#4CAF50',
        0.6: '#FFEB3B',
        0.8: '#FF9800',
        1.0: '#F44336'
      }
    })

    heatmap.setDataSet({
      data: heatData,
      max: 100
    })

    activeOverlays.push(heatmap)
  })
}

/**
 * 将 GeoJSON 转换为高德热力图数据格式
 * 高德热力图需要 [{lng, lat, count}] 格式
 */
function convertGeoJsonToHeatData(geojson) {
  const result = []

  if (geojson.type === 'FeatureCollection' && geojson.features) {
    geojson.features.forEach(feature => {
      if (feature.geometry && feature.geometry.type === 'Point') {
        const coords = feature.geometry.coordinates
        const count = feature.properties?.intensity || feature.properties?.count || 1
        result.push({ lng: coords[0], lat: coords[1], count })
      }
    })
  } else if (Array.isArray(geojson)) {
    geojson.forEach(item => {
      if (item.lng && item.lat) {
        result.push({ lng: item.lng, lat: item.lat, count: item.count || item.intensity || 1 })
      }
    })
  }

  return result
}

/**
 * 重置地图 - 清除覆盖物并恢复初始视野
 */
function handleResetMap(map) {
  handleClearLayers(map)
  map.setZoomAndCenter(11, [116.397428, 39.90923], false, 1000)
}

/**
 * 清除所有图层 - 移除所有活跃覆盖物
 */
function handleClearLayers(map) {
  activeOverlays.forEach(overlay => {
    try {
      if (overlay.close) {
        // InfoWindow 使用 close 方法
        overlay.close()
      }
      map.remove(overlay)
    } catch (e) {
      console.warn('[AMapActionHandler] 移除覆盖物失败:', e)
    }
  })
  activeOverlays = []
}

/**
 * 隐藏所有覆盖物
 */
function handleHideAll(map) {
  activeOverlays.forEach(overlay => {
    try {
      if (overlay.hide) {
        overlay.hide()
      }
    } catch (e) {
      console.warn('[AMapActionHandler] 隐藏覆盖物失败:', e)
    }
  })
}

/**
 * 显示所有覆盖物
 */
function handleShowAll(map) {
  activeOverlays.forEach(overlay => {
    try {
      if (overlay.show) {
        overlay.show()
      }
    } catch (e) {
      console.warn('[AMapActionHandler] 显示覆盖物失败:', e)
    }
  })
}

export default {
  executeMapAction,
  executeMapActions
}
