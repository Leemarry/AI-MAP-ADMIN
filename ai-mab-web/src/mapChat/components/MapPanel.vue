<template>
  <div class="map-panel" ref="mapContainerRef"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import mapboxgl from 'mapbox-gl'
import { MAP_CONFIG, setMap, executeMapActions } from '../index.js'

mapboxgl.accessToken = MAP_CONFIG.accessToken

const mapContainerRef = ref(null)
let map = null
let isMapLoaded = false
let pendingActions = []

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.remove()
    map = null
  }
})

const initMap = () => {
  map = new mapboxgl.Map({
    container: mapContainerRef.value,
    style: MAP_CONFIG.style,
    center: MAP_CONFIG.defaultCenter,
    zoom: MAP_CONFIG.defaultZoom,
    minZoom: MAP_CONFIG.minZoom,
    maxZoom: MAP_CONFIG.maxZoom
  })

  map.addControl(new mapboxgl.NavigationControl(), 'top-right')
  map.addControl(new mapboxgl.ScaleControl(), 'bottom-left')

  map.on('load', () => {
    setMap(map)
    isMapLoaded = true
    map.flyTo({
      center: MAP_CONFIG.defaultCenter,
      zoom: MAP_CONFIG.defaultZoom,
      essential: true,
      easing: (t) => 1 - Math.pow(1 - t, 3)
    })
    
    if (pendingActions.length > 0) {
      executeActions(pendingActions)
      pendingActions = []
    }
  })
}

const executeActions = (mapActions) => {
  if (!map || !mapActions || !Array.isArray(mapActions)) return
  
  if (!isMapLoaded) {
    pendingActions = mapActions
    return
  }
  
  executeMapActions(map, mapActions)
}

defineExpose({ executeActions })
</script>

<style scoped>
.map-panel {
  flex: 1;
  height: 100%;
  min-width: 0;
}
</style>
