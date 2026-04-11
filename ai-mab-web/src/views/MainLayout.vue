<template>
  <div class="main-layout" ref="layoutRef">
    <ChatPanel
      :style="{ width: leftWidth + 'px', minWidth: CHAT_MIN_WIDTH + 'px' }"
      @mapActions="handleMapActions"
    />
    <div
      class="splitter"
      @mousedown="startDrag"
      :class="{ dragging: isDragging }"
    ></div>
    <MapPanel
      ref="mapPanelRef"
      :style="{ minWidth: MAP_MIN_WIDTH + 'px' }"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ChatPanel, MapPanel } from '../mapChat/index.js'

const CHAT_MIN_WIDTH = 360
const CHAT_DEFAULT_WIDTH = 400
const MAP_MIN_WIDTH = CHAT_MIN_WIDTH * 2

const layoutRef = ref(null)
const mapPanelRef = ref(null)
const leftWidth = ref(CHAT_DEFAULT_WIDTH)
const isDragging = ref(false)

let startX = 0
let startWidth = 0
let layoutWidth = 0

const handleMapActions = (mapActions) => {
  if (!mapPanelRef.value || !mapActions) return
  mapPanelRef.value.executeActions(mapActions)
}

const startDrag = (e) => {
  isDragging.value = true
  startX = e.clientX
  startWidth = leftWidth.value
  layoutWidth = layoutRef.value.offsetWidth

  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag)
  document.body.style.userSelect = 'none'
  document.body.style.cursor = 'col-resize'
}

const onDrag = (e) => {
  if (!isDragging.value) return
  const delta = e.clientX - startX
  const newWidth = startWidth + delta

  const maxLeftWidth = layoutWidth - MAP_MIN_WIDTH - 5
  leftWidth.value = Math.max(CHAT_MIN_WIDTH, Math.min(newWidth, maxLeftWidth))
}

const stopDrag = () => {
  isDragging.value = false
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
  document.body.style.userSelect = ''
  document.body.style.cursor = ''
}
</script>

<style scoped>
.main-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.splitter {
  width: 5px;
  background-color: #e5e7eb;
  cursor: col-resize;
  flex-shrink: 0;
  transition: background-color 0.15s;
}

.splitter:hover,
.splitter.dragging {
  background-color: #2563eb;
}
</style>
