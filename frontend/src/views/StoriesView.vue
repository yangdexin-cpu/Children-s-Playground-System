<template>
  <div class="stories-container">
    <div class="page-header">
      <h1>📖 故事小屋</h1>
      <p class="subtitle">选择适合宝贝的故事，开启奇妙的阅读之旅</p>
    </div>

    <div class="filters-section">
      <div class="filter-group">
        <h3>👶 选择年龄段</h3>
        <div class="filter-buttons">
          <button 
            v-for="age in ageGroups" 
            :key="age.value"
            :class="['filter-btn', { active: selectedAge === age.value }]"
            @click="selectedAge = age.value"
          >
            <span class="btn-emoji">{{ age.emoji }}</span>
            <span>{{ age.label }}</span>
          </button>
        </div>
      </div>

      <div class="filter-group">
        <h3>🏷️ 选择类别</h3>
        <div class="filter-buttons">
          <button 
            v-for="cat in categories" 
            :key="cat.value"
            :class="['filter-btn', { active: selectedCategory === cat.value }]"
            @click="selectedCategory = cat.value"
          >
            <span class="btn-emoji">{{ cat.emoji }}</span>
            <span>{{ cat.label }}</span>
          </button>
        </div>
      </div>
    </div>

    <div class="stories-list">
      <h3 class="list-title">
        {{ getCategoryLabel() }} - {{ getAgeLabel() }} 故事
      </h3>
      
      <div v-if="filteredStories.length === 0" class="empty-state">
        <span class="empty-icon">📚</span>
        <p>暂无该类别的故事，请尝试其他组合</p>
      </div>
      
      <div v-else class="stories-grid">
        <div 
          v-for="story in filteredStories" 
          :key="story.id"
          class="story-card"
          @click="openStory(story)"
        >
          <div class="story-cover">
            <span class="story-icon">{{ story.icon }}</span>
            <div class="story-badge">{{ story.readTime }}分钟</div>
          </div>
          <div class="story-info">
            <h4 class="story-title">{{ story.title }}</h4>
            <p class="story-desc">{{ story.description }}</p>
            <div class="story-meta">
              <span class="story-age">📋 {{ getAgeText(story.age) }}</span>
              <span class="story-cat">🏷️ {{ getCategoryText(story.category) }}</span>
            </div>
          </div>
          <div class="story-footer">
            <div class="story-stats">
              <span>👁 {{ story.views }}</span>
              <span>❤️ {{ story.likes }}</span>
            </div>
            <button class="read-btn" @click.stop="openStory(story)">
              开始阅读 📖
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="selectedStory" class="story-modal" @click="closeStory">
      <div class="story-modal-content" @click.stop>
        <div class="modal-header">
          <span class="modal-icon">{{ selectedStory.icon }}</span>
          <div class="modal-title-info">
            <h2>{{ selectedStory.title }}</h2>
            <div class="modal-meta">
              <span>⏱ {{ selectedStory.readTime }}分钟阅读</span>
              <span>📋 {{ getAgeText(selectedStory.age) }}</span>
              <span>🏷️ {{ getCategoryText(selectedStory.category) }}</span>
            </div>
          </div>
        </div>
        
        <div class="story-content">
          <p v-for="(para, index) in selectedStory.content" :key="index">
            {{ para }}
          </p>
        </div>
        
        <div class="modal-actions">
          <button class="action-btn like-btn" @click="likeStory">
            ❤️ 喜欢 ({{ selectedStory.likes }})
          </button>
          <button class="action-btn share-btn">
            📤 分享故事
          </button>
        </div>
        
        <button class="close-modal-btn" @click="closeStory">✕</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const selectedAge = ref('all')
const selectedCategory = ref('all')
const selectedStory = ref(null)

const ageGroups = [
  { value: 'all', label: '全部年龄', emoji: '👶' },
  { value: '0-3', label: '0-3岁', emoji: '🍼' },
  { value: '3-6', label: '3-6岁', emoji: '🧸' },
  { value: '6-9', label: '6-9岁', emoji: '🎒' }
]

const categories = [
  { value: 'all', label: '全部类别', emoji: '📚' },
  { value: 'fairy', label: '童话故事', emoji: '🧚' },
  { value: 'fable', label: '寓言故事', emoji: '🦊' },
  { value: 'science', label: '科普知识', emoji: '🔬' },
  { value: 'history', label: '历史故事', emoji: '🏰' }
]

const storiesData = [
  {
    id: 1,
    title: '小白兔和大灰狼',
    icon: '🐰',
    age: '0-3',
    category: 'fairy',
    readTime: 5,
    views: 15680,
    likes: 3240,
    description: '一个关于勇敢和智慧的经典童话，教宝贝学会保护自己',
    content: [
      '在一个阳光明媚的森林里，住着一只可爱的小白兔。',
      '小白兔每天都要去森林里采蘑菇，妈妈告诉它："不要走太远，也不要和陌生人说话。"',
      '有一天，一只大灰狼发现了小白兔，它假装是小白兔的远房亲戚。',
      '但是小白兔记住了妈妈的话，它没有相信大灰狼，而是快速地跑回了家。',
      '从那以后，小白兔更加小心了，它也明白了听父母话的重要性。'
    ]
  },
  {
    id: 2,
    title: '小猴子摘桃子',
    icon: '🐵',
    age: '0-3',
    category: 'fable',
    readTime: 4,
    views: 12340,
    likes: 2560,
    description: '教宝贝学会专注，不要三心二意的可爱故事',
    content: [
      '小猴子下山去玩，它看到一片玉米地，就掰了一个玉米。',
      '走着走着，它又看到了一棵桃树，上面结满了红红的桃子。',
      '小猴子想："桃子比玉米好吃多了！"于是它扔掉了玉米，去摘桃子。',
      '可是，当它抱着桃子往前走时，又看到了一只小兔子在草地上蹦蹦跳跳。',
      '小猴子又把桃子扔掉了，去追小兔子，可是小兔子跑得太快，很快就不见了。',
      '最后，小猴子只能两手空空地回家了。'
    ]
  },
  {
    id: 3,
    title: '小蝌蚪找妈妈',
    icon: '🐸',
    age: '3-6',
    category: 'fairy',
    readTime: 6,
    views: 23450,
    likes: 5670,
    description: '一个关于亲情和成长的温馨故事，让宝贝感受母爱',
    content: [
      '池塘里，一群小蝌蚪出生了，它们游来游去，却不知道妈妈在哪里。',
      '它们遇到了鲤鱼妈妈，鲤鱼妈妈说："你们的妈妈有四条腿，你们到前面去找吧。"',
      '小蝌蚪游啊游，看到了乌龟，乌龟有四条腿，它们以为找到了妈妈。',
      '乌龟笑着说："我不是你们的妈妈，你们的妈妈头顶上有两只大眼睛，你们到前面去找吧。"',
      '最后，小蝌蚪终于找到了真正的妈妈——青蛙妈妈。',
      '小蝌蚪们高兴极了，它们也慢慢长出了四条腿，变成了小青蛙。'
    ]
  },
  {
    id: 4,
    title: '龟兔赛跑',
    icon: '🐢',
    age: '3-6',
    category: 'fable',
    readTime: 5,
    views: 19870,
    likes: 4320,
    description: '经典的伊索寓言，教会宝贝谦虚和坚持的重要性',
    content: [
      '兔子跑得很快，乌龟爬得很慢。兔子嘲笑乌龟说："我们来比赛吧，你肯定赢不了我！"',
      '比赛开始了，兔子一下子就跑得不见了踪影，而乌龟一步一步慢慢往前爬。',
      '兔子跑到半路上，觉得乌龟肯定追不上，就躺在树下睡着了。',
      '乌龟虽然爬得慢，但它一直不停地前进。当兔子醒来时，乌龟已经快到终点了。',
      '兔子拼命追赶，但已经来不及了。乌龟最终赢得了比赛！',
      '这个故事告诉我们：不要骄傲自大，坚持就是胜利！'
    ]
  },
  {
    id: 5,
    title: '为什么天空是蓝色的',
    icon: '🌎',
    age: '6-9',
    category: 'science',
    readTime: 8,
    views: 16780,
    likes: 3890,
    description: '有趣的科普故事，解答宝贝对大自然的好奇',
    content: [
      '小明问爸爸："为什么天空是蓝色的，而不是其他颜色呢？"',
      '爸爸笑着回答："这是一个很好的问题！其实，太阳光是由七种颜色组成的，分别是红、橙、黄、绿、蓝、靛、紫。"',
      '"当太阳光进入地球大气层时，会遇到空气中的微小尘埃和水滴。"',
      '"蓝色的光波长比较短，容易被散射，所以我们看到的天空就是蓝色的。"',
      '"而在日出和日落时，太阳光要穿过更厚的大气层，蓝色光被散射掉了，所以我们能看到红色和橙色的天空。"',
      '小明听了很高兴，原来大自然里有这么多有趣的秘密！'
    ]
  },
  {
    id: 6,
    title: '司马光砸缸',
    icon: '🏯',
    age: '6-9',
    category: 'history',
    readTime: 7,
    views: 14560,
    likes: 3450,
    description: '中国历史上的智慧故事，教会宝贝遇到问题要冷静思考',
    content: [
      '司马光是中国古代一位非常聪明的孩子。有一天，他和小伙伴们在花园里玩耍。',
      '花园里有一个很大的水缸，里面装满了水。一个小朋友爬上去玩，不小心掉进了水缸里。',
      '其他小朋友都吓坏了，有的哭，有的跑去找大人。',
      '司马光却没有慌，他环顾四周，看到了一块大石头。',
      '他搬起石头，用力砸向水缸。"砰！"水缸被砸破了，水都流了出来。',
      '掉进水里的小朋友得救了！',
      '大家都夸司马光聪明，遇到事情能冷静思考。'
    ]
  },
  {
    id: 7,
    title: '三只小猪',
    icon: '🐷',
    age: '3-6',
    category: 'fairy',
    readTime: 7,
    views: 28900,
    likes: 6780,
    description: '经典的西方童话，教宝贝勤劳和认真的重要性',
    content: [
      '猪妈妈有三个孩子，老大、老二和老三。它们长大了，妈妈让它们各自盖房子。',
      '老大很懒，用茅草很快盖了一间房子。老二用木头盖了一间。老三很勤劳，用砖头盖了一间坚固的房子。',
      '有一天，大灰狼来了。它吹了一口气，老大的茅草房就倒了。老大跑到老二家。',
      '大灰狼又用力撞了一下，老二的木房子也倒了。两只小猪跑到老三家。',
      '大灰狼用尽全力吹和撞，但老三的砖房子纹丝不动。',
      '最后，大灰狼想从烟囱爬进去，却掉进了老三准备好的热水锅里。',
      '从此，三只小猪过上了安全幸福的生活。'
    ]
  },
  {
    id: 8,
    title: '蚂蚁和蝈蝈',
    icon: '🐜',
    age: '3-6',
    category: 'fable',
    readTime: 5,
    views: 17890,
    likes: 4120,
    description: '教宝贝勤劳和储蓄的重要性，不要贪图享乐',
    content: [
      '夏天来了，蚂蚁们忙着搬运粮食，准备过冬。',
      '蝈蝈们却在唱歌跳舞，嘲笑着蚂蚁："这么热的天，还工作？快来玩呀！"',
      '蚂蚁回答："我们要为冬天准备粮食，冬天来了就找不到食物了。"',
      '蝈蝈不以为然，继续享受着夏天的快乐。',
      '冬天很快来了，寒风刺骨，大雪覆盖了大地。',
      '蝈蝈们找不到食物，又冷又饿。它们来到蚂蚁家门口，请求帮助。',
      '蚂蚁们拿出储存的粮食，告诉蝈蝈："勤劳才能过上好日子，享乐要在劳动之后。"'
    ]
  },
  {
    id: 9,
    title: '恐龙为什么会灭绝',
    icon: '🦖',
    age: '6-9',
    category: 'science',
    readTime: 10,
    views: 21340,
    likes: 4890,
    description: '探索史前世界的奥秘，了解恐龙的生活和灭绝',
    content: [
      '很久以前，地球上生活着一种巨大的动物——恐龙。它们统治了地球长达一亿六千万年。',
      '可是，大约六千五百万年前，恐龙突然全部消失了。这是为什么呢？',
      '科学家们提出了很多猜测。最流行的一种说法是，一颗巨大的小行星撞击了地球。',
      '撞击产生了巨大的尘埃云，挡住了阳光。植物无法进行光合作用，很多都死亡了。',
      '食草恐龙没有了食物，纷纷饿死。食肉恐龙也因为没有猎物而灭绝。',
      '还有其他的猜测，比如火山爆发、气候变化等。',
      '虽然恐龙灭绝了，但它们的后代——鸟类，仍然在今天的天空中飞翔！'
    ]
  },
  {
    id: 10,
    title: '曹冲称象',
    icon: '🐘',
    age: '6-9',
    category: 'history',
    readTime: 6,
    views: 18760,
    likes: 4230,
    description: '又一个中国古代神童的故事，学会换个角度思考问题',
    content: [
      '三国时期，孙权送给曹操一头大象。曹操想知道这头大象有多重。',
      '大臣们纷纷献计：有的说要造一杆巨大的秤，有的说要把大象切成小块来称。',
      '曹操的小儿子曹冲站了出来，说："我有一个好办法！"',
      '曹冲让人们把大象赶到一艘大船上，在船身下沉的地方做了个记号。',
      '然后把大象赶回岸上，再往船上装石头，直到船下沉到刚才的记号处。',
      '最后，称出所有石头的重量，加起来就是大象的重量了！',
      '大家都夸曹冲聪明，年纪小小却能想出这么好的办法。'
    ]
  }
]

const filteredStories = computed(() => {
  return storiesData.filter(story => {
    const ageMatch = selectedAge.value === 'all' || story.age === selectedAge.value
    const categoryMatch = selectedCategory.value === 'all' || story.category === selectedCategory.value
    return ageMatch && categoryMatch
  })
})

const getAgeLabel = () => {
  const age = ageGroups.find(a => a.value === selectedAge.value)
  return age ? age.label : ''
}

const getCategoryLabel = () => {
  const cat = categories.find(c => c.value === selectedCategory.value)
  return cat ? cat.label : ''
}

const getAgeText = (age) => {
  const found = ageGroups.find(a => a.value === age)
  return found ? found.label : ''
}

const getCategoryText = (category) => {
  const found = categories.find(c => c.value === category)
  return found ? found.label : ''
}

const openStory = (story) => {
  selectedStory.value = story
}

const closeStory = () => {
  selectedStory.value = null
}

const likeStory = () => {
  if (selectedStory.value) {
    selectedStory.value.likes++
  }
}
</script>

<style scoped>
.stories-container {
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
  color: #8e44ad;
  margin: 0 0 8px;
}

.subtitle {
  font-size: 16px;
  color: #7f8c8d;
  margin: 0;
}

.filters-section {
  background: linear-gradient(135deg, #faf5ff 0%, #f3e8ff 100%);
  border-radius: 20px;
  padding: 24px;
  margin-bottom: 32px;
}

.filter-group {
  margin-bottom: 20px;
}

.filter-group:last-child {
  margin-bottom: 0;
}

.filter-group h3 {
  font-size: 16px;
  color: #6b46c1;
  margin: 0 0 12px;
}

.filter-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border: none;
  border-radius: 25px;
  background: white;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(107, 70, 193, 0.1);
}

.filter-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(107, 70, 193, 0.2);
}

.filter-btn.active {
  background: linear-gradient(135deg, #a78bfa 0%, #8b5cf6 100%);
  color: white;
}

.btn-emoji {
  font-size: 18px;
}

.list-title {
  font-size: 20px;
  color: #34495e;
  margin: 0 0 20px;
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
  color: #95a5a6;
  font-size: 16px;
}

.stories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.story-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
}

.story-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(139, 92, 246, 0.2);
}

.story-cover {
  height: 120px;
  background: linear-gradient(135deg, #ddd6fe 0%, #c4b5fd 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.story-icon {
  font-size: 56px;
}

.story-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(139, 92, 246, 0.9);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.story-info {
  padding: 16px;
}

.story-title {
  font-size: 18px;
  color: #2c3e50;
  margin: 0 0 8px;
}

.story-desc {
  font-size: 14px;
  color: #7f8c8d;
  margin: 0 0 12px;
  line-height: 1.5;
}

.story-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #8b5cf6;
}

.story-footer {
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.story-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #95a5a6;
}

.read-btn {
  background: linear-gradient(135deg, #a78bfa 0%, #8b5cf6 100%);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.read-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.4);
}

.story-modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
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

.story-modal-content {
  background: white;
  border-radius: 24px;
  max-width: 700px;
  max-height: 85vh;
  overflow-y: auto;
  position: relative;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.modal-header {
  background: linear-gradient(135deg, #ddd6fe 0%, #c4b5fd 100%);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.modal-icon {
  font-size: 48px;
}

.modal-title-info h2 {
  font-size: 24px;
  color: #4c1d95;
  margin: 0 0 8px;
}

.modal-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #7c3aed;
}

.story-content {
  padding: 24px;
  font-size: 16px;
  line-height: 2;
  color: #2c3e50;
}

.story-content p {
  margin: 0 0 16px;
  text-indent: 2em;
}

.story-content p:last-child {
  margin-bottom: 0;
}

.modal-actions {
  padding: 16px 24px;
  border-top: 1px solid #e5e7eb;
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.like-btn {
  background: linear-gradient(135deg, #fecaca 0%, #fca5a5 100%);
  color: #dc2626;
}

.share-btn {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #2563eb;
}

.action-btn:hover {
  transform: translateY(-2px);
}

.close-modal-btn {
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
}

.close-modal-btn:hover {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>
