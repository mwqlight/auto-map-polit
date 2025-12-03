<template>
  <header class="quantum-header">
    <div class="header-left">
      <div class="logo">
        <span class="logo-icon">🌍</span>
        <span class="logo-text">量子地理信息中枢</span>
      </div>
      <nav class="main-nav">
        <ul>
          <li><a href="#" class="active">驾驶舱</a></li>
          <li><a href="#">数据管理</a></li>
          <li><a href="#">空间分析</a></li>
          <li><a href="#">应用场景</a></li>
          <li><a href="#">AI智能</a></li>
        </ul>
      </nav>
    </div>
    <div class="header-right">
      <div class="search-box">
        <input type="text" placeholder="搜索..." />
        <button>🔍</button>
      </div>
      <div class="user-actions">
        <button class="notification-btn">🔔</button>
        <div class="user-profile">
          <span class="user-avatar">👤</span>
          <span class="user-name">管理员</span>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
// Header component logic can be added here
</script>

<style scoped>
.quantum-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 20px;
  height: 60px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
}

.logo-icon {
  font-size: 24px;
  margin-right: 10px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
}

.main-nav ul {
  display: flex;
  list-style: none;
}

.main-nav li {
  margin-right: 20px;
}

.main-nav a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 16px;
  transition: color 0.3s;
  padding: 8px 12px;
  border-radius: 4px;
}

.main-nav a:hover,
.main-nav a.active {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.header-right {
  display: flex;
  align-items: center;
}

.search-box {
  display: flex;
  margin-right: 20px;
}

.search-box input {
  padding: 8px 12px;
  border: none;
  border-radius: 4px 0 0 4px;
  outline: none;
}

.search-box button {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 0 4px 4px 0;
  padding: 8px 12px;
  cursor: pointer;
  color: white;
}

.user-actions {
  display: flex;
  align-items: center;
}

.notification-btn {
  background: none;
  border: none;
  color: white;
  font-size: 20px;
  margin-right: 15px;
  cursor: pointer;
}

.user-profile {
  display: flex;
  align-items: center;
}

.user-avatar {
  font-size: 20px;
  margin-right: 8px;
}
</style>