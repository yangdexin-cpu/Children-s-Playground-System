<template>
  <div id="app">
    <header class="app-header">
      <router-link to="/" class="logo">
        <span class="logo-icon">🌙</span>
        <span class="logo-text">童趣星球</span>
      </router-link>
      <nav class="nav-bar">
        <router-link to="/" class="nav-link" active-class="active">首页</router-link>
        <router-link to="/songs" class="nav-link" active-class="active">🎵 儿歌</router-link>
        <router-link to="/stories" class="nav-link" active-class="active">📖 故事</router-link>
        <router-link to="/classics" class="nav-link" active-class="active">📜 国学</router-link>
        <router-link to="/animation" class="nav-link" active-class="active">🎬 动画</router-link>
      </nav>
    </header>
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>

<style>
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 24px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
}

.logo {
  display: inline-flex;
  align-items: center;
  text-decoration: none;
  padding: 16px 0;
}

.logo-icon {
  font-size: 32px;
  margin-right: 10px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: white;
}

.nav-bar {
  display: flex;
  gap: 8px;
  padding: 8px 0 16px;
  flex-wrap: wrap;
}

.nav-link {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  text-decoration: none;
  border-radius: 25px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.35);
  transform: translateY(-2px);
}

.nav-link.active {
  background: white;
  color: #667eea;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.main-content {
  flex: 1;
  background: #f5f7fa;
}
</style>
