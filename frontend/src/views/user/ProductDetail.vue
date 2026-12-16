<template>
  <div class="detail-page">
    <div class="page-container">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span>
        <p>正在为你揭开好物的面纱…</p>
      </div>

      <!-- 加载失败 / 不存在 -->
      <div v-else-if="failed || !dish" class="fail-wrap">
        <EmptyState
          title="没有找到这件好物"
          desc="它可能已经下架或暂时缺货，去看看其他猫咪好物吧。"
          image="/images/p-cat-bed.jpg"
          action-text="返回宠物好物"
          @action="goProducts"
        />
      </div>

      <template v-else>
        <nav class="crumb">
          <router-link to="/user/home">首页</router-link>
          <el-icon><ArrowRight /></el-icon>
          <router-link to="/user/products">宠物好物</router-link>
          <el-icon><ArrowRight /></el-icon>
          <router-link :to="{ path: '/user/products', query: { categoryId: dish.categoryId } }">{{ categoryName }}</router-link>
          <el-icon><ArrowRight /></el-icon>
          <span class="crumb-cur">{{ dish.name }}</span>
        </nav>

        <!-- 主区：左图右信息 -->
        <section class="main-grid">
          <!-- 左：图片 gallery -->
          <div class="gallery">
            <div class="main-photo">
              <el-image
                class="main-img"
                :src="activeImage"
                :preview-src-list="gallery"
                :initial-index="activeIdx"
                fit="cover"
                preview-teleported
                hide-on-click-modal
              >
                <template #error>
                  <div class="img-error">图片加载失败</div>
                </template>
              </el-image>
              <span class="zoom-hint"><el-icon><Search /></el-icon> 点击查看大图</span>
            </div>

            <div class="thumbs">
              <button
                v-for="(img, i) in gallery"
                :key="`${img}-${i}`"
                type="button"
                class="thumb-btn"
                :class="{ active: activeIdx === i }"
                @click="activeIdx = i"
              >
                <span class="thumb-img">
                  <img :src="img" :alt="`${dish.name} 实拍 ${i + 1}`" loading="lazy" />
                </span>
                <span class="thumb-label">{{ i === 0 ? '商品主图' : '实拍 · 友喵' }}</span>
              </button>
            </div>
          </div>

          <!-- 右：信息与购买 -->
          <div class="info">
            <div class="meta-row">
              <span class="pill pill-line">{{ categoryName }}</span>
              <span class="pill pill-muted">本周热销</span>
            </div>

            <h1 class="title">{{ dish.name }}</h1>
            <p class="lead">{{ dish.description }}</p>

            <div class="rating-row">
              <span class="score"><el-icon><StarFilled /></el-icon> 4.9</span>
              <i></i>
              <span class="num">{{ seeded(dish.id, 300, 1800) }} 条评价</span>
              <i></i>
              <span class="num">已售 {{ seeded(dish.id, 200, 2600) }}</span>
            </div>

            <div class="price-block">
              <div class="price price-xl"><small>¥</small><strong>{{ yuan(dish.price) }}</strong></div>
              <div class="price-tags">
                <span class="pill pill-line">会员价</span>
                <span class="pill pill-line">满 99 包邮</span>
              </div>
            </div>

            <div v-if="groups.length" class="spec-area">
              <div v-for="g in groups" :key="g.name" class="spec-group">
                <span class="spec-label">{{ g.name }}</span>
                <div class="spec-options">
                  <button
                    v-for="opt in g.options"
                    :key="opt"
                    type="button"
                    class="spec-opt"
                    :class="{ active: selectedSpec[g.name] === opt }"
                    @click="selectedSpec[g.name] = opt"
                  >
                    {{ opt }}
                  </button>
                </div>
              </div>
            </div>

            <div class="qty-row">
              <span class="spec-label">数量</span>
              <QuantityStepper v-model="qty" :max="20" />
              <span class="stock-tip">现货充足 · 48h 内发货</span>
            </div>

            <div class="actions">
              <button type="button" class="btn btn-primary btn-lg act-btn" :disabled="adding || buying" @click="addToCart">
                <el-icon><ShoppingCart /></el-icon>
                {{ adding ? '加入中…' : '加入购物车' }}
              </button>
              <button type="button" class="btn btn-dark btn-lg act-btn" :disabled="adding || buying" @click="buyNow">
                {{ buying ? '处理中…' : '立即购买' }}
              </button>
            </div>

            <ul class="assure-list">
              <li><el-icon><Van /></el-icon>顺丰包邮 · 48h 内发货</li>
              <li><el-icon><Refresh /></el-icon>7 天无理由退换</li>
              <li><el-icon><Food /></el-icon>猫咪专享试吃装</li>
              <li><el-icon><CircleCheck /></el-icon>正品保障</li>
            </ul>

            <p class="tiny-tip">图片为实拍展示，不同批次可能存在轻微色差；如猫咪有特殊过敏史，建议首次使用前先咨询护理师。</p>
          </div>
        </section>

        <!-- 商品详情 -->
        <section class="detail-section">
          <div class="section-head">
            <div>
              <span class="section-eyebrow">PRODUCT STORY</span>
              <h2 class="section-title">商品<em>详情</em></h2>
            </div>
          </div>
          <div class="story-grid">
            <div class="story-main">
              <p v-for="(para, i) in detailParagraphs" :key="i" class="para">{{ para }}</p>
              <div class="sell-grid">
                <div v-for="sp in sellingPoints" :key="sp.title" class="sell-card">
                  <strong>{{ sp.title }}</strong>
                  <p>{{ sp.desc }}</p>
                </div>
              </div>
            </div>

            <aside class="param-card">
              <h3>规格参数</h3>
              <dl>
                <div v-for="row in specRows" :key="row.label" class="param-row">
                  <dt>{{ row.label }}</dt>
                  <dd>{{ row.value }}</dd>
                </div>
              </dl>
            </aside>
          </div>
        </section>

        <!-- 喵友评价 -->
        <section class="detail-section">
          <div class="section-head">
            <div>
              <span class="section-eyebrow">REAL REVIEWS</span>
              <h2 class="section-title">喵友<em>评价</em></h2>
              <p class="section-sub">来自已购买并确认收货的铲屎官 · 共 {{ seeded(dish.id, 300, 1800) }} 条评价</p>
            </div>
          </div>
          <div class="rv-grid">
            <article v-for="rv in productReviews" :key="rv.name" class="rv-card">
              <div class="rv-top">
                <img :src="rv.avatar" :alt="rv.name" loading="lazy" />
                <div class="rv-meta">
                  <strong>{{ rv.name }}</strong>
                  <span>{{ rv.date }}</span>
                </div>
                <span class="stars">
                  <el-icon v-for="n in 5" :key="n"><StarFilled /></el-icon>
                </span>
              </div>
              <p class="rv-text">{{ rv.content }}</p>
              <div class="rv-tags">
                <span class="pill pill-line">{{ rv.tag }}</span>
                <span class="pill pill-muted">已购 · {{ categoryName }}</span>
              </div>
            </article>
          </div>
        </section>

        <!-- 搭配推荐 -->
        <section v-if="recommend.length" class="detail-section">
          <div class="section-head">
            <div>
              <span class="section-eyebrow">PAIR IT UP</span>
              <h2 class="section-title">搭配<em>推荐</em></h2>
              <p class="section-sub">同分类的喵友还买了这些，一起凑单满 99 免配送费。</p>
            </div>
          </div>
          <div class="rec-grid">
            <ProductCard v-for="p in recommend" :key="p.id" :product="p" @add="handleAdd" />
          </div>
        </section>
      </template>
    </div>

    <SpecDialog v-model="specVisible" :product="specProduct" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getDish, getDishes } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { parseFlavorGroups, seeded, yuan } from '@/utils/format'
import ProductCard from '@/components/ProductCard.vue'
import SpecDialog from '@/components/SpecDialog.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const failed = ref(false)
const dish = ref(null)
const categoryName = ref('宠物好物')
const recommend = ref([])
const activeIdx = ref(0)
const qty = ref(1)
const selectedSpec = reactive({})
const adding = ref(false)
const buying = ref(false)
const specVisible = ref(false)
const specProduct = ref(null)

const SELLING_FALLBACK = [
  { title: '友喵甄选', desc: '团队亲自试用比对后上架，成分透明、来源可追溯。' },
  { title: '猫咪友好', desc: '从猫咪的习性与安全出发，细节经过反复打磨。' },
  { title: '售后无忧', desc: '7 天无理由退换，使用中有疑问随时联系客服。' }
]
const SELLING_MAP = {
  11: [
    { title: '高肉配方', desc: '以动物性原料为主，蛋白质充足，贴合猫咪肉食天性。' },
    { title: '低敏无谷', desc: '不添加谷物与诱食剂，肠胃敏感的猫咪也能安心吃。' },
    { title: '密封锁鲜', desc: '独立密封包装，开袋即食，减少受潮与氧化。' }
  ],
  12: [
    { title: '低温锁鲜', desc: '低温冻干 / 慢烘工艺，最大程度保留营养与原始肉香。' },
    { title: '0 添诱食剂', desc: '不额外添加色素、香精与诱食剂，成分表干净透明。' },
    { title: '互动奖励', desc: '小块易掰，训练奖励、拌粮提鲜都刚刚好。' }
  ],
  13: [
    { title: '低尘速结团', desc: '遇水快速结团不易碎，铲屎轻松，减少粉尘飞扬。' },
    { title: '强效净味', desc: '从源头吸附异味分子，小户型也能保持空气清爽。' },
    { title: '安心材质', desc: '原料温和无刺激，猫咪脚感舒适，日常使用更放心。' }
  ],
  14: [
    { title: '温和配方', desc: '弱酸性 / 无酒精配方，不刺激猫咪皮肤与呼吸道。' },
    { title: '深层滋养', desc: '植萃与蛋白成分深层修护毛鳞片，减少打结与静电。' },
    { title: '居家易用', desc: '操作简单，怕水猫咪在家也能轻松完成日常清洁。' }
  ],
  15: [
    { title: '猫咪友好', desc: '圆润无锐角设计，材质安全无异味，猫咪用得更自在。' },
    { title: '轻巧便携', desc: '重量与尺寸经过反复测试，日常出行、看诊都方便。' },
    { title: '出片百搭', desc: '奶油系配色，放在家里不突兀，拍照也好看。' }
  ],
  16: [
    { title: '一对一操作', desc: '持证护理师上门服务，全程观察猫咪情绪，低应激完成。' },
    { title: '工具自带消毒', desc: '护理师自带消毒后的工具与耗材，无需你额外准备。' },
    { title: '可搭配套餐', desc: '可与洗护套餐灵活组合，也可以单独预约单项护理。' }
  ]
}

const gallery = computed(() => {
  const list = []
  if (dish.value?.image) list.push(dish.value.image)
  list.push('/images/banner-care.jpg', '/images/banner-spa.jpg', '/images/story-cat.jpg')
  return list
})
const activeImage = computed(() => gallery.value[activeIdx.value] || gallery.value[0] || '/images/p-cat-bed.jpg')
const groups = computed(() => parseFlavorGroups(dish.value?.flavors))

const firstSpec = computed(() => {
  const g = groups.value[0]
  if (!g) return '标准装'
  return g.options.join(' / ')
})

const sellingPoints = computed(() => SELLING_MAP[dish.value?.categoryId] || SELLING_FALLBACK)

const detailParagraphs = computed(() => {
  if (!dish.value) return []
  const base = dish.value.description || ''
  const name = dish.value.name
  const cat = categoryName.value
  return [
    base,
    `${name} 是友喵「${cat}」分类下的人气单品，从原料、配方到包装都经过团队反复筛选，适合日常长期使用。我们坚持成分透明、来源可追溯，让每一位铲屎官买得明白、用得放心。`,
    '下单后由广州天河仓打包发出，48 小时内完成发货；如有任何使用疑问，可随时联系友喵客服或预约护理师，我们会结合猫咪的年龄、体重与毛况给出建议。'
  ]
})

const specRows = computed(() => {
  if (!dish.value) return []
  return [
    { label: '品牌', value: '友喵甄选 YOUMIAO SELECT' },
    { label: '商品名称', value: dish.value.name },
    { label: '所属分类', value: categoryName.value },
    { label: '规格', value: firstSpec.value },
    { label: '适用对象', value: '全阶段猫咪' },
    { label: '产地', value: '中国 · 广东' },
    { label: '发货时效', value: '48 小时内发货 · 满 99 包邮' },
    { label: '储存建议', value: '置于阴凉干燥处，避免阳光直射' }
  ]
})

const productReviews = computed(() => {
  const name = dish.value?.name || '这件好物'
  const cat = categoryName.value
  return [
    {
      name: '布偶妹妹的铲屎官',
      avatar: '/images/p-teaser.jpg',
      date: '3 天前',
      tag: '回购 2 次',
      content: `第二次回购${name}了，品质一直很稳定。包装严实、日期新鲜，家里两只猫都很接受，会继续在友喵囤货。`
    },
    {
      name: '橘座本橘',
      avatar: '/images/p-sunglasses.jpg',
      date: '1 周前',
      tag: '已购 3 件',
      content: `${cat}里买到最满意的一件，细节做得很用心。客服还根据我家猫的情况给了使用建议，体验很好。`
    },
    {
      name: '三花她妈',
      avatar: '/images/p-foam.jpg',
      date: '2 周前',
      tag: '老客推荐',
      content: `跟着护理师推荐入的${name}，用下来确实省心，价格也实在。满 99 免配送费，凑单很方便。`
    }
  ]
})

function goProducts() {
  router.push('/user/products')
}

async function loadData() {
  loading.value = true
  failed.value = false
  try {
    const id = route.params.id
    const [detail, cats, all] = await Promise.all([
      getDish(id).catch(() => null),
      getCategories(1).catch(() => []),
      getDishes().catch(() => [])
    ])
    if (!detail) {
      failed.value = true
      dish.value = null
      return
    }

    dish.value = detail
    const catList = Array.isArray(cats) ? cats : []
    const matched = catList.find((c) => c.id === detail.categoryId)
    categoryName.value = detail.categoryName || matched?.name || '宠物好物'

    const list = (Array.isArray(all) ? all : []).filter((d) => d.id !== detail.id)
    const same = list.filter((d) => d.categoryId === detail.categoryId).sort((a, b) => Number(a.id) - Number(b.id))
    const rest = list.filter((d) => d.categoryId !== detail.categoryId).sort((a, b) => Number(a.id) - Number(b.id))
    recommend.value = [...same, ...rest].slice(0, 4)

    activeIdx.value = 0
    qty.value = 1
    Object.keys(selectedSpec).forEach((k) => delete selectedSpec[k])
    parseFlavorGroups(detail.flavors).forEach((g) => {
      selectedSpec[g.name] = g.options[0]
    })
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (userStore.isLogin) return true
  ElMessage.warning('请先登录后再购买')
  router.push({ path: '/user/login', query: { redirect: route.fullPath } })
  return false
}

function buildPayload() {
  const flavor = groups.value.map((g) => selectedSpec[g.name]).filter(Boolean)
  const payload = { dishId: dish.value.id }
  if (flavor.length) payload.dishFlavor = flavor.join(' / ')
  return payload
}

async function addToCart() {
  if (!dish.value || adding.value || buying.value) return
  if (!requireLogin()) return
  adding.value = true
  try {
    await cartStore.add(buildPayload(), qty.value)
    ElMessage.success(`已将 ${dish.value.name} ×${qty.value} 加入购物车`)
  } catch (e) {
    // 请求拦截器已统一提示
  } finally {
    adding.value = false
  }
}

async function buyNow() {
  if (!dish.value || adding.value || buying.value) return
  if (!requireLogin()) return
  buying.value = true
  try {
    await cartStore.add(buildPayload(), qty.value)
    router.push('/user/checkout')
  } catch (e) {
    // 请求拦截器已统一提示
  } finally {
    buying.value = false
  }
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

onMounted(loadData)
</script>

<style scoped>
.detail-page {
  padding-bottom: 72px;
}

/* ---------- 加载 / 失败 ---------- */
.loading-panel {
  min-height: 460px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: var(--c-muted);
  font-size: 13.5px;
}
.spinner {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 2px solid var(--c-line-strong);
  border-top-color: var(--c-ink);
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
.fail-wrap {
  margin-top: 28px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  padding: 12px 0;
}

/* ---------- 面包屑 ---------- */
.crumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  padding-top: 32px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.crumb a:hover {
  color: var(--c-ink);
}
.crumb .el-icon {
  font-size: 11px;
}
.crumb-cur {
  color: var(--c-ink);
  font-weight: 700;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 主区 ---------- */
.main-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.02fr) minmax(0, 0.98fr);
  gap: 56px;
  align-items: start;
  margin-top: 28px;
}

.gallery {
  min-width: 0;
}
.main-photo {
  position: relative;
  aspect-ratio: 1 / 1;
  border-radius: var(--radius-lg);
  border: 1px solid var(--c-line);
  overflow: hidden;
  background: var(--c-bg-soft);
}
.main-img {
  display: block;
  width: 100%;
  height: 100%;
  cursor: zoom-in;
}
.main-img :deep(.el-image__inner) {
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.main-photo:hover .main-img :deep(.el-image__inner) {
  transform: scale(1.04);
}
.img-error {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 13px;
  color: var(--c-muted);
}
.zoom-hint {
  position: absolute;
  right: 12px;
  bottom: 12px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 28px;
  padding: 0 10px;
  border-radius: var(--radius-xs);
  background: rgba(8, 17, 23, 0.78);
  color: var(--c-ink);
  font-size: 11.5px;
  font-weight: 600;
  pointer-events: none;
}

.thumbs {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.thumb-btn {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 0;
  border: none;
  background: transparent;
  cursor: pointer;
  text-align: left;
  min-width: 0;
}
.thumb-img {
  display: block;
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: var(--radius);
  overflow: hidden;
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
  transition: border-color 0.18s ease;
}
.thumb-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.thumb-btn:hover .thumb-img {
  border-color: var(--c-ink);
}
.thumb-btn.active .thumb-img {
  border-color: var(--c-ink);
  box-shadow: 0 0 0 1px var(--c-ink);
}
.thumb-label {
  font-size: 11.5px;
  font-weight: 500;
  color: var(--c-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.thumb-btn.active .thumb-label {
  color: var(--c-ink);
  font-weight: 700;
}

.info {
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.title {
  margin-top: 14px;
  font-family: var(--font-display);
  font-size: clamp(26px, 2.4vw, 32px);
  font-weight: 800;
  line-height: 1.3;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.lead {
  margin-top: 10px;
  font-size: 14px;
  line-height: 1.85;
  color: var(--c-ink-2);
}
.rating-row {
  margin-top: 14px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.rating-row i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--c-line-strong);
}
.score {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 14px;
  font-weight: 800;
  color: var(--c-ink);
}
.score .el-icon {
  color: var(--c-sun);
  font-size: 15px;
}

.price-block {
  margin-top: 22px;
  padding: 18px 0;
  border-top: 1px solid var(--c-line);
  border-bottom: 1px solid var(--c-line);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
}
.price-xl small {
  font-size: 15px;
}
.price-xl strong {
  font-size: 36px;
  line-height: 1;
  letter-spacing: -0.03em;
}
.price-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-left: auto;
}

.spec-area {
  margin-top: 22px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.spec-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.spec-label {
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--c-muted);
}
.spec-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.spec-opt {
  height: 38px;
  padding: 0 16px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-ink-2);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
}
.spec-opt:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
}
.spec-opt.active {
  border-color: var(--c-ink);
  background: var(--c-primary);
  color: var(--c-on-primary);
  font-weight: 700;
}

.qty-row {
  margin-top: 22px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.stock-tip {
  font-size: 12px;
  color: var(--c-muted);
}

.actions {
  margin-top: 24px;
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  gap: 12px;
}
.act-btn {
  width: 100%;
  padding: 0 16px;
}

.assure-list {
  margin-top: 24px;
  padding-top: 18px;
  border-top: 1px solid var(--c-line);
  display: flex;
  flex-wrap: wrap;
  gap: 10px 20px;
}
.assure-list li {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.assure-list .el-icon {
  color: var(--c-muted);
  font-size: 15px;
}
.tiny-tip {
  margin-top: 16px;
  font-size: 12px;
  line-height: 1.75;
  color: var(--c-muted);
}

/* ---------- 下方分区 ---------- */
.detail-section {
  margin-top: 72px;
}
.story-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(0, 0.75fr);
  gap: 48px;
  align-items: start;
}
.story-main {
  min-width: 0;
}
.para {
  font-size: 14.5px;
  line-height: 2;
  color: var(--c-ink-2);
}
.para + .para {
  margin-top: 14px;
}
.sell-grid {
  margin-top: 28px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}
.sell-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 18px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
}
.sell-card strong {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
}
.sell-card p {
  font-size: 12.5px;
  line-height: 1.75;
  color: var(--c-muted);
}

.param-card {
  padding: 20px 22px 8px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
}
.param-card h3 {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
  margin-bottom: 6px;
}
.param-row {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 11px 0;
  border-top: 1px solid var(--c-line);
  font-size: 13px;
}
.param-row dt {
  width: 68px;
  flex-shrink: 0;
  color: var(--c-muted);
  font-weight: 500;
}
.param-row dd {
  margin: 0;
  flex: 1;
  min-width: 0;
  color: var(--c-ink);
  font-weight: 600;
  line-height: 1.65;
  word-break: break-word;
}

/* 评价 */
.rv-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
}
.rv-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 22px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.rv-card:hover {
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-sm);
}
.rv-top {
  display: flex;
  align-items: center;
  gap: 10px;
}
.rv-top img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  border: 1px solid var(--c-line);
}
.rv-meta {
  flex: 1;
  min-width: 0;
}
.rv-meta strong {
  display: block;
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.rv-meta span {
  display: block;
  font-size: 11.5px;
  color: var(--c-muted);
}
.stars {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: var(--c-sun);
  font-size: 13px;
  flex-shrink: 0;
}
.rv-text {
  flex: 1;
  font-size: 13.5px;
  line-height: 1.85;
  color: var(--c-ink-2);
}
.rv-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--c-line);
}

/* 推荐 */
.rec-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 20px;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1024px) {
  .main-grid {
    gap: 32px;
  }
  .rv-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .rec-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .story-grid {
    grid-template-columns: 1fr;
    gap: 28px;
  }
}
@media (max-width: 900px) {
  .main-grid {
    grid-template-columns: 1fr;
    gap: 28px;
  }
  .sell-grid {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 768px) {
  .detail-section {
    margin-top: 48px;
  }
  .rv-grid {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 640px) {
  .crumb {
    padding-top: 24px;
  }
  .thumbs {
    gap: 8px;
  }
  .thumb-label {
    font-size: 10.5px;
  }
  .actions {
    grid-template-columns: 1fr;
  }
  .price-xl strong {
    font-size: 32px;
  }
  .price-tags {
    margin-left: 0;
  }
  .rec-grid {
    gap: 12px;
  }
}
@media (max-width: 400px) {
  .rec-grid {
    grid-template-columns: 1fr;
  }
}
</style>
