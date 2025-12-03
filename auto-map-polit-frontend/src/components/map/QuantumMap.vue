<template>
  <div class="quantum-map-container">
    <div ref="mapContainer" class="map-wrapper"></div>
    <div class="map-controls">
      <button @click="switchTo2D" :class="{ active: is2D }">2D视图</button>
      <button @click="switchTo3D" :class="{ active: !is2D }">3D视图</button>
      <button @click="toggleFullscreen">全屏</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as THREE from 'three'

const mapContainer = ref<HTMLDivElement | null>(null)
const is2D = ref(true)
const scene = ref<THREE.Scene | null>(null)
const camera = ref<THREE.PerspectiveCamera | null>(null)
const renderer = ref<THREE.WebGLRenderer | null>(null)
const cube = ref<THREE.Mesh | null>(null)

onMounted(() => {
  initMap()
})

onBeforeUnmount(() => {
  if (renderer.value) {
    renderer.value.dispose()
  }
})

const initMap = () => {
  if (!mapContainer.value) return

  // 创建场景
  scene.value = new THREE.Scene()
  scene.value.background = new THREE.Color(0xf0f8ff)

  // 创建相机
  camera.value = new THREE.PerspectiveCamera(
    75,
    mapContainer.value.clientWidth / mapContainer.value.clientHeight,
    0.1,
    1000
  )
  camera.value.position.z = 5

  // 创建渲染器
  renderer.value = new THREE.WebGLRenderer({ antialias: true })
  renderer.value.setSize(
    mapContainer.value.clientWidth,
    mapContainer.value.clientHeight
  )
  mapContainer.value.appendChild(renderer.value.domElement)

  // 添加光源
  const ambientLight = new THREE.AmbientLight(0x404040, 2)
  scene.value.add(ambientLight)

  const directionalLight = new THREE.DirectionalLight(0xffffff, 1)
  directionalLight.position.set(1, 1, 1)
  scene.value.add(directionalLight)

  // 创建一个简单的立方体作为地图元素示例
  const geometry = new THREE.BoxGeometry(1, 1, 1)
  const material = new THREE.MeshPhongMaterial({ 
    color: 0x0066cc,
    transparent: true,
    opacity: 0.8
  })
  cube.value = new THREE.Mesh(geometry, material)
  scene.value.add(cube.value)

  // 添加坐标轴辅助
  const axesHelper = new THREE.AxesHelper(5)
  scene.value.add(axesHelper)

  // 开始渲染循环
  animate()
}

const animate = () => {
  if (!renderer.value || !scene.value || !camera.value) return

  requestAnimationFrame(animate)

  // 旋转立方体
  if (cube.value) {
    cube.value.rotation.x += 0.01
    cube.value.rotation.y += 0.01
  }

  renderer.value.render(scene.value, camera.value)
}

const switchTo2D = () => {
  is2D.value = true
  // 2D视图逻辑
  if (camera.value) {
    camera.value.position.set(0, 0, 5)
    camera.value.lookAt(0, 0, 0)
  }
}

const switchTo3D = () => {
  is2D.value = false
  // 3D视图逻辑
  if (camera.value) {
    camera.value.position.set(3, 3, 3)
    camera.value.lookAt(0, 0, 0)
  }
}

const toggleFullscreen = () => {
  if (!mapContainer.value) return
  
  if (!document.fullscreenElement) {
    mapContainer.value.requestFullscreen().catch(err => {
      console.error(`Error attempting to enable fullscreen: ${err.message}`)
    })
  } else {
    document.exitFullscreen()
  }
}

// 窗口大小变化时调整地图大小
window.addEventListener('resize', () => {
  if (!mapContainer.value || !camera.value || !renderer.value) return
  
  camera.value.aspect = mapContainer.value.clientWidth / mapContainer.value.clientHeight
  camera.value.updateProjectionMatrix()
  renderer.value.setSize(
    mapContainer.value.clientWidth,
    mapContainer.value.clientHeight
  )
})
</script>

<style scoped>
.quantum-map-container {
  width: 100%;
  height: 100%;
  position: relative;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
}

.map-wrapper {
  width: 100%;
  height: 100%;
}

.map-controls {
  position: absolute;
  top: 10px;
  left: 10px;
  z-index: 100;
  display: flex;
  gap: 10px;
}

.map-controls button {
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.map-controls button:hover {
  background: rgba(240, 240, 240, 0.9);
}

.map-controls button.active {
  background: #0066cc;
  color: white;
  border-color: #0066cc;
}
</style>