<template>
  <div class="classics-container">
    <div class="page-header">
      <h1>📜 国学经典</h1>
      <p class="subtitle">传承中华文化，感受国学魅力，开启宝贝的智慧之旅</p>
    </div>

    <div class="category-section">
      <div class="category-tabs">
        <button 
          v-for="cat in categories" 
          :key="cat.value"
          :class="['category-tab', { active: selectedCategory === cat.value }]"
          @click="selectedCategory = cat.value"
        >
          <span class="tab-icon">{{ cat.icon }}</span>
          <span>{{ cat.label }}</span>
        </button>
      </div>
    </div>

    <div class="books-list">
      <h3 class="list-title">
        {{ getCategoryLabel() }}精选
      </h3>
      
      <div class="books-grid">
        <div 
          v-for="book in filteredBooks" 
          :key="book.id"
          class="book-card"
          @click="openBook(book)"
        >
          <div class="book-cover-wrapper">
            <div class="book-cover" :style="{ background: book.coverColor }">
              <span class="book-icon">{{ book.icon }}</span>
              <div class="book-spine"></div>
            </div>
            <div class="book-shadow"></div>
          </div>
          <div class="book-info">
            <h4 class="book-title">{{ book.title }}</h4>
            <p class="book-author">作者：{{ book.author }}</p>
            <p class="book-desc">{{ book.description }}</p>
            <div class="book-meta">
              <span class="book-tag">{{ book.difficulty }}</span>
              <span class="book-pages">📄 {{ book.pages }}页</span>
              <span class="book-readers">👥 {{ book.readers }}人阅读</span>
            </div>
          </div>
          <div class="book-actions">
            <button class="read-book-btn" @click.stop="openBook(book)">
              开始诵读 📖
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="selectedBook" class="book-modal" @click="closeBook">
      <div class="book-modal-content" @click.stop>
        <div class="book-modal-header">
          <div class="modal-book-cover" :style="{ background: selectedBook.coverColor }">
            <span class="modal-book-icon">{{ selectedBook.icon }}</span>
          </div>
          <div class="modal-book-info">
            <h2>{{ selectedBook.title }}</h2>
            <p class="modal-author">作者：{{ selectedBook.author }}</p>
            <div class="modal-tags">
              <span class="modal-tag">{{ selectedBook.difficulty }}</span>
              <span class="modal-tag">📄 {{ selectedBook.pages }}页</span>
              <span class="modal-tag">👥 {{ selectedBook.readers }}人阅读</span>
            </div>
          </div>
        </div>

        <div class="chapters-nav">
          <h4>📚 目录</h4>
          <div class="chapters-list">
            <button 
              v-for="(chapter, index) in selectedBook.chapters" 
              :key="index"
              :class="['chapter-btn', { active: currentChapter === index }]"
              @click="currentChapter = index"
            >
              第{{ index + 1 }}章 {{ chapter.title }}
            </button>
          </div>
        </div>

        <div class="book-reading-area">
          <div class="chapter-title">
            第{{ currentChapter + 1 }}章：{{ selectedBook.chapters[currentChapter]?.title }}
          </div>
          
          <div class="book-content">
            <p 
              v-for="(line, index) in selectedBook.chapters[currentChapter]?.content" 
              :key="index"
              class="content-line"
            >
              {{ line }}
            </p>
          </div>

          <div class="reading-controls">
            <button class="nav-chapter-btn" @click="prevChapter" :disabled="currentChapter === 0">
              ← 上一章
            </button>
            <span class="chapter-progress">
              第 {{ currentChapter + 1 }} / {{ selectedBook.chapters.length }} 章
            </span>
            <button 
              class="nav-chapter-btn" 
              @click="nextChapter" 
              :disabled="currentChapter >= selectedBook.chapters.length - 1"
            >
              下一章 →
            </button>
          </div>
        </div>

        <button class="close-book-btn" @click="closeBook">✕</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const selectedCategory = ref('all')
const selectedBook = ref(null)
const currentChapter = ref(0)

const categories = [
  { value: 'all', label: '全部经典', icon: '📚' },
  { value: 'enlightenment', label: '启蒙读物', icon: '🎓' },
  { value: 'poetry', label: '诗词歌赋', icon: '🎋' },
  { value: 'ethics', label: '伦理道德', icon: '🏮' },
  { value: 'history', label: '历史典故', icon: '🏯' }
]

const booksData = [
  {
    id: 1,
    title: '三字经',
    icon: '📖',
    author: '王应麟',
    category: 'enlightenment',
    difficulty: '入门级',
    pages: 36,
    readers: 98760,
    description: '中国传统启蒙教材，涵盖人文、历史、哲学、天文地理等知识',
    coverColor: 'linear-gradient(135deg, #d4a574 0%, #c4956a 100%)',
    chapters: [
      {
        title: '人之初',
        content: [
          '人之初，性本善。',
          '性相近，习相远。',
          '苟不教，性乃迁。',
          '教之道，贵以专。',
          '',
          '【译文】',
          '每个人刚出生的时候，本性都是善良的。',
          '这种善良的本性大家都差不多，只是后天所处的环境和所受的教育不同，',
          '人与人之间的习性才产生了巨大的差别。',
          '如果从小不好好教育，善良的本性就会变坏。',
          '教育的方法，最重要的是要专心致志，持之以恒。'
        ]
      },
      {
        title: '昔孟母',
        content: [
          '昔孟母，择邻处。',
          '子不学，断机杼。',
          '窦燕山，有义方。',
          '教五子，名俱扬。',
          '',
          '【译文】',
          '战国时，孟子的母亲为了给孟子创造一个好的学习环境，曾三次搬家。',
          '有一次孟子逃学回家，孟母非常生气，把织布机上的梭子折断了，以此来教育孟子学习要持之以恒。',
          '五代时，燕山人窦禹钧教子有方，',
          '他教育的五个儿子都很有成就，名扬四方。'
        ]
      },
      {
        title: '养不教',
        content: [
          '养不教，父之过。',
          '教不严，师之惰。',
          '子不学，非所宜。',
          '幼不学，老何为。',
          '',
          '【译文】',
          '只是抚养子女，而不好好教育，这是做父亲的过错。',
          '教育学生但不严格要求，这是做老师的懒惰。',
          '小孩子不肯好好学习，是很不应该的。',
          '一个人小时候不好好学习，到老的时候既不懂做人的道理，又无知识，能有什么用呢？'
        ]
      }
    ]
  },
  {
    id: 2,
    title: '弟子规',
    icon: '📜',
    author: '李毓秀',
    category: 'ethics',
    difficulty: '入门级',
    pages: 48,
    readers: 87650,
    description: '教导子弟为人处世、待人接物的规范，是德育教育的经典',
    coverColor: 'linear-gradient(135deg, #8b7355 0%, #6b5344 100%)',
    chapters: [
      {
        title: '总叙',
        content: [
          '弟子规，圣人训。',
          '首孝悌，次谨信。',
          '泛爱众，而亲仁。',
          '有余力，则学文。',
          '',
          '【译文】',
          '《弟子规》这本书，是依据至圣先师孔子的教诲而编成的生活规范。',
          '首先在日常生活中，要做到孝顺父母，友爱兄弟姐妹。',
          '其次在一切日常生活言语行为中要小心谨慎，要讲信用。',
          '和大众相处时要平等博爱，并且亲近有仁德的人，向他学习。',
          '这些都是很重要非做不可的事，如果做了之后，还有多余的时间精力，就应该好好学习六艺等其他有益的学问。'
        ]
      },
      {
        title: '入则孝',
        content: [
          '父母呼，应勿缓。',
          '父母命，行勿懒。',
          '父母教，须敬听。',
          '父母责，须顺承。',
          '',
          '【译文】',
          '父母呼唤，应及时回答，不要慢吞吞地很久才应答。',
          '父母有事交代，要立刻去做，不可拖延或推辞偷懒。',
          '父母教导我们做人处事的道理，是为了我们好，应该恭敬地聆听。',
          '做错了事，父母责备教诫时，应当虚心接受，不可强词夺理，使父母生气、伤心。'
        ]
      }
    ]
  },
  {
    id: 3,
    title: '唐诗三百首',
    icon: '🎋',
    author: '蘅塘退士',
    category: 'poetry',
    difficulty: '提高级',
    pages: 120,
    readers: 156780,
    description: '中国唐代诗歌的精华选集，是学习中国古典诗词的必读之作',
    coverColor: 'linear-gradient(135deg, #7fa650 0%, #5d8a3d 100%)',
    chapters: [
      {
        title: '咏鹅',
        content: [
          '【唐】骆宾王',
          '',
          '鹅，鹅，鹅，',
          '曲项向天歌。',
          '白毛浮绿水，',
          '红掌拨清波。',
          '',
          '【译文】',
          '鹅呀，鹅呀，',
          '弯曲着脖子对着天空歌唱。',
          '洁白的羽毛漂浮在碧绿的水面上，',
          '红红的脚掌拨动着清清的水波。'
        ]
      },
      {
        title: '静夜思',
        content: [
          '【唐】李白',
          '',
          '床前明月光，',
          '疑是地上霜。',
          '举头望明月，',
          '低头思故乡。',
          '',
          '【译文】',
          '明亮的月光洒在床前的地面上，',
          '我起初以为那是地上铺了一层白霜。',
          '我禁不住抬起头来，望着窗外的一轮明月，',
          '不由得低头沉思，想起远方的家乡。'
        ]
      },
      {
        title: '春晓',
        content: [
          '【唐】孟浩然',
          '',
          '春眠不觉晓，',
          '处处闻啼鸟。',
          '夜来风雨声，',
          '花落知多少。',
          '',
          '【译文】',
          '春日里贪睡，不知不觉天已经亮了，',
          '到处都可以听到鸟儿的啼叫声。',
          '想起昨夜一阵风雨声，',
          '不知道打落了多少盛开的花儿。'
        ]
      }
    ]
  },
  {
    id: 4,
    title: '千字文',
    icon: '📕',
    author: '周兴嗣',
    category: 'enlightenment',
    difficulty: '提高级',
    pages: 60,
    readers: 65430,
    description: '由一千个不重复汉字组成的韵文，涵盖天文、地理、自然、社会等知识',
    coverColor: 'linear-gradient(135deg, #c9a959 0%, #a88a3a 100%)',
    chapters: [
      {
        title: '天地玄黄',
        content: [
          '天地玄黄，宇宙洪荒。',
          '日月盈昃，辰宿列张。',
          '寒来暑往，秋收冬藏。',
          '闰余成岁，律吕调阳。',
          '',
          '【译文】',
          '苍天是黑色的，大地是黄色的，宇宙形成于混沌蒙昧的状态中。',
          '太阳升了又落，月亮圆了又缺，星辰布满在无边的太空中。',
          '寒暑循环变换，来了又去，去了又来；秋天收割庄稼，冬天储藏粮食。',
          '积累数年的闰余并成一个月，放在闰年里；古人用六律六吕来调节阴阳。'
        ]
      }
    ]
  },
  {
    id: 5,
    title: '论语',
    icon: '🏮',
    author: '孔子及其弟子',
    category: 'ethics',
    difficulty: '进阶级',
    pages: 180,
    readers: 123450,
    description: '儒家学派的经典著作，记录孔子及其弟子的言行，是中国传统文化的核心',
    coverColor: 'linear-gradient(135deg, #8b6914 0%, #6b4f0e 100%)',
    chapters: [
      {
        title: '学而时习之',
        content: [
          '子曰："学而时习之，不亦说乎？',
          '有朋自远方来，不亦乐乎？',
          '人不知而不愠，不亦君子乎？"',
          '',
          '【译文】',
          '孔子说："学了知识，然后按一定的时间去温习它，不也是高兴的事吗？',
          '有志同道合的朋友从远方来，不也是快乐的事吗？',
          '别人不了解我，我却不怨恨，不也是一个有道德修养的人吗？"'
        ]
      },
      {
        title: '三人行必有我师',
        content: [
          '子曰："三人行，必有我师焉。',
          '择其善者而从之，',
          '其不善者而改之。"',
          '',
          '【译文】',
          '孔子说："几个人一起走路，其中一定有可以做我的老师的人。',
          '我要选择他们的优点来学习，',
          '对于他们的缺点，要对照自己加以改正。"'
        ]
      },
      {
        title: '温故而知新',
        content: [
          '子曰："温故而知新，',
          '可以为师矣。"',
          '',
          '子曰："学而不思则罔，',
          '思而不学则殆。"',
          '',
          '【译文】',
          '孔子说："温习旧的知识，能够从中获得新的理解与体会，',
          '这样就可以做老师了。"',
          '',
          '孔子说："只读书学习而不思考问题，就会迷惑而无所得；',
          '只空想而不读书学习，就会精神疲倦而无所得。"'
        ]
      }
    ]
  },
  {
    id: 6,
    title: '史记故事',
    icon: '🏯',
    author: '司马迁',
    category: 'history',
    difficulty: '进阶级',
    pages: 240,
    readers: 98760,
    description: '中国第一部纪传体通史，记载了从黄帝到汉武帝时期的历史',
    coverColor: 'linear-gradient(135deg, #704214 0%, #54300e 100%)',
    chapters: [
      {
        title: '大禹治水',
        content: [
          '远古时期，洪水泛滥成灾，百姓流离失所。',
          '尧帝先是派鲧去治水，鲧用了九年时间，采用堵的方法，结果洪水反而越来越严重。',
          '后来，舜帝又派鲧的儿子禹继续治水。',
          '禹总结了父亲失败的教训，改用疏导的方法，带领百姓开山凿石，疏通河道。',
          '禹为了治水，三过家门而不入。经过十三年的努力，终于制服了洪水。',
          '禹因为治水有功，后来被推举为部落联盟的首领。',
          '',
          '【启示】',
          '这个故事告诉我们，遇到问题要善于思考，总结经验教训，选择正确的方法。同时也要学习大禹那种公而忘私、坚持不懈的精神。'
        ]
      },
      {
        title: '鸿门宴',
        content: [
          '秦朝末年，刘邦和项羽约定谁先攻入咸阳谁就做关中王。',
          '刘邦先攻破咸阳，项羽非常生气，决定攻打刘邦。',
          '项羽的叔叔项伯和刘邦的谋士张良是好朋友，他连夜去告诉张良，让他赶快逃走。',
          '张良不愿离开刘邦，反而带项伯去见刘邦。刘邦热情地招待项伯，还和项伯结成了儿女亲家。',
          '项伯回去后劝项羽不要攻打刘邦。第二天，刘邦带着张良、樊哙等人到鸿门去见项羽。',
          '在宴会上，项羽的谋士范增多次暗示项羽杀掉刘邦，但项羽犹豫不决。',
          '范增于是叫项庄来舞剑，想趁机杀掉刘邦。项伯也舞剑，用身体掩护刘邦。',
          '最后，刘邦借口上厕所，趁机逃走了。',
          '',
          '【启示】',
          '这个故事告诉我们，在关键时刻要果断决策，不能优柔寡断。同时也要警惕那些表面友好、内心险恶的人。'
        ]
      }
    ]
  }
]

const filteredBooks = computed(() => {
  return booksData.filter(book => {
    return selectedCategory.value === 'all' || book.category === selectedCategory.value
  })
})

const getCategoryLabel = () => {
  const cat = categories.find(c => c.value === selectedCategory.value)
  return cat ? cat.label : ''
}

const openBook = (book) => {
  selectedBook.value = book
  currentChapter.value = 0
}

const closeBook = () => {
  selectedBook.value = null
  currentChapter.value = 0
}

const prevChapter = () => {
  if (currentChapter.value > 0) {
    currentChapter.value--
  }
}

const nextChapter = () => {
  if (selectedBook.value && currentChapter.value < selectedBook.value.chapters.length - 1) {
    currentChapter.value++
  }
}
</script>

<style scoped>
.classics-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  background: linear-gradient(180deg, #faf6ed 0%, #f5efe0 50%, #f0e9d8 100%);
  min-height: calc(100vh - 200px);
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 32px;
  color: #5d4037;
  margin: 0 0 8px;
  font-family: "Microsoft YaHei", serif;
}

.subtitle {
  font-size: 16px;
  color: #8d6e63;
  margin: 0;
}

.category-section {
  background: linear-gradient(135deg, #e8dcc8 0%, #d4c4a8 100%);
  border-radius: 20px;
  padding: 20px 24px;
  margin-bottom: 32px;
  border: 1px solid rgba(139, 90, 43, 0.2);
}

.category-tabs {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: none;
  border-radius: 25px;
  background: rgba(255, 255, 255, 0.7);
  color: #6d4c41;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.category-tab:hover {
  background: white;
  transform: translateY(-2px);
}

.category-tab.active {
  background: linear-gradient(135deg, #8b6914 0%, #6b4f0e 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(139, 105, 20, 0.3);
}

.tab-icon {
  font-size: 18px;
}

.list-title {
  font-size: 20px;
  color: #5d4037;
  margin: 0 0 24px;
  font-family: "Microsoft YaHei", serif;
}

.books-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.book-card {
  background: linear-gradient(135deg, #fff8e7 0%, #fff5dc 100%);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(139, 90, 43, 0.15);
}

.book-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(93, 64, 55, 0.2);
}

.book-cover-wrapper {
  position: relative;
  width: 100px;
  margin: 0 auto 16px;
}

.book-cover {
  width: 100px;
  height: 140px;
  border-radius: 4px 8px 8px 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.1);
}

.book-spine {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 8px;
  background: rgba(0, 0, 0, 0.15);
  border-radius: 4px 0 0 4px;
}

.book-icon {
  font-size: 40px;
}

.book-shadow {
  position: absolute;
  bottom: -8px;
  left: 4px;
  width: 92px;
  height: 8px;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 4px;
}

.book-info {
  text-align: center;
  margin-bottom: 16px;
}

.book-title {
  font-size: 18px;
  color: #4e342e;
  margin: 0 0 8px;
  font-weight: 600;
}

.book-author {
  font-size: 13px;
  color: #8d6e63;
  margin: 0 0 8px;
}

.book-desc {
  font-size: 13px;
  color: #795548;
  margin: 0 0 12px;
  line-height: 1.5;
}

.book-meta {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.book-tag {
  background: linear-gradient(135deg, #d7ccc8 0%, #bcaaa4 100%);
  color: #5d4037;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.book-pages, .book-readers {
  font-size: 12px;
  color: #a1887f;
}

.book-actions {
  margin-top: auto;
  text-align: center;
}

.read-book-btn {
  background: linear-gradient(135deg, #8b6914 0%, #6b4f0e 100%);
  color: #fff8e7;
  border: none;
  padding: 10px 28px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.read-book-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(139, 105, 20, 0.4);
}

.book-modal {
  position: fixed;
  inset: 0;
  background: rgba(62, 39, 35, 0.7);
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

.book-modal-content {
  background: linear-gradient(180deg, #fffaf0 0%, #faf6ed 100%);
  border-radius: 20px;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  border: 2px solid rgba(139, 90, 43, 0.3);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.book-modal-header {
  background: linear-gradient(135deg, #e8dcc8 0%, #d4c4a8 100%);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  border-bottom: 1px solid rgba(139, 90, 43, 0.2);
}

.modal-book-cover {
  width: 80px;
  height: 112px;
  border-radius: 4px 8px 8px 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 3px 3px 0 rgba(0, 0, 0, 0.15);
}

.modal-book-icon {
  font-size: 36px;
}

.modal-book-info h2 {
  font-size: 24px;
  color: #4e342e;
  margin: 0 0 8px;
  font-family: "Microsoft YaHei", serif;
}

.modal-author {
  font-size: 14px;
  color: #8d6e63;
  margin: 0 0 12px;
}

.modal-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.modal-tag {
  background: linear-gradient(135deg, #d7ccc8 0%, #bcaaa4 100%);
  color: #5d4037;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.chapters-nav {
  padding: 20px 24px 0;
}

.chapters-nav h4 {
  font-size: 16px;
  color: #5d4037;
  margin: 0 0 12px;
}

.chapters-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.chapter-btn {
  padding: 8px 16px;
  border: 1px solid rgba(139, 90, 43, 0.3);
  background: rgba(255, 255, 255, 0.8);
  color: #6d4c41;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.chapter-btn:hover {
  border-color: #8b6914;
  background: #fff8e7;
}

.chapter-btn.active {
  background: linear-gradient(135deg, #8b6914 0%, #6b4f0e 100%);
  color: white;
  border-color: transparent;
}

.book-reading-area {
  padding: 0 24px 24px;
}

.chapter-title {
  font-size: 18px;
  color: #4e342e;
  text-align: center;
  padding: 16px 0;
  border-bottom: 1px dashed rgba(139, 90, 43, 0.3);
  margin-bottom: 20px;
  font-weight: 600;
}

.book-content {
  background: linear-gradient(180deg, #fffaf0 0%, #faf6ed 100%);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid rgba(139, 90, 43, 0.15);
}

.content-line {
  font-size: 17px;
  line-height: 2.2;
  color: #3e2723;
  margin: 0;
  text-align: center;
  font-family: "Microsoft YaHei", serif;
}

.content-line:empty {
  height: 12px;
}

.reading-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: linear-gradient(135deg, #e8dcc8 0%, #d4c4a8 100%);
  border-radius: 12px;
}

.nav-chapter-btn {
  padding: 10px 20px;
  border: none;
  background: linear-gradient(135deg, #8b6914 0%, #6b4f0e 100%);
  color: #fff8e7;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.nav-chapter-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 105, 20, 0.3);
}

.nav-chapter-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.chapter-progress {
  font-size: 14px;
  color: #5d4037;
  font-weight: 500;
}

.close-book-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  font-size: 18px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  color: #5d4037;
}

.close-book-btn:hover {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
</style>
