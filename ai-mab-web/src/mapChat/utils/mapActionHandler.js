import mapboxgl from 'mapbox-gl'
import { MAP_CONFIG } from '../data/mockData.js'

let currentMap = null
let activeLayers = []
let activeMarkers = []

export const setMap = (map) => {
  currentMap = map
}

const generateId = () => 'layer_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)

const actionHandlers = {
  FLY_TO: handleFlyTo,
  MARKER: handleMarker,
  POLYLINE: handlePolyline,
  POLYGON: handlePolygon,
  HEATMAP: handleHeatmap,
  TERRAIN_3D: handleTerrain3D,
  CLEAR_LAYERS: handleClearLayers,
  RESET_MAP: handleResetMap,
  RESET: handleResetMap,
  HIDE_ALL: handleHideAll,
  SHOW_ALL: handleShowAll
}

export const executeMapAction = (map, action) => {
  currentMap = map
  const handler = actionHandlers[action.type]
  
  if (handler) {
    return handler(action)
  } else {
    console.warn('Unknown map action type:', action.type)
  }
}

export const executeMapActions = (map, actions) => {
  actions.forEach(action => executeMapAction(map, action))
}

function handleFlyTo(action) {
  const { data = {}, metadata = {} } = action
  const { center, zoom = 12, pitch = 0, bearing = 0 } = data
  const animate = metadata.animate !== false
  
  currentMap.flyTo({
    center,
    zoom,
    pitch,
    bearing,
    duration: animate ? 800 : 0,
    essential: true
  })
}

function handleMarker(action) {
  const { data = {}, metadata = {}, popup, label } = action
  const { 
    coordinates, 
    markerType = 'dom', 
    color = '#2563eb', 
    icon, 
    imageUrl, 
    size = 32, 
    offset 
  } = data
  
  const layerId = generateId()

  let markerElement
  if (markerType === 'image' && imageUrl) {
    markerElement = document.createElement('img')
    markerElement.src = imageUrl
    markerElement.style.width = size + 'px'
    markerElement.style.height = size + 'px'
    markerElement.style.objectFit = 'contain'
  } else if (markerType === 'icon' && icon) {
    markerElement = document.createElement('div')
    markerElement.className = 'custom-marker custom-marker-icon'
    markerElement.innerHTML = icon
    markerElement.style.width = size + 'px'
    markerElement.style.height = size + 'px'
    markerElement.style.display = 'flex'
    markerElement.style.alignItems = 'center'
    markerElement.style.justifyContent = 'center'
    markerElement.style.fontSize = (size * 0.6) + 'px'
  } else {
    markerElement = document.createElement('div')
    markerElement.className = 'custom-marker'
    markerElement.style.width = size + 'px'
    markerElement.style.height = size + 'px'
    markerElement.style.background = color
    markerElement.style.borderRadius = '50%'
    markerElement.style.boxShadow = '0 2px 8px rgba(0,0,0,0.25)'
    markerElement.style.border = '2px solid white'
  }

  if (offset) {
    markerElement.style.transform = `translate(${offset[0]}px, ${offset[1]}px)`
  }

  const marker = new mapboxgl.Marker(markerElement)
    .setLngLat(coordinates)
    .addTo(currentMap)

  activeMarkers.push({ id: layerId, marker })

  if (popup) {
    const popupHtml = buildPopupHtml(popup)
    const mapboxPopup = new mapboxgl.Popup({ 
      offset: popup.offset || 25,
      closeButton: popup.closeButton !== false
    }).setHTML(popupHtml)
    marker.setPopup(mapboxPopup)
  }

  if (label) {
    addLabelToMarker(marker, label)
  }

  return layerId
}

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

function addLabelToMarker(marker, label) {
  const labelEl = document.createElement('div')
  labelEl.className = 'marker-label'
  labelEl.style.position = 'absolute'
  labelEl.style.top = '100%'
  labelEl.style.left = '50%'
  labelEl.style.transform = 'translateX(-50%)'
  labelEl.style.marginTop = '4px'
  labelEl.style.whiteSpace = 'nowrap'
  
  labelEl.textContent = label.text
  
  if (label.color) labelEl.style.color = label.color
  if (label.fontSize) labelEl.style.fontSize = label.fontSize + 'px'
  if (label.fontWeight) labelEl.style.fontWeight = label.fontWeight
  if (label.bgColor) {
    labelEl.style.background = label.bgColor
    labelEl.style.padding = (label.padding || 4) + 'px ' + (label.padding || 8) + 'px'
    labelEl.style.borderRadius = (label.borderRadius || 4) + 'px'
  }
  
  if (label.offset) {
    labelEl.style.marginTop = label.offset[1] + 'px'
  }
  
  marker.getElement().appendChild(labelEl)
}

function handlePolyline(action) {
  const { data = {}, metadata = {} } = action
  const { 
    coordinates, 
    color = '#2563eb', 
    width = 4, 
    opacity = 1, 
    dashArray 
  } = data
  const layerId = generateId()
  const fitBounds = metadata.fitBounds
  const animate = metadata.animate !== false

  if (!currentMap.getSource(layerId)) {
    currentMap.addSource(layerId, {
      type: 'geojson',
      data: {
        type: 'Feature',
        properties: {},
        geometry: {
          type: 'LineString',
          coordinates
        }
      }
    })
  }

  const paint = {
    'line-color': color,
    'line-width': width,
    'line-opacity': opacity
  }
  
  if (dashArray) {
    paint['line-dasharray'] = dashArray
  }

  currentMap.addLayer({
    id: layerId,
    type: 'line',
    source: layerId,
    layout: { 'line-join': 'round', 'line-cap': 'round' },
    paint
  })

  activeLayers.push({ id: layerId, type: 'line' })

  if (fitBounds && coordinates && coordinates.length >= 2) {
    const bounds = coordinates.reduce((b, coord) => {
      return b.extend(coord)
    }, new mapboxgl.LngLatBounds())
    currentMap.fitBounds(bounds, { padding: 80, duration: animate ? 800 : 0 })
  }

  return layerId
}

function handlePolygon(action) {
  const { data = {}, metadata = {} } = action
  const { 
    coordinates, 
    fillColor = 'rgba(37, 99, 235, 0.15)', 
    strokeColor = '#2563eb', 
    strokeWidth = 2, 
    fillOpacity = 0.15, 
    strokeOpacity = 1 
  } = data
  const layerId = generateId()
  const fitBounds = metadata.fitBounds
  const animate = metadata.animate !== false

  if (!currentMap.getSource(layerId)) {
    currentMap.addSource(layerId, {
      type: 'geojson',
      data: {
        type: 'Feature',
        properties: {},
        geometry: {
          type: 'Polygon',
          coordinates
        }
      }
    })
  }

  currentMap.addLayer({
    id: layerId,
    type: 'fill',
    source: layerId,
    paint: {
      'fill-color': fillColor,
      'fill-opacity': fillOpacity,
      'fill-outline-color': strokeColor
    }
  })

  currentMap.addLayer({
    id: layerId + '_stroke',
    type: 'line',
    source: layerId,
    paint: {
      'line-color': strokeColor,
      'line-width': strokeWidth,
      'line-opacity': strokeOpacity
    }
  })

  activeLayers.push({ id: layerId, type: 'fill' })

  if (fitBounds && coordinates && coordinates.length >= 1) {
    const flatCoords = coordinates.reduce((arr, ring) => arr.concat(ring), [])
    if (flatCoords.length >= 4) {
      const bounds = flatCoords.reduce((b, coord) => {
        return b.extend(coord)
      }, new mapboxgl.LngLatBounds())
      currentMap.fitBounds(bounds, { padding: 60, duration: animate ? 800 : 0 })
    }
  }

  return layerId
}

function handleHeatmap(action) {
  const { data = {} } = action
  const { 
    geojson, 
    radius = 20, 
    intensity, 
    minIntensity = 0, 
    maxIntensity = 1, 
    colorScale,
    intensityProperty = 'intensity'
  } = data
  const layerId = generateId()

  if (!currentMap.getSource(layerId)) {
    currentMap.addSource(layerId, { type: 'geojson', data: geojson })
  }

  const paint = {
    'heatmap-weight': ['get', intensityProperty],
    'heatmap-intensity': { stops: [[0, 1], [18, 3]] },
    'heatmap-radius': { stops: [[0, radius], [18, radius * 2]] }
  }

  if (colorScale && colorScale.length >= 2) {
    const stops = []
    for (let i = 0; i < colorScale.length; i++) {
      stops.push(i / (colorScale.length - 1), colorScale[i])
    }
    paint['heatmap-color'] = ['interpolate', ['linear'], ['heatmap-density'], ...stops]
  } else {
    paint['heatmap-color'] = ['interpolate', ['linear'], ['heatmap-density'], 
      0, 'transparent', 
      0.2, '#2196F3', 
      0.4, '#4CAF50', 
      0.6, '#FFEB3B', 
      0.8, '#FF9800', 
      1, '#F44336'
    ]
  }

  currentMap.addLayer({
    id: layerId,
    type: 'heatmap',
    source: layerId,
    maxzoom: 15,
    paint
  })

  activeLayers.push({ id: layerId, type: 'heatmap' })
  return layerId
}

function handleTerrain3D(action) {
  console.log('Mapbox 3D 地形功能当前暂不支持')
}

function handleClearLayers() {
  activeLayers.forEach(layer => {
    try {
      if (currentMap.getLayer(layer.id)) {
        currentMap.removeLayer(layer.id)
      }
      if (layer.type === 'fill' && currentMap.getLayer(layer.id + '_stroke')) {
        currentMap.removeLayer(layer.id + '_stroke')
      }
      if (currentMap.getSource(layer.id)) {
        currentMap.removeSource(layer.id)
      }
    } catch (e) {
      console.error(e)
    }
  })

  activeMarkers.forEach(m => m.marker.remove())
  activeLayers = []
  activeMarkers = []
}

function handleResetMap() {
  handleClearLayers()
  currentMap.flyTo({
    center: MAP_CONFIG.defaultCenter,
    zoom: MAP_CONFIG.defaultZoom,
    pitch: 0,
    bearing: 0,
    duration: 1000
  })
}

function handleHideAll() {
  activeLayers.forEach(layer => {
    try {
      if (currentMap.getLayer(layer.id)) {
        currentMap.setLayoutProperty(layer.id, 'visibility', 'none')
      }
      if (layer.type === 'fill' && currentMap.getLayer(layer.id + '_stroke')) {
        currentMap.setLayoutProperty(layer.id + '_stroke', 'visibility', 'none')
      }
    } catch (e) {
      console.error(e)
    }
  })
  
  activeMarkers.forEach(m => {
    m.marker.getElement().style.display = 'none'
  })
}

function handleShowAll() {
  activeLayers.forEach(layer => {
    try {
      if (currentMap.getLayer(layer.id)) {
        currentMap.setLayoutProperty(layer.id, 'visibility', 'visible')
      }
      if (layer.type === 'fill' && currentMap.getLayer(layer.id + '_stroke')) {
        currentMap.setLayoutProperty(layer.id + '_stroke', 'visibility', 'visible')
      }
    } catch (e) {
      console.error(e)
    }
  })
  
  activeMarkers.forEach(m => {
    m.marker.getElement().style.display = ''
  })
}

export default {
  setMap,
  executeMapAction,
  executeMapActions
}
