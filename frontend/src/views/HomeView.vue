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

    <section class="park-info-section">
      <div class="info-card">
        <h2 class="info-title">📢 园区公告</h2>
        <ul class="announcement-list">
          <li v-for="item in announcements" :key="item.id" class="announcement-item">
            <span class="announcement-title">{{ item.title }}：</span>
            <span class="announcement-content">{{ item.content }}</span>
          </li>
        </ul>
      </div>
    </section>

    <section class="park-info-section">
      <div class="info-card">
        <h2 class="info-title">🎪 今日活动</h2>
        <p v-if="loading" class="loading-text">正在加载活动...</p>
        <div v-else class="activity-list">
          <article v-for="item in activities" :key="item.id" class="activity-card">
            <div class="activity-header">
              <h3 class="activity-name">{{ item.name }}</h3>
              <span class="activity-badge" :class="{ full: item.booked >= item.capacity }">
                {{ item.booked >= item.capacity ? '已满' : '可预约' }}
              </span>
            </div>
            <div class="activity-details">
              <div class="detail-item">
                <span class="detail-label">👶 适龄：</span>
                <span class="detail-value">{{ item.ageRange }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">⏰ 时段：</span>
                <span class="detail-value">{{ item.timeSlot }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">👥 名额：</span>
                <span class="detail-value booked-count">
                  <span :class="{ 'full-text': item.booked >= item.capacity }">{{ item.booked }}</span>
                  <span>/</span>
                  <span>{{ item.capacity }}</span>
                </span>
              </div>
            </div>
            <button 
              class="book-btn" 
              :disabled="item.booked >= item.capacity"
              @click="bookActivity(item.id)"
            >
              {{ item.booked >= item.capacity ? '名额已满' : '立即预约' }}
            </button>
          </article>
        </div>
      </div>
    </section>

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
          <li>建议宝贝每次观看电子设备时间不超过30分钟</li>
          <li>保持适当距离，保护宝贝的视力</li>
          <li>家长陪同观看效果更佳哦！</li>
          <li>选择适合宝贝年龄段的内容</li>
        </ul>
      </div>
    </section>

    <div v-if="message" class="message-toast" :class="{ success: isSuccess, error: !isSuccess }">
      {{ message }}
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'

const activities = ref([])
const announcements = ref([])
const loading = ref(false)
const message = ref('')
const isSuccess = ref(false)
let messageTimeout = null

const apiBase = 'http://localhost:8080/api'

const showMessage = (text, success = true) => {
  message.value = text
  isSuccess.value = success
  if (messageTimeout) {
    clearTimeout(messageTimeout)
  }
  messageTimeout = setTimeout(() => {
    message.value = ''
  }, 3000)
}

const loadData = async () => {
  loading.value = true
  try {
    const [actRes, annRes] = await Promise.all([
      fetch(`${apiBase}/activities`),
      fetch(`${apiBase}/announcements`)
    ])
    activities.value = await actRes.json()
    announcements.value = await annRes.json()
  } catch (error) {
    console.error('加载数据失败:', error)
    activities.value = [
      { id: 1, name: '泡泡球池', ageRange: '3-8岁', timeSlot: '09:00-10:00', capacity: 20, booked: 12 },
      { id: 2, name: '亲子手工课', ageRange: '4-10岁', timeSlot: '10:30-11:30', capacity: 15, booked: 9 },
      { id: 3, name: '勇气闯关', ageRange: '6-12岁', timeSlot: '14:00-15:00', capacity: 18, booked: 14 }
    ]
    announcements.value = [
      { id: 1, title: '乐园营业时间', content: '周一到周日 09:00 - 18:00' },
      { id: 2, title: '安全提醒', content: '游玩时请家长全程陪同，穿防滑袜入场。' }
    ]
  } finally {
    loading.value = false
  }
}

const bookActivity = async (id) => {
  message.value = ''
  try {
    const res = await fetch(`${apiBase}/activities/${id}/book`, { 
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    if (!res.ok) {
      const err = await res.json().catch(() => ({}))
      showMessage(err.message || '预约失败，请稍后重试', false)
      return
    }
    const updatedActivity = await res.json()
    const index = activities.value.findIndex(a => a.id === id)
    if (index !== -1) {
      activities.value[index] = updatedActivity
    }
    showMessage('预约成功，快来参加活动吧！', true)
  } catch (error) {
    console.error('预约失败:', error)
    const activity = activities.value.find(a => a.id === id)
    if (activity && activity.booked < activity.capacity) {
      activity.booked++
      showMessage('预约成功（演示模式），快来参加活动吧！', true)
    } else {
      showMessage('预约失败，请稍后重试', false)
    }
  }
}

onMounted(loadData)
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

.park-info-section {
  margin-bottom: 32px;
}

.info-card {
  background: white;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.info-title {
  font-size: 20px;
  color: #2c3e50;
  margin: 0 0 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.announcement-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.announcement-item {
  padding: 12px 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  margin-bottom: 10px;
  transition: all 0.3s ease;
}

.announcement-item:last-child {
  margin-bottom: 0;
}

.announcement-item:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.announcement-title {
  font-weight: 600;
  color: #2c3e50;
}

.announcement-content {
  color: #7f8c8d;
}

.loading-text {
  text-align: center;
  padding: 40px;
  color: #95a5a6;
  font-size: 16px;
}

.activity-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 20px;
}

.activity-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border: 1px solid #e9ecef;
  border-radius: 16px;
  padding: 20px;
  transition: all 0.3s ease;
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.activity-name {
  font-size: 18px;
  color: #2c3e50;
  margin: 0;
}

.activity-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  background: linear-gradient(135deg, #d4edda 0%, #c3e6cb 100%);
  color: #155724;
}

.activity-badge.full {
  background: linear-gradient(135deg, #f8d7da 0%, #f5c6cb 100%);
  color: #721c24;
}

.activity-details {
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #e9ecef;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  font-size: 14px;
  color: #7f8c8d;
  width: 60px;
}

.detail-value {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 500;
}

.booked-count {
  display: flex;
  align-items: center;
  gap: 2px;
}

.full-text {
  color: #e74c3c;
  font-weight: 600;
}

.book-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  background: linear-gradient(135deg, #3f8cff 0%, #2979ff 100%);
  color: white;
  transition: all 0.3s ease;
}

.book-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(63, 140, 255, 0.4);
}

.book-btn:disabled {
  background: linear-gradient(135deg, #bdc3c7 0%, #95a5a6 100%);
  cursor: not-allowed;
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

.message-toast {
  position: fixed;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  padding: 16px 32px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 500;
  z-index: 1000;
  animation: slideUp 0.3s ease;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
}

.message-toast.success {
  background: linear-gradient(135deg, #d4edda 0%, #c3e6cb 100%);
  color: #155724;
  border: 1px solid #a3d9a5;
}

.message-toast.error {
  background: linear-gradient(135deg, #f8d7da 0%, #f5c6cb 100%);
  color: #721c24;
  border: 1px solid #f1aeb5;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}
</style>
