<template>
  <div class="songs-container">
    <div class="page-header">
      <h1>🎵 儿歌天地</h1>
      <p class="subtitle">选择适合宝贝年龄段的儿歌，让音乐陪伴成长</p>
    </div>

    <div class="age-selector">
      <h3>👶 选择年龄段</h3>
      <div class="age-buttons">
        <button 
          v-for="age in ageGroups" 
          :key="age.value"
          :class="['age-btn', { active: selectedAge === age.value }]"
          @click="selectAge(age.value)"
        >
          <span class="age-emoji">{{ age.emoji }}</span>
          <span class="age-label">{{ age.label }}</span>
        </button>
      </div>
    </div>

    <div class="songs-list">
      <h3 class="list-title">
        {{ selectedAge === '0-3' ? '🍼 0-3岁儿歌' : selectedAge === '3-6' ? '🧸 3-6岁儿歌' : '🎒 6-9岁儿歌' }}
      </h3>
      <div class="songs-grid">
        <div 
          v-for="song in filteredSongs" 
          :key="song.id"
          class="song-card"
          @click="playSong(song)"
        >
          <div class="song-cover">
            <span class="song-icon">{{ song.icon }}</span>
            <div class="play-overlay">
              <span class="play-btn">▶</span>
            </div>
          </div>
          <div class="song-info">
            <h4 class="song-title">{{ song.title }}</h4>
            <p class="song-category">{{ song.category }}</p>
            <div class="song-stats">
              <span class="duration">⏱ {{ song.duration }}</span>
              <span class="plays">👂 {{ song.plays }}次播放</span>
            </div>
          </div>
          <div class="song-actions">
            <button class="action-btn favorite" @click.stop="toggleFavorite(song)">
              {{ song.isFavorite ? '❤️' : '🤍' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="currentSong" class="player-modal" @click="closePlayer">
      <div class="player-content" @click.stop>
        <div class="player-cover">
          <span class="player-icon">{{ currentSong.icon }}</span>
        </div>
        <h2 class="player-title">{{ currentSong.title }}</h2>
        <p class="player-category">{{ currentSong.category }}</p>
        
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        </div>
        
        <div class="player-controls">
          <button class="control-btn" @click="prevSong">⏮</button>
          <button class="control-btn play" @click="togglePlay">
            {{ isPlaying ? '⏸' : '▶' }}
          </button>
          <button class="control-btn" @click="nextSong">⏭</button>
        </div>
        
        <button class="close-btn" @click="closePlayer">✕</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'

const selectedAge = ref('0-3')
const currentSong = ref(null)
const isPlaying = ref(false)
const progressPercent = ref(0)
let progressInterval = null

const ageGroups = [
  { value: '0-3', label: '0-3岁', emoji: '🍼' },
  { value: '3-6', label: '3-6岁', emoji: '🧸' },
  { value: '6-9', label: '6-9岁', emoji: '🎒' }
]

const songsData = [
  { id: 1, title: '小星星', category: '经典儿歌', icon: '⭐', age: '0-3', duration: '2:30', plays: 12580, isFavorite: false },
  { id: 2, title: '两只老虎', category: '经典儿歌', icon: '🐯', age: '0-3', duration: '1:45', plays: 9870, isFavorite: false },
  { id: 3, title: '数鸭子', category: '启蒙教育', icon: '🦆', age: '0-3', duration: '3:10', plays: 8540, isFavorite: false },
  { id: 4, title: '找朋友', category: '社交启蒙', icon: '👫', age: '0-3', duration: '2:20', plays: 7230, isFavorite: false },
  { id: 5, title: '小兔子乖乖', category: '安全启蒙', icon: '🐰', age: '0-3', duration: '2:15', plays: 10340, isFavorite: false },
  { id: 6, title: '拔萝卜', category: '合作精神', icon: '🥕', age: '0-3', duration: '3:05', plays: 6780, isFavorite: false },
  
  { id: 7, title: '世上只有妈妈好', category: '亲情教育', icon: '👩‍👧', age: '3-6', duration: '2:50', plays: 15680, isFavorite: false },
  { id: 8, title: '小燕子', category: '自然认知', icon: '🐦', age: '3-6', duration: '2:40', plays: 11230, isFavorite: false },
  { id: 9, title: '虫儿飞', category: '温馨陪伴', icon: '🪲', age: '3-6', duration: '3:20', plays: 9870, isFavorite: false },
  { id: 10, title: '小毛驴', category: '幽默趣味', icon: '🐴', age: '3-6', duration: '2:25', plays: 8450, isFavorite: false },
  { id: 11, title: '采蘑菇的小姑娘', category: '劳动教育', icon: '🍄', age: '3-6', duration: '3:15', plays: 7890, isFavorite: false },
  { id: 12, title: '卖报歌', category: '历史故事', icon: '📰', age: '3-6', duration: '2:05', plays: 6540, isFavorite: false },
  
  { id: 13, title: '让我们荡起双桨', category: '经典校园', icon: '🚣', age: '6-9', duration: '3:45', plays: 18920, isFavorite: false },
  { id: 14, title: '听妈妈讲那过去的事情', category: '亲情教育', icon: '🌙', age: '6-9', duration: '4:20', plays: 12340, isFavorite: false },
  { id: 15, title: '童年', category: '成长回忆', icon: '🎈', age: '6-9', duration: '3:50', plays: 15670, isFavorite: false },
  { id: 16, title: '蜗牛与黄鹂鸟', category: '励志教育', icon: '🐌', age: '6-9', duration: '2:55', plays: 9870, isFavorite: false },
  { id: 17, title: '春天在哪里', category: '季节认知', icon: '🌸', age: '6-9', duration: '2:40', plays: 11230, isFavorite: false },
  { id: 18, title: '歌声与微笑', category: '乐观教育', icon: '😊', age: '6-9', duration: '3:00', plays: 8760, isFavorite: false }
]

const filteredSongs = computed(() => {
  return songsData.filter(song => song.age === selectedAge.value)
})

const selectAge = (age) => {
  selectedAge.value = age
}

const playSong = (song) => {
  currentSong.value = song
  isPlaying.value = true
  progressPercent.value = 0
  
  if (progressInterval) clearInterval(progressInterval)
  progressInterval = setInterval(() => {
    if (progressPercent.value < 100) {
      progressPercent.value += 0.5
    } else {
      nextSong()
    }
  }, 500)
}

const closePlayer = () => {
  currentSong.value = null
  isPlaying.value = false
  if (progressInterval) {
    clearInterval(progressInterval)
    progressInterval = null
  }
  progressPercent.value = 0
}

const togglePlay = () => {
  isPlaying.value = !isPlaying.value
}

const prevSong = () => {
  const currentIndex = filteredSongs.value.findIndex(s => s.id === currentSong.value.id)
  const prevIndex = currentIndex > 0 ? currentIndex - 1 : filteredSongs.value.length - 1
  playSong(filteredSongs.value[prevIndex])
}

const nextSong = () => {
  const currentIndex = filteredSongs.value.findIndex(s => s.id === currentSong.value.id)
  const nextIndex = currentIndex < filteredSongs.value.length - 1 ? currentIndex + 1 : 0
  playSong(filteredSongs.value[nextIndex])
}

const toggleFavorite = (song) => {
  song.isFavorite = !song.isFavorite
}

onUnmounted(() => {
  if (progressInterval) {
    clearInterval(progressInterval)
  }
})
</script>

<style scoped>
.songs-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 32px;
  color: #e91e63;
  margin: 0 0 8px;
}

.subtitle {
  font-size: 16px;
  color: #7f8c8d;
  margin: 0;
}

.age-selector {
  background: linear-gradient(135deg, #fff5f7 0%, #fce4ec 100%);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 32px;
}

.age-selector h3 {
  font-size: 18px;
  color: #c2185b;
  margin: 0 0 16px;
}

.age-buttons {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.age-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 32px;
  border: none;
  border-radius: 16px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(233, 30, 99, 0.1);
}

.age-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(233, 30, 99, 0.2);
}

.age-btn.active {
  background: linear-gradient(135deg, #f48fb1 0%, #f06292 100%);
  color: white;
}

.age-emoji {
  font-size: 32px;
  margin-bottom: 8px;
}

.age-label {
  font-size: 14px;
  font-weight: 600;
}

.list-title {
  font-size: 20px;
  color: #34495e;
  margin: 0 0 20px;
}

.songs-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.song-card {
  background: white;
  border-radius: 16px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: relative;
}

.song-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(233, 30, 99, 0.15);
}

.song-cover {
  width: 70px;
  height: 70px;
  background: linear-gradient(135deg, #fce4ec 0%, #f8bbd9 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.song-icon {
  font-size: 36px;
}

.play-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.song-card:hover .play-overlay {
  opacity: 1;
}

.play-btn {
  color: white;
  font-size: 24px;
}

.song-info {
  flex: 1;
}

.song-title {
  font-size: 16px;
  color: #2c3e50;
  margin: 0 0 4px;
}

.song-category {
  font-size: 13px;
  color: #e91e63;
  margin: 0 0 8px;
}

.song-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #95a5a6;
}

.song-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.action-btn {
  border: none;
  background: transparent;
  font-size: 20px;
  cursor: pointer;
  padding: 4px;
  transition: transform 0.2s ease;
}

.action-btn:hover {
  transform: scale(1.2);
}

.player-modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.player-content {
  background: linear-gradient(135deg, #fff 0%, #fce4ec 100%);
  border-radius: 24px;
  padding: 40px;
  text-align: center;
  position: relative;
  min-width: 320px;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.player-cover {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #f48fb1 0%, #ec407a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
}

.player-icon {
  font-size: 56px;
}

.player-title {
  font-size: 24px;
  color: #2c3e50;
  margin: 0 0 8px;
}

.player-category {
  font-size: 14px;
  color: #e91e63;
  margin: 0 0 24px;
}

.progress-bar {
  height: 6px;
  background: rgba(233, 30, 99, 0.2);
  border-radius: 3px;
  margin-bottom: 24px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #f48fb1, #ec407a);
  border-radius: 3px;
  transition: width 0.1s ease;
}

.player-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
}

.control-btn {
  border: none;
  background: transparent;
  font-size: 28px;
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
  background: linear-gradient(135deg, #f48fb1 0%, #ec407a 100%);
  border-radius: 50%;
  color: white;
  font-size: 24px;
  box-shadow: 0 4px 15px rgba(233, 30, 99, 0.3);
}

.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  border: none;
  background: rgba(0, 0, 0, 0.1);
  font-size: 18px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: rgba(0, 0, 0, 0.2);
}
</style>
