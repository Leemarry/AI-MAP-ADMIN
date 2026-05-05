<script setup>
import { onMounted, onUnmounted, ref } from "vue";
import AMapLoader from "@amap/amap-jsapi-loader";

let map = null;
const mapContainer = ref(null);

onMounted(() => {
  AMapLoader.load({
    key: "e926705f1b7009596024aacae3c9a040",
    version: "2.0",
    // 预加载热力图插件，供 amap-action-handler 使用
    plugins: ["AMap.HeatMap"],
  })
    .then((AMap) => {
      map = new AMap.Map(mapContainer.value, {
        viewMode: "3D",
        zoom: 11,
        center: [116.397428, 39.90923],
      });
    })
    .catch((e) => {
      console.error("AMap load error:", e);
    });
});

onUnmounted(() => {
  map?.destroy();
});

/**
 * 暴露地图实例给父组件
 * 供 ExpertModeHandler → amap-action-handler 调用地图操作
 */
const getMapInstance = () => {
  return map;
};

defineExpose({
  getMapInstance,
});
</script>

<template>
  <div ref="mapContainer" class="map-container"></div>
</template>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
}
</style>
