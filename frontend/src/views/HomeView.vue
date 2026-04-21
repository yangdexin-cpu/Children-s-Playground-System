<template>
  <div class="home-container">
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>🎈 欢迎来到童趣星球</h1>
        <p class="welcome-desc">为宝贝们精心打造的儿童乐园，让孩子在欢乐中学习成长！</p>
      </div>
      <div class="welcome-hero">
        <span class="hero-icon">🌟</span>
      </div>
    </div>

    <section class="modules-section">
      <h2 class="section-title">🎮 儿童娱乐天地</h2>
      <div class="modules-grid">
        <router-link to="/songs" class="module-card songs-card">
          <div class="module-icon">🎵</div>
          <h3>儿歌天地</h3>
          <p>精选适合不同年龄段的儿歌，让宝贝在音乐中快乐成长</p>
          <div class="module-tags">
            <span>0-3岁</span>
            <span>3-6岁</span>
            <span>6-9岁</span>
          </div>
        </router-link>

        <router-link to="/stories" class="module-card stories-card">
          <div class="module-icon">📖</div>
          <h3>故事小屋</h3>
          <p>丰富多彩的故事世界，激发宝贝的想象力与创造力</p>
          <div class="module-tags">
            <span>童话故事</span>
            <span>寓言故事</span>
            <span>科普知识</span>
          </div>
        </router-link>

        <router-link to="/classics" class="module-card classics-card">
          <div class="module-icon">📜</div>
          <h3>国学经典</h3>
          <p>传承中华文化，让宝贝在书香中感受国学的魅力</p>
          <div class="module-tags">
            <span>三字经</span>
            <span>弟子规</span>
            <span>古诗词</span>
          </div>
        </router-link>

        <router-link to="/animation" class="module-card animation-card">
          <div class="module-icon">🎬</div>
          <h3>动画乐园</h3>
          <p>精选优质动画内容，寓教于乐，陪伴宝贝快乐成长</p>
          <div class="module-tags">
            <span>启蒙教育</span>
            <span>益智动画</span>
            <span>趣味科普</span>
          </div>
        </router-link>
      </div>
    </section>

    <section class="tips-section">
      <div class="tips-card">
        <h3>💡 温馨提示</h3>
        <ul class="tips-list">
          <li>建议宝贝每次观看时间不超过30分钟</li>
          <li>保持适当距离，保护宝贝的视力</li>
          <li>家长陪同观看效果更佳哦！</li>
          <li>选择适合宝贝年龄段的内容</li>
        </ul>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.home-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-section {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 24px;
  padding: 32px;
  margin-bottom: 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 8px 32px rgba(252, 182, 159, 0.3);
}

.welcome-content h1 {
  font-size: 32px;
  color: #d35400;
  margin: 0 0 12px;
}

.welcome-desc {
  font-size: 18px;
  color: #e67e22;
  margin: 0;
}

.welcome-hero {
  font-size: 80px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.section-title {
  font-size: 28px;
  color: #2c3e50;
  margin: 0 0 24px;
  text-align: center;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.module-card {
  display: flex;
  flex-direction: column;
  padding: 24px;
  border-radius: 20px;
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.module-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255,255,255,0.3) 0%, transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.module-card:hover::before {
  opacity: 1;
}

.module-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.15);
}

.module-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.module-card h3 {
  font-size: 22px;
  margin: 0 0 12px;
}

.module-card p {
  font-size: 14px;
  margin: 0 0 16px;
  flex: 1;
}

.module-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.module-tags span {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.songs-card {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #2c3e50;
}

.songs-card .module-tags span {
  background: rgba(74, 144, 226, 0.2);
  color: #3498db;
}

.stories-card {
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
  color: #5a4a42;
}

.stories-card .module-tags span {
  background: rgba(155, 89, 182, 0.2);
  color: #8e44ad;
}

.classics-card {
  background: linear-gradient(135deg, #f5e6d3 0%, #e8d5b7 100%);
  color: #5d4037;
}

.classics-card .module-tags span {
  background: rgba(139, 90, 43, 0.2);
  color: #8b5a2b;
}

.animation-card {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #d35400;
}

.animation-card .module-tags span {
  background: rgba(243, 156, 18, 0.2);
  color: #f39c12;
}

.tips-section {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  border-radius: 20px;
  padding: 24px;
}

.tips-card h3 {
  font-size: 20px;
  color: #1565c0;
  margin: 0 0 16px;
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  padding: 10px 0;
  padding-left: 24px;
  position: relative;
  color: #1976d2;
  font-size: 15px;
}

.tips-list li::before {
  content: '✨';
  position: absolute;
  left: 0;
}

.tips-list li:not(:last-child) {
  border-bottom: 1px dashed rgba(21, 101, 192, 0.2);
}
</style>
