<template>
  <footer class="quantum-footer">
    <div class="footer-content">
      <div class="footer-section">
        <h3>量子地理信息中枢</h3>
        <p>基于SpringBoot + Vue3的下一代GIS平台</p>
      </div>
      <div class="footer-section">
        <h4>快捷链接</h4>
        <ul>
          <li><a href="#">用户手册</a></li>
          <li><a href="#">API文档</a></li>
          <li><a href="#">技术支持</a></li>
        </ul>
      </div>
      <div class="footer-section">
        <h4>联系我们</h4>
        <p>邮箱: support@quantum-gis.com</p>
        <p>电话: 400-123-4567</p>
      </div>
    </div>
    <div class="footer-bottom">
      <p>&copy; 2023 量子地理信息中枢. 保留所有权利.</p>
    </div>
  </footer>
</template>

<script setup lang="ts">
// Footer component logic can be added here
</script>

<style scoped>
.quantum-footer {
  background: #34495e;
  color: white;
  padding: 20px 0 0;
}

.footer-content {
  display: flex;
  justify-content: space-around;
  padding: 0 20px 20px;
}

.footer-section h3,
.footer-section h4 {
  margin-bottom: 15px;
}

.footer-section ul {
  list-style: none;
  padding: 0;
}

.footer-section li {
  margin-bottom: 8px;
}

.footer-section a {
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  transition: color 0.3s;
}

.footer-section a:hover {
  color: white;
}

.footer-bottom {
  text-align: center;
  padding: 15px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(0, 0, 0, 0.2);
}
</style>