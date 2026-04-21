<template>
  <div class="animation-container">
    <div class="page-header">
      <div class="header-decoration">
        <span class="deco-star">⭐</span>
        <span class="deco-star">🌟</span>
        <span class="deco-star">✨</span>
      </div>
      <h1>🎬 动画乐园</h1>
      <p class="subtitle">精彩动画，寓教于乐，陪伴宝贝快乐成长</p>
    </div>

    <div class="filters-section">
      <div class="filter-group">
        <span class="filter-label">🎯 分类：</span>
        <div class="filter-buttons">
          <button 
            v-for="cat in categories" 
            :key="cat.value"
            :class="['filter-btn', { active: selectedCategory === cat.value }]"
            @click="selectedCategory = cat.value"
          >
            <span>{{ cat.icon }}</span>
            <span>{{ cat.label }}</span>
          </button>
        </div>
      </div>

      <div class="filter-group">
        <span class="filter-label">⏱ 时长：</span>
        <div class="filter-buttons">
          <button 
            v-for="dur in durations" 
            :key="dur.value"
            :class="['filter-btn', { active: selectedDuration === dur.value }]"
            @click="selectedDuration = dur.value"
          >
            {{ dur.label }}
          </button>
        </div>
      </div>
    </div>

    <div class="featured-section">
      <h2 class="section-title">🌟 今日推荐</h2>
      <div class="featured-card" @click="playAnimation(featuredAnimation)">
        <div class="featured-thumb">
          <div class="thumb-overlay">
            <span class="play-icon">▶</span>
          </div>
          <div class="featured-badge">推荐</div>
          <div class="featured-duration">{{ featuredAnimation.duration }}</div>
        </div>
        <div class="featured-info">
          <h3>{{ featuredAnimation.title }}</h3>
          <p class="featured-desc">{{ featuredAnimation.description }}</p>
          <div class="featured-meta">
            <span class="meta-tag">{{ featuredAnimation.categoryLabel }}</span>
            <span>👁 {{ featuredAnimation.views }}次观看</span>
            <span>⭐ {{ featuredAnimation.rating }}分</span>
          </div>
        </div>
      </div>
    </div>

    <div class="animation-list">
      <h2 class="section-title">
        {{ getCategoryLabel() }}动画
      </h2>
      
      <div v-if="filteredAnimations.length === 0" class="empty-state">
        <span class="empty-icon">🎥</span>
        <p>暂无该类别的动画，请尝试其他筛选条件</p>
      </div>
      
      <div v-else class="animation-grid">
        <div 
          v-for="anim in filteredAnimations" 
          :key="anim.id"
          class="animation-card"
          @click="playAnimation(anim)"
        >
          <div class="animation-thumb">
            <div class="thumb-preview" :style="{ background: anim.thumbColor }">
              <span class="thumb-icon">{{ anim.icon }}</span>
            </div>
            <div class="thumb-overlay">
              <span class="play-btn-small">▶</span>
            </div>
            <div class="duration-badge">{{ anim.duration }}</div>
            <div v-if="anim.isNew" class="new-badge">新</div>
          </div>
          <div class="animation-info">
            <h4 class="animation-title">{{ anim.title }}</h4>
            <div class="animation-tags">
              <span class="tag">{{ anim.categoryLabel }}</span>
              <span class="tag">{{ anim.ageLabel }}</span>
            </div>
            <div class="animation-stats">
              <span>👁 {{ anim.views }}</span>
              <span>⭐ {{ anim.rating }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="currentAnimation" class="player-modal" @click="closePlayer">
      <div class="player-content" @click.stop>
        <div class="player-header">
          <div class="player-thumb" :style="{ background: currentAnimation.thumbColor }">
            <span class="player-icon">{{ currentAnimation.icon }}</span>
            <div class="playing-indicator" :class="{ active: isPlaying }">
              <span class="bar"></span>
              <span class="bar"></span>
              <span class="bar"></span>
              <span class="bar"></span>
            </div>
          </div>
          <div class="player-info">
            <h2>{{ currentAnimation.title }}</h2>
            <div class="player-tags">
              <span class="player-tag">{{ currentAnimation.categoryLabel }}</span>
              <span class="player-tag">{{ currentAnimation.ageLabel }}</span>
              <span class="player-tag">⏱ {{ currentAnimation.duration }}</span>
            </div>
          </div>
        </div>

        <div class="progress-section">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <div class="progress-text">
            <span>{{ formatTime(progressSeconds) }}</span>
            <span>{{ currentAnimation.duration }}</span>
          </div>
        </div>

        <div class="player-controls">
          <button class="control-btn small" @click="prevAnimation">⏮</button>
          <button class="control-btn play" @click="togglePlay">
            {{ isPlaying ? '⏸' : '▶' }}
          </button>
          <button class="control-btn small" @click="nextAnimation">⏭</button>
        </div>

        <div class="animation-description">
          <h4>📖 简介</h4>
          <p>{{ currentAnimation.description }}</p>
          <div class="description-meta">
            <span>👁 {{ currentAnimation.views }}次观看</span>
            <span>⭐ 评分 {{ currentAnimation.rating }}分</span>
            <span>❤️ {{ currentAnimation.likes }}人喜欢</span>
          </div>
        </div>

        <div class="action-buttons">
          <button class="action-btn like" @click="toggleLike">
            {{ isLiked ? '❤️ 已喜欢' : '🤍 喜欢' }}
          </button>
          <button class="action-btn collect">
            ⭐ 收藏
          </button>
          <button class="action-btn share">
            📤 分享
          </button>
        </div>

        <button class="close-btn" @click="closePlayer">✕</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'

const selectedCategory = ref('all')
const selectedDuration = ref('all')
const currentAnimation = ref(null)
const isPlaying = ref(false)
const progressPercent = ref(0)
const progressSeconds = ref(0)
const isLiked = ref(false)
let progressInterval = null

const categories = [
  { value: 'all', label: '全部', icon: '🎬' },
  { value: 'education', label: '启蒙教育', icon: '🎓' },
  { value: 'puzzle', label: '益智动画', icon: '🧩' },
  { value: 'science', label: '趣味科普', icon: '🔬' },
  { value: 'adventure', label: '冒险故事', icon: '🗺️' }
]

const durations = [
  { value: 'all', label: '全部时长' },
  { value: 'short', label: '5分钟内' },
  { value: 'medium', label: '5-15分钟' },
  { value: 'long', label: '15分钟以上' }
]

const animationsData = [
  {
    id: 1,
    title: '认识数字1-10',
    icon: '🔢',
    category: 'education',
    categoryLabel: '启蒙教育',
    age: '0-3',
    ageLabel: '0-3岁',
    duration: '4:30',
    durationType: 'short',
    views: 98760,
    rating: 4.9,
    likes: 15680,
    description: '通过生动有趣的动画，帮助宝贝认识数字1到10，学会数数，培养数学思维。每一个数字都有可爱的小伙伴陪伴，让学习变得简单又快乐！',
    thumbColor: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)',
    isNew: true
  },
  {
    id: 2,
    title: '颜色大冒险',
    icon: '🌈',
    category: 'education',
    categoryLabel: '启蒙教育',
    age: '0-3',
    ageLabel: '0-3岁',
    duration: '6:15',
    durationType: 'medium',
    views: 87650,
    rating: 4.8,
    likes: 12340,
    description: '跟着彩虹小精灵一起探索神奇的颜色世界！认识红、橙、黄、绿、青、蓝、紫，发现生活中美丽的色彩。',
    thumbColor: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)',
    isNew: false
  },
  {
    id: 3,
    title: '形状匹配游戏',
    icon: '🔷',
    category: 'puzzle',
    categoryLabel: '益智动画',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '8:20',
    durationType: 'medium',
    views: 76540,
    rating: 4.7,
    likes: 9870,
    description: '可爱的形状们在寻找它们的家！帮助圆形、方形、三角形找到正确的位置，锻炼宝贝的观察力和逻辑思维能力。',
    thumbColor: 'linear-gradient(135deg, #d299c2 0%, #fef9d7 100%)',
    isNew: true
  },
  {
    id: 4,
    title: '小小侦探找不同',
    icon: '🔍',
    category: 'puzzle',
    categoryLabel: '益智动画',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '12:30',
    durationType: 'medium',
    views: 65430,
    rating: 4.9,
    likes: 8760,
    description: '两幅看起来一样的图片，其实有很多不同之处！和小侦探一起找出所有的不同点，培养敏锐的观察力。',
    thumbColor: 'linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%)',
    isNew: false
  },
  {
    id: 5,
    title: '为什么天会下雨',
    icon: '🌧️',
    category: 'science',
    categoryLabel: '趣味科普',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '7:45',
    durationType: 'medium',
    views: 89760,
    rating: 4.8,
    likes: 11230,
    description: '小云滴的奇妙旅程！了解水变成云、云变成雨的循环过程，用简单有趣的方式解答宝贝对大自然的好奇心。',
    thumbColor: 'linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%)',
    isNew: true
  },
  {
    id: 6,
    title: '恐龙时代',
    icon: '🦖',
    category: 'science',
    categoryLabel: '趣味科普',
    age: '6-9',
    ageLabel: '6-9岁',
    duration: '18:20',
    durationType: 'long',
    views: 123450,
    rating: 4.9,
    likes: 18760,
    description: '穿越时空回到恐龙时代！认识凶猛的霸王龙、长长的梁龙、会飞的翼龙，了解这些史前巨兽的生活习性。',
    thumbColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    isNew: false
  },
  {
    id: 7,
    title: '海底小纵队',
    icon: '🐙',
    category: 'adventure',
    categoryLabel: '冒险故事',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '10:15',
    durationType: 'medium',
    views: 156780,
    rating: 4.9,
    likes: 23450,
    description: '巴克队长带领海底小纵队开启奇妙的海底探险！认识各种海洋生物，学习团队合作精神，每一集都是精彩的冒险。',
    thumbColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    isNew: true
  },
  {
    id: 8,
    title: '太空探险记',
    icon: '🚀',
    category: 'adventure',
    categoryLabel: '冒险故事',
    age: '6-9',
    ageLabel: '6-9岁',
    duration: '22:30',
    durationType: 'long',
    views: 98760,
    rating: 4.8,
    likes: 15670,
    description: '跟着小宇航员一起飞向太空！探索月球、火星和遥远的星系，了解宇宙的奥秘，开启一段精彩的太空冒险之旅。',
    thumbColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    isNew: false
  },
  {
    id: 9,
    title: '字母乐园',
    icon: '🔤',
    category: 'education',
    categoryLabel: '启蒙教育',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '5:30',
    durationType: 'short',
    views: 78960,
    rating: 4.7,
    likes: 10230,
    description: '26个英文字母的欢乐派对！每个字母都有自己的故事和小伙伴，让宝贝在游戏中轻松认识A到Z。',
    thumbColor: 'linear-gradient(135deg, #fdfbfb 0%, #ebedee 100%)',
    isNew: false
  },
  {
    id: 10,
    title: '记忆大师训练营',
    icon: '🧠',
    category: 'puzzle',
    categoryLabel: '益智动画',
    age: '6-9',
    ageLabel: '6-9岁',
    duration: '15:00',
    durationType: 'long',
    views: 54320,
    rating: 4.8,
    likes: 7650,
    description: '有趣的记忆力训练游戏！翻牌配对、物品记忆、数字记忆，多种训练方式帮助宝贝提升记忆力，变得更聪明！',
    thumbColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    isNew: true
  },
  {
    id: 11,
    title: '昆虫世界大探索',
    icon: '🐛',
    category: 'science',
    categoryLabel: '趣味科普',
    age: '3-6',
    ageLabel: '3-6岁',
    duration: '9:45',
    durationType: 'medium',
    views: 67890,
    rating: 4.7,
    likes: 9870,
    description: '走进神奇的昆虫世界！认识勤劳的蜜蜂、美丽的蝴蝶、努力的小蚂蚁，了解这些小生命的有趣习性。',
    thumbColor: 'linear-gradient(135deg, #a8e063 0%, #56ab2f 100%)',
    isNew: false
  },
  {
    id: 12,
    title: '童话王国历险记',
    icon: '🏰',
    category: 'adventure',
    categoryLabel: '冒险故事',
    age: '6-9',
    ageLabel: '6-9岁',
    duration: '25:00',
    durationType: 'long',
    views: 112340,
    rating: 4.9,
    likes: 17890,
    description: '穿越神奇的魔法门，进入童话王国！和童话中的经典角色一起经历刺激的冒险，学会勇敢和智慧。',
    thumbColor: 'linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)',
    isNew: true
  }
]

const featuredAnimation = ref(animationsData[6])

const filteredAnimations = computed(() => {
  return animationsData.filter(anim => {
    const categoryMatch = selectedCategory.value === 'all' || anim.category === selectedCategory.value
    const durationMatch = selectedDuration.value === 'all' || anim.durationType === selectedDuration.value
    return categoryMatch && durationMatch
  })
})

const getCategoryLabel = () => {
  const cat = categories.find(c => c.value === selectedCategory.value)
  return cat ? cat.label : ''
}

const playAnimation = (anim) => {
  currentAnimation.value = anim
  isPlaying.value = true
  progressPercent.value = 0
  progressSeconds.value = 0
  isLiked.value = false
  
  if (progressInterval) clearInterval(progressInterval)
  progressInterval = setInterval(() => {
    if (isPlaying.value && progressPercent.value < 100) {
      progressPercent.value += 0.3
      progressSeconds.value = (progressPercent.value / 100) * 1500
    }
  }, 200)
}

const closePlayer = () => {
  currentAnimation.value = null
  isPlaying.value = false
  if (progressInterval) {
    clearInterval(progressInterval)
    progressInterval = null
  }
  progressPercent.value = 0
  progressSeconds.value = 0
}

const togglePlay = () => {
  isPlaying.value = !isPlaying.value
}

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

const prevAnimation = () => {
  const currentIndex = filteredAnimations.value.findIndex(a => a.id === currentAnimation.value.id)
  const prevIndex = currentIndex > 0 ? currentIndex - 1 : filteredAnimations.value.length - 1
  playAnimation(filteredAnimations.value[prevIndex])
}

const nextAnimation = () => {
  const currentIndex = filteredAnimations.value.findIndex(a => a.id === currentAnimation.value.id)
  const nextIndex = currentIndex < filteredAnimations.value.length - 1 ? currentIndex + 1 : 0
  playAnimation(filteredAnimations.value[nextIndex])
}

const toggleLike = () => {
  isLiked.value = !isLiked.value
  if (isLiked.value && currentAnimation.value) {
    currentAnimation.value.likes++
  } else if (currentAnimation.value) {
    currentAnimation.value.likes--
  }
}

onUnmounted(() => {
  if (progressInterval) {
    clearInterval(progressInterval)
  }
})
</script>

<style scoped>
.animation-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  background: linear-gradient(180deg, #f0f9ff 0%, #e0f2fe 50%, #f0fdf4 100%);
  min-height: calc(100vh - 200px);
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
  position: relative;
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  z-index: 0;
}

.deco-star {
  font-size: 20px;
  margin: 0 8px;
  display: inline-block;
  animation: twinkle 1.5s ease-in-out infinite;
}

.deco-star:nth-child(2) {
  animation-delay: 0.3s;
}

.deco-star:nth-child(3) {
  animation-delay: 0.6s;
}

@keyframes twinkle {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(0.9); }
}

.page-header h1 {
  font-size: 32px;
  color: #0ea5e9;
  margin: 16px 0 8px;
  position: relative;
  z-index: 1;
}

.subtitle {
  font-size: 16px;
  color: #64748b;
  margin: 0;
}

.filters-section {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  padding: 20px 24px;
  margin-bottom: 32px;
  box-shadow: 0 4px 20px rgba(14, 165, 233, 0.1);
}

.filter-group {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.filter-group:last-child {
  margin-bottom: 0;
}

.filter-label {
  font-size: 14px;
  color: #475569;
  margin-right: 12px;
  font-weight: 500;
}

.filter-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 20px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #64748b;
}

.filter-btn:hover {
  border-color: #38bdf8;
  color: #0284c7;
}

.filter-btn.active {
  background: linear-gradient(135deg, #38bdf8 0%, #0ea5e9 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 15px rgba(14, 165, 233, 0.3);
}

.section-title {
  font-size: 22px;
  color: #1e293b;
  margin: 0 0 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.featured-section {
  margin-bottom: 32px;
}

.featured-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 30px rgba(14, 165, 233, 0.15);
  border: 2px solid #bae6fd;
}

.featured-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(14, 165, 233, 0.25);
}

.featured-thumb {
  width: 280px;
  min-height: 180px;
  position: relative;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.thumb-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.featured-card:hover .thumb-overlay {
  opacity: 1;
}

.play-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #0ea5e9;
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.3);
}

.featured-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.featured-duration {
  position: absolute;
  bottom: 12px;
  right: 12px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.featured-info {
  flex: 1;
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.featured-info h3 {
  font-size: 22px;
  color: #1e293b;
  margin: 0 0 12px;
}

.featured-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 16px;
  line-height: 1.6;
}

.featured-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.meta-tag {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  color: #0284c7;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.featured-meta span {
  font-size: 13px;
  color: #64748b;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
}

.empty-icon {
  font-size: 64px;
  display: block;
  margin-bottom: 16px;
}

.empty-state p {
  color: #94a3b8;
  font-size: 16px;
}

.animation-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.animation-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(14, 165, 233, 0.1);
}

.animation-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(14, 165, 233, 0.2);
}

.animation-thumb {
  height: 140px;
  position: relative;
  overflow: hidden;
}

.thumb-preview {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.thumb-icon {
  font-size: 48px;
}

.animation-thumb:hover .thumb-overlay {
  opacity: 1;
}

.play-btn-small {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #0ea5e9;
}

.duration-badge {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
}

.new-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #f43f5e 0%, #e11d48 100%);
  color: white;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 600;
}

.animation-info {
  padding: 12px;
}

.animation-title {
  font-size: 15px;
  color: #1e293b;
  margin: 0 0 8px;
  font-weight: 600;
}

.animation-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.tag {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  color: #0284c7;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 11px;
}

.animation-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #94a3b8;
}

.player-modal {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.player-content {
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 24px;
  max-width: 500px;
  width: 100%;
  position: relative;
  animation: slideUp 0.3s ease;
  overflow: hidden;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.player-header {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.player-thumb {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.player-icon {
  font-size: 40px;
}

.playing-indicator {
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 2px;
  opacity: 0;
}

.playing-indicator.active {
  opacity: 1;
}

.playing-indicator .bar {
  width: 3px;
  height: 12px;
  background: #0ea5e9;
  border-radius: 2px;
  animation: sound 0.6s ease-in-out infinite;
}

.playing-indicator .bar:nth-child(2) {
  animation-delay: 0.1s;
  height: 16px;
}

.playing-indicator .bar:nth-child(3) {
  animation-delay: 0.2s;
  height: 10px;
}

.playing-indicator .bar:nth-child(4) {
  animation-delay: 0.3s;
  height: 14px;
}

@keyframes sound {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(1.5); }
}

.player-info h2 {
  font-size: 20px;
  color: #1e293b;
  margin: 0 0 8px;
}

.player-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.player-tag {
  background: rgba(14, 165, 233, 0.15);
  color: #0284c7;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.progress-section {
  padding: 20px 24px;
}

.progress-bar {
  height: 6px;
  background: #e2e8f0;
  border-radius: 3px;
  margin-bottom: 8px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #38bdf8, #0ea5e9);
  border-radius: 3px;
  transition: width 0.1s ease;
}

.progress-text {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #94a3b8;
}

.player-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  padding: 0 24px 16px;
}

.control-btn {
  border: none;
  background: transparent;
  cursor: pointer;
  padding: 8px;
  transition: transform 0.2s ease;
}

.control-btn:hover {
  transform: scale(1.1);
}

.control-btn.play {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #38bdf8 0%, #0ea5e9 100%);
  border-radius: 50%;
  color: white;
  font-size: 24px;
  box-shadow: 0 4px 20px rgba(14, 165, 233, 0.4);
}

.control-btn.small {
  font-size: 20px;
  color: #64748b;
}

.animation-description {
  padding: 16px 24px;
  background: white;
  margin: 0 16px 16px;
  border-radius: 12px;
}

.animation-description h4 {
  font-size: 14px;
  color: #475569;
  margin: 0 0 8px;
}

.animation-description p {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 12px;
  line-height: 1.6;
}

.description-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #94a3b8;
}

.action-buttons {
  display: flex;
  gap: 12px;
  padding: 0 24px 24px;
}

.action-btn {
  flex: 1;
  padding: 12px 16px;
  border: none;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn.like {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.action-btn.collect {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #b45309;
}

.action-btn.share {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #2563eb;
}

.action-btn:hover {
  transform: translateY(-2px);
}

.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  font-size: 18px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  color: #64748b;
}

.close-btn:hover {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>
