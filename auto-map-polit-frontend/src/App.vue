<template>
  <div class="app-container">
    <QuantumHeader />
    <div class="main-container">
      <QuantumSidebar />
      <main class="content">
        <router-view />
      </main>
    </div>
    <QuantumFooter />
  </div>
</template>

<script setup lang="ts">
import QuantumHeader from '@/components/layout/QuantumHeader.vue'
import QuantumSidebar from '@/components/layout/QuantumSidebar.vue'
import QuantumFooter from '@/components/layout/QuantumFooter.vue'
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.main-container {
  display: flex;
  flex: 1;
}

.content {
  flex: 1;
  padding: 20px;
  background-color: #f5f5f5;
  overflow-y: auto;
}
</style>