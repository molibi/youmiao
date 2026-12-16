<template>
  <div class="home-page" v-loading="loading" >
    <!-- 1. Hero：左文案，右整幅影像（贴右边缘） -->
    <section class="hero">
      <div class="hero-grid">
        <div class="hero-copy">
          <p class="hero-status">
            <span class="pulse" :class="{ off: !shopOpen }"></span>
            <span>{{ shopOpen ? '今日营业中 · 可预约' : '门店休息中 · 可下单' }}</span>
            <i></i>
            <span class="muted">广州天河 · 猫咪专属护理商城</span>
          </p>

          <h1 class="hero-title">把每一次洗护，<br />都变成猫咪的<em>小假期</em></h1>
          <p class="hero-sub">持证护理师带工具上门，一对一低应激洗护；主粮、零食与清洁好物，从广州天河仓 48 小时内发出。</p>

          <div class="hero-cta">
            <router-link to="/user/services" class="btn btn-primary btn-lg btn-pill">
              预约上门护理
              <el-icon><ArrowRight /></el-icon>
            </router-link>
            <router-link to="/user/products" class="hero-link">
              逛逛猫咪好物
              <el-icon><ArrowRight /></el-icon>
            </router-link>
          </div>

          <ul class="hero-stats">
            <li>
              <strong class="num">3,200+</strong>
              <span>服务猫咪</span>
            </li>
            <li>
              <strong class="num">12</strong>
              <span>持证护理师</span>
            </li>
            <li>
              <strong class="num">4.9</strong>
              <span>喵友评分</span>
            </li>
          </ul>
          <p class="hero-note-line">本周已有 <b class="num">128</b> 位铲屎官预约上门护理</p>
        </div>

        <div
          class="hero-visual"
          @mouseenter="stopHeroAutoplay"
          @mouseleave="startHeroAutoplay"
          @focusin="stopHeroAutoplay"
          @focusout="startHeroAutoplay"
        >
          <router-link
            v-for="(s, i) in heroSlides"
            :key="s.id"
            :to="`/user/service/${s.id}`"
            class="hero-slide"
            :class="{ active: i === heroIndex }"
            :tabindex="i === heroIndex ? 0 : -1"
            :aria-hidden="i !== heroIndex"
          >
            <img class="hero-slide-img" :src="s.image" :alt="s.name" />
            <span class="hero-card">
              <span class="hero-card-text">
                <small>{{ s.tag }}</small>
                <strong>{{ s.name }}</strong>
                <span class="hero-card-price"><i>¥</i>{{ s.priceText }} 起 · 一对一上门</span>
              </span>
              <span class="hero-card-arrow"><el-icon><ArrowRight /></el-icon></span>
            </span>
          </router-link>

          <div v-if="heroSlides.length > 1" class="hero-ctrl" role="group" aria-label="护理套餐轮播">
            <span class="hero-count num">
              <b>{{ String(heroIndex + 1).padStart(2, '0') }}</b>
              <i>/</i>
              {{ String(heroSlides.length).padStart(2, '0') }}
            </span>
            <span class="hero-ctrl-sep" aria-hidden="true"></span>
            <button type="button" class="hero-btn" aria-label="上一个套餐" @click="prevHero">
              <el-icon><ArrowLeft /></el-icon>
            </button>
            <button type="button" class="hero-btn" aria-label="下一个套餐" @click="nextHero">
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 2. 服务承诺 -->
    <section class="promise-band">
      <div class="page-container">
        <ul class="promise-grid">
          <li v-for="(item, i) in promises" :key="item.title" class="promise-item">
            <span class="promise-ico"><el-icon><component :is="item.icon" /></el-icon></span>
            <div class="promise-text">
              <strong>{{ item.title }}</strong>
              <span>{{ item.desc }}</span>
            </div>
            <em class="promise-no num">0{{ i + 1 }}</em>
          </li>
        </ul>
      </div>
    </section>

    <!-- 3. 分类入口 -->
    <section class="section">
      <div class="page-container">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">01 / 分类选购</span>
            <h2 class="section-title">今天想给猫咪买点什么</h2>
            <p class="section-sub">按需逛逛，从主粮罐罐到洗护香氛，猫咪日常需要的一次配齐。</p>
          </div>
          <router-link to="/user/products" class="head-link">
            全部好物
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>

        <div v-if="topCategories.length" class="cat-grid">
          <router-link
            v-for="cat in topCategories"
            :key="cat.id"
            :to="{ path: '/user/products', query: { categoryId: cat.id } }"
            class="cat-card"
          >
            <div class="cat-thumb">
              <img :src="coverOf(cat.id)" :alt="cat.name" loading="lazy" />
            </div>
            <div class="cat-info">
              <strong>{{ cat.name }}</strong>
              <span class="num">{{ countOf(cat.id) }} 件好物</span>
            </div>
          </router-link>
        </div>
        <p v-else-if="!loading" class="empty-line">分类正在整理中，先去 <router-link to="/user/products">全部好物</router-link> 逛逛吧。</p>
      </div>
    </section>

    <!-- 4. 编辑精选 · 本周好物 -->
    <section class="section picks-section">
      <div class="page-container">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">02 / 编辑精选</span>
            <h2 class="section-title">店长与护理师一起挑的<em>本周好物</em></h2>
            <p class="section-sub">主粮、零食、清洁一次配齐，每一件都经过团队试吃试用。</p>
          </div>
          <router-link to="/user/products" class="head-link">
            查看全部
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>

        <div v-if="bigPick" class="picks-layout">
          <article class="big-pick">
            <router-link :to="`/user/product/${bigPick.id}`" class="big-thumb">
              <img :src="bigPick.image" :alt="bigPick.name" loading="lazy" />
              <span class="big-flag">编辑精选</span>
            </router-link>
            <div class="big-body">
              <div class="big-meta">
                <span class="pill pill-line">{{ categoryNameOf(bigPick.categoryId) }}</span>
                <span class="big-sold num">已售 {{ seeded(bigPick.id, 200, 2600) }}</span>
                <span class="big-score"><el-icon><StarFilled /></el-icon>4.9</span>
              </div>
              <h3>
                <router-link :to="`/user/product/${bigPick.id}`">{{ bigPick.name }}</router-link>
              </h3>
              <p>{{ bigPick.description }}</p>
              <div class="big-foot">
                <div class="price price-lg"><small>¥</small><strong>{{ yuan(bigPick.price) }}</strong></div>
                <button type="button" class="btn btn-primary btn-pill" @click="handleAdd(bigPick)">
                  加入购物车
                  <el-icon><Plus /></el-icon>
                </button>
              </div>
            </div>
          </article>

          <div class="pick-grid">
            <ProductCard v-for="p in pickList" :key="p.id" :product="p" @add="handleAdd" />
          </div>
        </div>
        <p v-else-if="!loading" class="empty-line">好物正在补货中，稍后再来看看吧。</p>
      </div>
    </section>

    <!-- 5. 上门护理 -->
    <section class="section services-band">
      <div class="page-container">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">03 / 上门护理</span>
            <h2 class="section-title">上门护理，像约到家一样简单</h2>
            <p class="section-sub">持证护理师带着全套消毒工具上门，猫咪不用出门，在家就能做一次安心 SPA。</p>
          </div>
          <router-link to="/user/services" class="head-link">
            全部护理套餐
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>

        <div v-if="featuredServices.length" class="svc-grid">
          <ServiceCard v-for="s in featuredServices" :key="s.id" :service="s" :items="itemMap[s.id] || []" />
        </div>
        <p v-else-if="!loading" class="empty-line">护理师们正在排班，稍后再来看看吧。</p>

        <ol class="flow">
          <li v-for="(step, i) in flowSteps" :key="step.title" class="flow-step">
            <span class="flow-no num">0{{ i + 1 }}</span>
            <div class="flow-text">
              <strong>{{ step.title }}</strong>
              <span>{{ step.desc }}</span>
            </div>
          </li>
        </ol>
      </div>
    </section>

    <!-- 6. 品牌故事（深色区块） -->
    <section id="story" class="story-section">
      <div class="page-container story-grid">
        <div class="story-visual">
          <div class="story-photo">
            <img src="/images/story-cat.jpg" alt="系着黄围巾的猫咪" loading="lazy" />
          </div>
          <figure class="story-quote">
            <blockquote>猫咪不会说话，但它的呼噜声会告诉你它很舒服。</blockquote>
            <figcaption>—— 友喵护理师 · 阿柚</figcaption>
          </figure>
        </div>

        <div class="story-copy">
          <span class="section-eyebrow">04 / 关于友喵</span>
          <h2 class="section-title">我们只做让猫咪安心的事</h2>
          <p class="story-lead">友喵创立于广州天河。我们见过太多猫咪在陌生环境里紧张发抖，于是决定把洗护搬到猫咪最熟悉的家里，也把挑选好物的标准定得更挑剔一点。</p>
          <p class="story-text">从一袋粮的配料表，到一次洗护的水温与手法，友喵团队都会亲自试用、反复比对。我们相信，好的宠物服务不是热闹的营销，而是每一次都稳定、透明、可被信任。</p>

          <ul class="story-points">
            <li v-for="(pt, i) in storyPoints" :key="pt.title">
              <span class="point-no num">0{{ i + 1 }}</span>
              <div>
                <strong>{{ pt.title }}</strong>
                <span>{{ pt.desc }}</span>
              </div>
            </li>
          </ul>

          <div class="story-actions">
            <router-link to="/user/services" class="btn btn-primary btn-pill">
              预约一次上门护理
              <el-icon><ArrowRight /></el-icon>
            </router-link>
            <router-link to="/user/products" class="btn btn-ghost btn-pill">看看猫咪好物</router-link>
          </div>
        </div>
      </div>
    </section>

    <!-- 7. 喵友真实评价 -->
    <section class="section reviews-section">
      <div class="page-container">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">05 / 喵友评价</span>
            <h2 class="section-title">喵友真实评价</h2>
            <p class="section-sub">来自已收货、已预约的铲屎官，每一条都真实可查。</p>
          </div>
          <div class="review-summary">
            <strong class="num">4.9</strong>
            <div class="summary-text">
              <span class="stars">
                <el-icon v-for="n in 5" :key="n"><StarFilled /></el-icon>
              </span>
              <small class="num">2,100+ 条评价</small>
            </div>
          </div>
        </div>

        <div class="review-grid">
          <article v-for="rv in reviews" :key="rv.name" class="review-card">
            <div class="review-top">
              <img :src="rv.avatar" :alt="rv.name" loading="lazy" />
              <div class="review-user">
                <strong>{{ rv.name }}</strong>
                <span>{{ rv.meta }}</span>
              </div>
            </div>
            <p class="review-text">{{ rv.content }}</p>
            <div class="review-tags">
              <span v-for="t in rv.tags" :key="t.text" class="pill" :class="t.tone">{{ t.text }}</span>
            </div>
          </article>
        </div>
      </div>
    </section>

    <SpecDialog v-model="specVisible" :product="specProduct" />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getDishes, getSetmeals, getSetmealItems, getShopStatus } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { CATEGORY_COVER, parseFlavorGroups, seeded, yuan } from '@/utils/format'
import ProductCard from '@/components/ProductCard.vue'
import ServiceCard from '@/components/ServiceCard.vue'
import SpecDialog from '@/components/SpecDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const categories = ref([])
const dishes = ref([])
const setmeals = ref([])
const itemMap = ref({})
const shopOpen = ref(true)

const specVisible = ref(false)
const specProduct = ref(null)

const promises = [
  { icon: 'UserFilled', tone: 'tone-primary', title: '持证护理师一对一', desc: '低应激操作，全程可沟通' },
  { icon: 'Van', tone: 'tone-accent', title: '满 99 元免配送费', desc: '广州天河仓 48h 内发货' },
  { icon: 'CircleCheck', tone: 'tone-sun', title: '正品保障 假一赔十', desc: '成分透明，来源可追溯' },
  { icon: 'Refresh', tone: 'tone-primary', title: '护理不满意免费重做', desc: '服务后 24h 内出具护理报告' }
]

const flowSteps = [
  { title: '选择套餐', desc: '按毛况与预算挑选，含项目一目了然' },
  { title: '预约时间', desc: '选一个在家的时段，最早可约 2 小时后' },
  { title: '护理师上门', desc: '自带工具与消毒用品，一对一低应激护理' },
  { title: '护理报告', desc: '服务完成后生成护理报告与居家建议' }
]

const storyPoints = [
  { title: '持证护理师 & 全程低应激操作', desc: '12 位持证护理师，上门前工具消毒，操作中随时观察猫咪情绪，绝不强行保定。' },
  { title: '甄选成分透明的宠物好物', desc: '每一款主粮、零食与用品都经过团队试吃试用，成分表与来源清晰可追溯。' },
  { title: '每一次服务后都有护理报告', desc: '洗护、耳眼、指甲与皮肤状态逐项记录，方便你了解猫咪的细微变化。' }
]

const reviews = [
  {
    name: '布偶妹妹的铲屎官',
    meta: '已预约 3 次上门护理',
    avatar: '/images/p-teaser.jpg',
    content: '这周约了云朵 SPA 洗护套餐，护理师提前半小时到，全程低应激操作，妹妹洗着洗着居然打起了呼噜。洗完毛蓬松得像一朵云，还收到了详细的护理报告，太省心了。',
    tags: [
      { text: '已购「布偶猫·云朵SPA洗护套餐」', tone: 'pill-accent' },
      { text: '上门护理', tone: 'pill-line' }
    ]
  },
  {
    name: '橘座本橘',
    meta: '已购 12 次好物',
    avatar: '/images/p-sunglasses.jpg',
    content: '冻干鸡胸肉粒和全价主食罐已经回购好几次了。配料表干净，橘座这种挑嘴猫也肯吃，拌粮能多吃小半碗。下单第二天就送到，满 99 还免了配送费。',
    tags: [
      { text: '已购「冻干鸡胸肉粒」', tone: 'pill-primary' },
      { text: '回购 3 次', tone: 'pill-line' }
    ]
  },
  {
    name: '三花她妈',
    meta: '已购 8 次好物',
    avatar: '/images/p-foam.jpg',
    content: '豆腐混合猫砂结团很紧实，几乎没什么粉尘，铲起来不费劲；又顺手入了除臭小方，小户型终于没有味道了。客服还提醒我猫砂垫可以一起用，很贴心。',
    tags: [
      { text: '已购「豆腐混合猫砂·原味」', tone: 'pill-sun' },
      { text: '清洁好物', tone: 'pill-line' }
    ]
  }
]

const goodsCategories = computed(() =>
  categories.value
    .filter((c) => c.type === 1)
    .slice()
    .sort((a, b) => (Number(b.sort) || 0) - (Number(a.sort) || 0))
)
const topCategories = computed(() => goodsCategories.value.slice(0, 6))

const categoryNameMap = computed(() => {
  const map = {}
  categories.value.forEach((c) => {
    map[c.id] = c.name
  })
  return map
})
const categoryNameOf = (id) => categoryNameMap.value[id] || '友喵甄选'
const coverOf = (id) => CATEGORY_COVER[id] || '/images/p-teaser.jpg'
const countOf = (id) => dishes.value.filter((d) => d.categoryId === id).length

// 店长推荐大卡：优先 id=101
const bigPick = computed(() => dishes.value.find((d) => d.id === 101) || dishes.value[0] || null)

// 右侧 6 张编辑精选卡：优先指定 id，不足时用其余商品补足
const pickList = computed(() => {
  const wanted = [102, 111, 131, 141, 143, 121]
  const list = []
  const used = new Set()
  if (bigPick.value) used.add(bigPick.value.id)
  wanted.forEach((id) => {
    const found = dishes.value.find((d) => d.id === id)
    if (found && !used.has(found.id)) {
      list.push(found)
      used.add(found.id)
    }
  })
  for (const d of dishes.value) {
    if (list.length >= 6) break
    if (!used.has(d.id)) {
      list.push(d)
      used.add(d.id)
    }
  }
  return list.slice(0, 6)
})

// 首页 3 个精选护理套餐：优先 201 / 202 / 204
const featuredServices = computed(() => {
  const wanted = [201, 202, 204]
  const list = []
  const used = new Set()
  wanted.forEach((id) => {
    const found = setmeals.value.find((s) => s.id === id)
    if (found && !used.has(found.id)) {
      list.push(found)
      used.add(found.id)
    }
  })
  for (const s of setmeals.value) {
    if (list.length >= 3) break
    if (!used.has(s.id)) {
      list.push(s)
      used.add(s.id)
    }
  }
  return list.slice(0, 3)
})

// Hero 右侧轮播：动态读取护理套餐（优先人气套餐，接口无数据时回退到静态主视觉）
const HERO_INTERVAL = 5200
const heroIndex = ref(0)
let heroTimer = null

const heroSlides = computed(() => {
  const wanted = [201, 202, 204, 206, 207, 205, 203]
  const list = []
  const used = new Set()
  wanted.forEach((id) => {
    const found = setmeals.value.find((s) => s.id === id)
    if (found && !used.has(found.id)) {
      list.push(found)
      used.add(found.id)
    }
  })
  for (const s of setmeals.value) {
    if (list.length >= 6) break
    if (!used.has(s.id)) {
      list.push(s)
      used.add(s.id)
    }
  }
  if (!list.length) {
    return [
      {
        id: 201,
        name: '云朵 SPA 洗护套餐',
        image: '/images/hero-ragdoll.jpg',
        priceText: '168',
        tag: '本月人气 · 上门护理'
      }
    ]
  }
  const HERO_IMAGE = { 201: '/images/hero-ragdoll.jpg' }
  return list.slice(0, 6).map((s, i) => ({
    id: s.id,
    name: s.name,
    image: HERO_IMAGE[s.id] || s.image || '/images/hero-ragdoll.jpg',
    priceText: yuan(s.price),
    tag: i === 0 ? '人气推荐 · 上门护理' : `${categoryNameOf(s.categoryId)} · 上门护理`
  }))
})

function stopHeroAutoplay() {
  if (heroTimer) {
    clearInterval(heroTimer)
    heroTimer = null
  }
}

function startHeroAutoplay() {
  stopHeroAutoplay()
  if (heroSlides.value.length <= 1) return
  if (typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return
  heroTimer = setInterval(() => {
    heroIndex.value = (heroIndex.value + 1) % heroSlides.value.length
  }, HERO_INTERVAL)
}

function goHero(step) {
  const total = heroSlides.value.length
  if (total <= 1) return
  heroIndex.value = (heroIndex.value + step + total) % total
  startHeroAutoplay()
}
function prevHero() {
  goHero(-1)
}
function nextHero() {
  goHero(1)
}

async function loadData() {
  loading.value = true
  try {
    const [cats, dishList, meals] = await Promise.all([
      getCategories().catch(() => []),
      getDishes().catch(() => []),
      getSetmeals().catch(() => [])
    ])
    categories.value = Array.isArray(cats) ? cats : []
    dishes.value = (Array.isArray(dishList) ? dishList : [])
      .slice()
      .sort((a, b) => Number(a.id) - Number(b.id))
    setmeals.value = (Array.isArray(meals) ? meals : [])
      .slice()
      .sort((a, b) => Number(a.id) - Number(b.id))
    heroIndex.value = 0

    const targets = featuredServices.value
    if (targets.length) {
      const results = await Promise.all(targets.map((s) => getSetmealItems(s.id).catch(() => [])))
      const map = {}
      targets.forEach((s, i) => {
        map[s.id] = Array.isArray(results[i]) ? results[i] : []
      })
      itemMap.value = map
    }
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (userStore.isLogin) return true
  ElMessage.warning('请先登录后再加入购物车')
  router.push({ path: '/user/login', query: { redirect: route.fullPath } })
  return false
}

async function addDirect(product) {
  try {
    await cartStore.add({ dishId: product.id }, 1)
    ElMessage.success(`已将 ${product.name} 加入购物车`)
  } catch (e) {
    // 请求拦截器已统一提示
  }
}

function handleAdd(product) {
  if (!product) return
  if (!requireLogin()) return
  if (parseFlavorGroups(product.flavors).length > 0) {
    specProduct.value = product
    specVisible.value = true
    return
  }
  addDirect(product)
}

onMounted(async () => {
  getShopStatus()
    .then((status) => {
      shopOpen.value = status === 1
    })
    .catch(() => {
      shopOpen.value = true
    })
  await loadData()
  startHeroAutoplay()
  // 从导航「关于友喵」进入（/user/home#story）时，等数据渲染完成后滚动到品牌故事
  if (route.hash === '#story') {
    setTimeout(() => {
      const el = document.getElementById('story')
      if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }, 120)
  }
})

onUnmounted(stopHeroAutoplay)
</script>

<style scoped>
.home-page {
  min-height: 60vh;
  background: var(--c-bg);
}

/* ============================================================
   1. Hero
   ============================================================ */
.hero {
  position: relative;
  padding: 56px 0 84px;
  padding-left: max(32px, calc((100% - var(--page-max)) / 2 + 32px));
  overflow: hidden;
}
.hero-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.03fr) minmax(0, 0.97fr);
  gap: 56px;
  align-items: center;
}
.hero-copy {
  min-width: 0;
}
.hero-status {
  display: inline-flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 9px;
  font-size: 13px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.hero-status .pulse {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--c-cyan);
  box-shadow: 0 0 0 0 rgba(111, 208, 224, 0.5);
  animation: pulse 2.4s ease-out infinite;
  flex-shrink: 0;
}
.hero-status .pulse.off {
  background: var(--c-sun);
  box-shadow: none;
  animation: none;
}
@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(111, 208, 224, 0.5); }
  70% { box-shadow: 0 0 0 7px rgba(111, 208, 224, 0); }
  100% { box-shadow: 0 0 0 0 rgba(111, 208, 224, 0); }
}
.hero-status i {
  width: 1px;
  height: 11px;
  background: var(--c-line-strong);
}
.hero-status .muted {
  font-weight: 500;
  color: var(--c-muted);
}

.hero-title {
  margin-top: 22px;
  font-family: var(--font-display);
  font-size: clamp(40px, 4.5vw, 68px);
  font-weight: 800;
  line-height: 1.08;
  letter-spacing: -0.035em;
  color: var(--c-ink);
}
.hero-title em {
  font-style: normal;
  color: var(--c-primary);
}
.hero-sub {
  margin-top: 22px;
  max-width: 42ch;
  font-size: 16px;
  line-height: 1.9;
  color: var(--c-ink-2);
}
.hero-cta {
  margin-top: 34px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px 28px;
}
.hero-link {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding-bottom: 4px;
  border-bottom: 1px solid var(--c-ink);
  font-size: 15px;
  font-weight: 700;
  color: var(--c-ink);
  transition: color 0.18s ease, border-color 0.18s ease;
}
.hero-link .el-icon {
  font-size: 13px;
  transition: transform 0.2s ease;
}
.hero-link:hover {
  color: var(--c-primary);
  border-color: var(--c-primary);
}
.hero-link:hover .el-icon {
  transform: translateX(4px);
}

.hero-stats {
  margin-top: 46px;
  padding-top: 24px;
  border-top: 1px solid var(--c-line);
  display: flex;
  max-width: 480px;
}
.hero-stats li {
  flex: 1;
  min-width: 0;
  padding-left: 26px;
  border-left: 1px solid var(--c-line);
}
.hero-stats li:first-child {
  padding-left: 0;
  border-left: none;
}
.hero-stats strong {
  display: block;
  font-family: var(--font-num);
  font-size: 32px;
  font-weight: 700;
  line-height: 1.1;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.hero-stats span {
  display: block;
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.hero-note-line {
  margin-top: 18px;
  font-size: 12.5px;
  color: var(--c-faint);
}
.hero-note-line b {
  font-weight: 700;
  color: var(--c-ink-2);
}

/* 右侧整幅影像：贴到视口右边缘 */
.hero-visual {
  position: relative;
  margin: 0;
  width: 100%;
  height: 600px;
  border-radius: var(--radius-xl) 0 0 var(--radius-xl);
  overflow: hidden;
  background: var(--c-surface);
}
.hero-slide {
  position: absolute;
  inset: 0;
  display: block;
  opacity: 0;
  visibility: hidden;
  pointer-events: none;
  transition: opacity 0.9s ease, visibility 0.9s ease;
}
.hero-slide.active {
  opacity: 1;
  visibility: visible;
  pointer-events: auto;
  z-index: 1;
}
.hero-slide-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 32%;
  transform: scale(1.05);
  transition: transform 6.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.hero-slide.active .hero-slide-img {
  transform: scale(1);
}
.hero-card {
  position: absolute;
  left: 22px;
  bottom: 22px;
  display: flex;
  align-items: center;
  gap: 18px;
  max-width: 330px;
  padding: 14px 14px 14px 18px;
  border-radius: 18px;
  background: var(--c-glass-bg);
  border: 1px solid var(--c-glass-border);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  box-shadow: var(--c-glass-shadow);
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.2s ease;
}
.hero-card:hover {
  transform: translateY(-3px);
  border-color: var(--c-primary);
  box-shadow: var(--c-glass-hover-shadow);
}
.hero-card-text {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.hero-card-text small {
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--c-primary);
}
.hero-card-text strong {
  font-size: 15.5px;
  font-weight: 800;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.hero-card-price {
  font-size: 12px;
  color: var(--c-muted);
  white-space: nowrap;
}
.hero-card-price i {
  margin-right: 1px;
  font-style: normal;
  font-weight: 700;
  color: var(--c-hot);
}
.hero-card-arrow {
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--c-glass-arrow-bg);
  color: var(--c-glass-arrow-fg);
  font-size: 14px;
  transition: background 0.2s ease, color 0.2s ease;
}
.hero-card:hover .hero-card-arrow {
  background: var(--c-primary);
  color: var(--c-on-primary);
}

/* 轮播控件：右下角白色胶囊 */
.hero-ctrl {
  position: absolute;
  right: 22px;
  bottom: 22px;
  z-index: 3;
  display: inline-flex;
  align-items: center;
  height: 44px;
  padding: 0 5px 0 16px;
  border-radius: var(--radius-pill);
  background: var(--c-ctrl-bg);
  border: 1px solid var(--c-ctrl-border);
  box-shadow: var(--c-ctrl-shadow);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(8px);
}
.hero-count {
  display: inline-flex;
  align-items: baseline;
  gap: 3px;
  margin-right: 10px;
  font-family: var(--font-num);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--c-faint);
  white-space: nowrap;
}
.hero-count b {
  font-size: 14px;
  font-weight: 800;
  color: var(--c-ink);
}
.hero-count i {
  margin: 0 1px;
  font-style: normal;
  color: var(--c-line-strong);
}
.hero-ctrl-sep {
  width: 1px;
  height: 16px;
  margin-right: 4px;
  background: var(--c-line);
}
.hero-btn {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border: none;
  border-radius: 50%;
  background: transparent;
  color: var(--c-ink);
  font-size: 14px;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease, transform 0.12s ease;
}
.hero-btn:hover {
  background: var(--c-primary);
  color: var(--c-on-primary);
}
.hero-btn:active {
  transform: scale(0.94);
}

/* ============================================================
   2. 服务承诺
   ============================================================ */
.promise-band {
  border-top: 1px solid var(--c-line);
  border-bottom: 1px solid var(--c-line);
}
.promise-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}
.promise-item {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 14px;
  min-width: 0;
  padding: 26px 24px;
}
.promise-item + .promise-item {
  border-left: 1px solid var(--c-line);
}
.promise-item:first-child {
  padding-left: 0;
}
.promise-ico {
  flex-shrink: 0;
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: var(--c-primary-tint);
  color: var(--c-primary);
  font-size: 19px;
}
.promise-text {
  min-width: 0;
}
.promise-text strong {
  display: block;
  font-size: 14.5px;
  font-weight: 700;
  color: var(--c-ink);
  line-height: 1.5;
}
.promise-text span {
  display: block;
  margin-top: 3px;
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--c-muted);
}
.promise-no {
  position: absolute;
  top: 24px;
  right: 16px;
  font-family: var(--font-num);
  font-style: normal;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: var(--c-faint);
  opacity: 0.7;
}

/* ============================================================
   3. 分类入口
   ============================================================ */
.cat-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 22px;
}
.cat-card {
  display: block;
  min-width: 0;
}
.cat-thumb {
  aspect-ratio: 1 / 1;
  border-radius: 18px;
  overflow: hidden;
  background: var(--c-bg-soft);
}
.cat-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.cat-card:hover .cat-thumb img {
  transform: scale(1.06);
}
.cat-info {
  padding-top: 12px;
}
.cat-info strong {
  display: block;
  font-size: 15px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.18s ease;
}
.cat-card:hover .cat-info strong {
  color: var(--c-primary);
}
.cat-info span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: var(--c-faint);
}

/* ============================================================
   4. 编辑精选
   ============================================================ */
.picks-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.5fr);
  gap: 22px;
  align-items: stretch;
}
.big-pick {
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: 22px;
  overflow: hidden;
  transition: border-color 0.2s ease, box-shadow 0.25s ease, transform 0.25s ease;
}
.big-pick:hover {
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-md);
  transform: translateY(-3px);
}
.big-thumb {
  position: relative;
  display: block;
  flex: 1;
  min-height: 320px;
  overflow: hidden;
  background: var(--c-bg-soft);
}
.big-thumb img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.big-pick:hover .big-thumb img {
  transform: scale(1.05);
}
.big-flag {
  position: absolute;
  top: 16px;
  left: 16px;
  height: 28px;
  padding: 0 12px;
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-pill);
  background: var(--c-ctrl-bg);
  border: 1px solid var(--c-ctrl-border);
  color: var(--c-ink);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.02em;
}
.big-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 22px 24px 24px;
}
.big-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.big-sold {
  font-size: 12px;
  color: var(--c-muted);
}
.big-score {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink);
}
.big-score .el-icon {
  font-size: 14px;
  color: var(--c-sun);
}
.big-body h3 {
  font-size: 23px;
  font-weight: 800;
  line-height: 1.35;
  letter-spacing: -0.015em;
  color: var(--c-ink);
}
.big-body h3 a:hover {
  color: var(--c-primary);
}
.big-body p {
  font-size: 13.5px;
  line-height: 1.8;
  color: var(--c-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.big-foot {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid var(--c-line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.pick-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

/* ============================================================
   5. 上门护理
   ============================================================ */
.services-band {
  background: var(--c-bg-soft);
}
.svc-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}
.flow {
  margin-top: 48px;
  border-top: 1px solid var(--c-line-strong);
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 28px;
}
.flow-step {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  min-width: 0;
  padding-top: 24px;
}
.flow-step::before {
  content: '';
  position: absolute;
  top: -1px;
  left: 0;
  width: 30px;
  height: 2px;
  background: var(--c-primary);
}
.flow-no {
  flex-shrink: 0;
  padding-top: 2px;
  font-family: var(--font-num);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--c-primary);
}
.flow-text strong {
  display: block;
  font-size: 14.5px;
  font-weight: 800;
  color: var(--c-ink);
  line-height: 1.5;
}
.flow-text span {
  display: block;
  margin-top: 4px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-muted);
}

/* ============================================================
   6. 品牌故事（浅色，与全页同调）
   ============================================================ */
#story {
  scroll-margin-top: 84px;
}
.story-section {
  position: relative;
  padding: 88px 0;
  background: var(--c-bg);
  color: var(--c-ink);
  overflow: hidden;
}
.story-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.95fr) minmax(0, 1.05fr);
  gap: 72px;
  align-items: center;
}
.story-visual {
  min-width: 0;
}
.story-photo {
  aspect-ratio: 5 / 4;
  border-radius: 24px;
  overflow: hidden;
  background: var(--c-bg-soft);
}
.story-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.story-quote {
  position: relative;
  margin: -44px 24px 0;
  padding: 20px 22px;
  border-radius: 16px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  box-shadow: var(--shadow-md);
}
.story-quote blockquote {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.75;
  color: var(--c-ink);
}
.story-quote figcaption {
  margin-top: 8px;
  font-size: 12px;
  color: var(--c-muted);
}
.story-copy {
  min-width: 0;
}
.story-section .section-title {
  margin-top: 14px;
  color: var(--c-ink);
}
.story-lead {
  margin-top: 20px;
  font-size: 16px;
  line-height: 1.9;
  color: var(--c-ink-2);
}
.story-text {
  margin-top: 14px;
  font-size: 14px;
  line-height: 1.9;
  color: var(--c-muted);
}
.story-points {
  margin-top: 28px;
  border-bottom: 1px solid var(--c-line);
}
.story-points li {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 18px 0;
}
.story-points li + li {
  border-top: 1px solid var(--c-line);
}
.point-no {
  flex-shrink: 0;
  padding-top: 2px;
  font-family: var(--font-num);
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--c-primary);
}
.story-points strong {
  display: block;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
  color: var(--c-ink);
}
.story-points div span {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--c-muted);
}
.story-actions {
  margin-top: 30px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

/* ============================================================
   7. 喵友评价
   ============================================================ */
.review-summary {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}
.review-summary > strong {
  font-family: var(--font-num);
  font-size: 46px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.summary-text small {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--c-muted);
}
.stars {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 14px;
  color: var(--c-sun);
}
.review-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}
.review-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 28px;
  border-radius: 22px;
  background: var(--c-bg-soft);
  border: 1px solid transparent;
  transition: background 0.22s ease, border-color 0.22s ease, box-shadow 0.25s ease;
}
.review-card:hover {
  background: var(--c-surface);
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-md);
}
.review-top {
  display: flex;
  align-items: center;
  gap: 12px;
}
.review-top img {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  border: 1px solid var(--c-line-strong);
}
.review-user {
  min-width: 0;
  flex: 1;
}
.review-user strong {
  display: block;
  font-size: 14.5px;
  font-weight: 700;
  color: var(--c-ink);
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.review-user span {
  display: block;
  margin-top: 1px;
  font-size: 12px;
  color: var(--c-muted);
}
.review-text {
  flex: 1;
  font-size: 14px;
  line-height: 1.85;
  color: var(--c-ink-2);
}
.review-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--c-line);
}
.review-tags .pill {
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ============================================================
   响应式
   ============================================================ */
@media (max-width: 1180px) {
  .hero-grid { gap: 40px; }
  .hero-visual { height: 540px; }
  .picks-layout { grid-template-columns: 1fr; }
  .big-pick { flex-direction: row; }
  .big-thumb { flex: 0 0 42%; min-height: 280px; }
  .big-body { flex: 1; justify-content: center; }
  .story-grid { gap: 48px; }
}
@media (max-width: 1100px) {
  .hero {
    padding-right: 32px;
    padding-bottom: 64px;
  }
  .hero-grid { grid-template-columns: 1fr; gap: 40px; }
  .hero-visual {
    height: 480px;
    border-radius: 24px;
  }
  .hero-sub { max-width: 52ch; }
}
@media (max-width: 1024px) {
  .promise-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .promise-item:nth-child(3) { border-left: none; padding-left: 0; }
  .promise-item:nth-child(n + 3) { border-top: 1px solid var(--c-line); }
  .cat-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .flow { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .review-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .story-grid { grid-template-columns: 1fr; gap: 44px; }
  .story-visual { max-width: 640px; }
  .story-section { padding: 72px 0; }
}
@media (max-width: 900px) {
  .hero { padding-top: 36px; }
  .hero-visual { height: 400px; }
  .pick-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .big-pick { flex-direction: column; }
  .big-thumb { flex: none; min-height: 0; aspect-ratio: 16 / 10; }
  .svc-grid { grid-template-columns: 1fr; max-width: 560px; margin: 0 auto; }
}
@media (max-width: 768px) {
  .review-grid { grid-template-columns: 1fr; }
  .story-section { padding: 56px 0; }
  .story-quote { margin: -28px 14px 0; padding: 16px 18px; }
}
@media (max-width: 640px) {
  .hero { padding-top: 24px; padding-bottom: 44px; }
  .hero-title { margin-top: 16px; font-size: 36px; }
  .hero-title br { display: none; }
  .hero-sub { margin-top: 16px; font-size: 14.5px; }
  .hero-cta { margin-top: 26px; gap: 14px; }
  .hero-cta .btn { flex: 1; padding: 0 18px; }
  .hero-link { flex: 1 1 100%; justify-content: center; border-bottom: none; }
  .hero-stats { margin-top: 32px; }
  .hero-stats strong { font-size: 26px; }
  .hero-stats li { padding-left: 18px; }
  .hero-visual { height: 380px; border-radius: 20px; }
  .hero-card { left: 12px; right: 12px; bottom: 12px; max-width: none; padding: 12px 12px 12px 14px; gap: 12px; }
  .hero-ctrl { top: 12px; right: 12px; bottom: auto; height: 38px; padding: 0 4px 0 13px; }
  .hero-count { margin-right: 8px; font-size: 11px; }
  .hero-count b { font-size: 13px; }
  .hero-btn { width: 30px; height: 30px; font-size: 13px; }

  .promise-grid { grid-template-columns: 1fr; }
  .promise-item { padding: 18px 0; }
  .promise-item + .promise-item { border-left: none; border-top: 1px solid var(--c-line); }
  .promise-no { display: none; }

  .cat-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px 14px; }
  .big-body { padding: 18px 18px 20px; }
  .big-body h3 { font-size: 20px; }
  .pick-grid { gap: 12px; }
  .flow { grid-template-columns: 1fr; gap: 20px; }
  .review-summary > strong { font-size: 38px; }
  .review-card { padding: 22px; }
}
</style>
