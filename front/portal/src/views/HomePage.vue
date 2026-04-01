<template>
  <div class="home-page">
    <!-- ==================== Section 1: Hero Banner ==================== -->
    <section class="hero-banner">
      <div class="hero-inner">
        <h1 class="hero-title">山东省一体化算力服务平台</h1>
        <p class="hero-subtitle">
          汇聚多品牌算力资源 · 全域算力监测 · 全链路算力服务 · 全场景灵活适配
        </p>
        <router-link to="/portal/power-market" class="hero-cta">
          进入算力市场
        </router-link>
      </div>
    </section>

    <!-- ==================== Section 2: Feature Highlights ==================== -->
    <section class="feature-highlights">
      <div class="section-inner">
        <h2 class="section-title">平台亮点</h2>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in featureItems" :key="item.title">
            <div class="feature-card">
              <div class="feature-icon">
                <el-icon :size="28">
                  <component :is="item.icon" />
                </el-icon>
              </div>
              <h3 class="feature-name">{{ item.title }}</h3>
              <p class="feature-desc">{{ item.description }}</p>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- ==================== Section 3: Statistics Panel ==================== -->
    <section class="statistics-panel">
      <div class="section-inner">
        <h2 class="section-title">算力统计</h2>
        <el-row :gutter="20" justify="center">
          <el-col
            v-for="stat in statisticsData"
            :key="stat.id"
            :span="Math.max(4, Math.floor(24 / (statisticsData.length || 1)))"
          >
            <div class="stat-counter">
              <div class="stat-value-row">
                <span class="stat-number">{{ animatedValues[stat.id] ?? 0 }}</span>
                <span class="stat-unit" v-if="stat.statUnit">{{ stat.statUnit }}</span>
              </div>
              <div class="stat-label">{{ stat.statLabel }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- ==================== Section 4: News Section ==================== -->
    <section class="news-section">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title">最新动态</h2>
          <router-link to="/portal/industry-info" class="more-link">
            更多 &gt;
          </router-link>
        </div>
        <el-row :gutter="20">
          <el-col :span="8" v-for="news in newsList" :key="news.id">
            <div class="news-card" @click="goToNewsDetail(news)">
              <div class="news-card-inner">
                <h3 class="news-title">{{ news.title }}</h3>
                <span class="news-date">{{ formatDate(news.publishDate) }}</span>
                <p class="news-summary">{{ news.summary }}</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </section>

    <!-- ==================== Section 5: Partner Logos ==================== -->
    <section class="partner-logos">
      <div class="section-inner">
        <h2 class="section-title">合作伙伴</h2>
        <div class="partner-row">
          <a
            v-for="partner in partnerList"
            :key="partner.id"
            :href="partner.website || 'javascript:void(0)'"
            :target="partner.website ? '_blank' : '_self'"
            rel="noopener noreferrer"
            class="partner-item"
            :title="partner.partnerName"
          >
            <img
              :src="`/api/file/download/${partner.logoFileId}`"
              :alt="partner.partnerName"
              class="partner-logo"
            />
          </a>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import { Box, Monitor, Link, SetUp } from '@element-plus/icons-vue'
import {
  getBanners,
  getStatistics,
  getHomeNews,
  getPartners,
  getHomeCases
} from '@/api'

// -------------------- Types --------------------

interface BannerItem {
  id: number
  title: string
  imageFileId: number
  linkUrl: string
  sortOrder: number
}

interface StatisticsItem {
  id: number
  statKey: string
  statValue: string
  statUnit: string
  statLabel: string
  sortOrder: number
}

interface NewsItem {
  id: number
  title: string
  summary: string
  publishDate: string
  category: string
}

interface PartnerItem {
  id: number
  partnerName: string
  logoFileId: number
  website: string
  sortOrder: number
}

interface CaseItem {
  id: number
  title: string
  industryTag: string
  enterpriseName: string
  coverImage: string
  publishDate: string
}

interface FeatureItem {
  icon: any
  title: string
  description: string
}

// -------------------- Router --------------------

const router = useRouter()

// -------------------- Static Data --------------------

const featureItems: FeatureItem[] = [
  {
    icon: markRaw(Box),
    title: '汇聚多品牌算力资源',
    description: '汇聚Nvidia、寒武纪、昇腾等多品牌算力资源'
  },
  {
    icon: markRaw(Monitor),
    title: '全域算力监测',
    description: '构建全维度算力监测体系，覆盖智能算力、网络运力等多类核心指标'
  },
  {
    icon: markRaw(Link),
    title: '全链路算力服务',
    description: '打造"撮合-交易-补贴"全链路服务'
  },
  {
    icon: markRaw(SetUp),
    title: '全场景灵活适配',
    description: '适配多维度弹性需求'
  }
]

// -------------------- Reactive Data --------------------

const bannerList = ref<BannerItem[]>([])
const statisticsData = ref<StatisticsItem[]>([])
const newsList = ref<NewsItem[]>([])
const partnerList = ref<PartnerItem[]>([])
const caseList = ref<CaseItem[]>([])
const animatedValues = reactive<Record<number, number>>({})

// -------------------- API Fetching --------------------

async function loadBanners() {
  try {
    const res = await getBanners()
    bannerList.value = res.data || []
  } catch (e) {
    console.error('Failed to load banners:', e)
  }
}

async function loadStatistics() {
  try {
    const res = await getStatistics()
    statisticsData.value = res.data || []
    // Start count-up animation for each stat
    statisticsData.value.forEach((stat) => {
      animatedValues[stat.id] = 0
      animateCountUp(stat)
    })
  } catch (e) {
    console.error('Failed to load statistics:', e)
  }
}

async function loadNews() {
  try {
    const res = await getHomeNews(6)
    newsList.value = res.data || []
  } catch (e) {
    console.error('Failed to load news:', e)
  }
}

async function loadPartners() {
  try {
    const res = await getPartners()
    partnerList.value = res.data || []
  } catch (e) {
    console.error('Failed to load partners:', e)
  }
}

async function loadCases() {
  try {
    const res = await getHomeCases(4)
    caseList.value = res.data || []
  } catch (e) {
    console.error('Failed to load cases:', e)
  }
}

// -------------------- Count-up Animation --------------------

function animateCountUp(stat: StatisticsItem) {
  const targetValue = parseFloat(stat.statValue) || 0
  if (targetValue === 0) {
    animatedValues[stat.id] = 0
    return
  }

  const duration = 2000 // 2 seconds
  const startTime = performance.now()
  // Determine if value is integer or decimal
  const isDecimal = stat.statValue.includes('.')
  const decimalPlaces = isDecimal
    ? (stat.statValue.split('.')[1] || '').length
    : 0

  function tick(currentTime: number) {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    // Ease-out cubic for smooth deceleration
    const easedProgress = 1 - Math.pow(1 - progress, 3)
    const currentValue = targetValue * easedProgress

    if (isDecimal) {
      animatedValues[stat.id] = parseFloat(currentValue.toFixed(decimalPlaces))
    } else {
      animatedValues[stat.id] = Math.round(currentValue)
    }

    if (progress < 1) {
      requestAnimationFrame(tick)
    } else {
      // Ensure final value is exact
      if (isDecimal) {
        animatedValues[stat.id] = parseFloat(targetValue.toFixed(decimalPlaces))
      } else {
        animatedValues[stat.id] = targetValue
      }
    }
  }

  requestAnimationFrame(tick)
}

// -------------------- Helpers --------------------

function formatDate(dateStr: string): string {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function goToNewsDetail(news: NewsItem) {
  // Navigate to industry-info detail page
  router.push(`/portal/industry-info?id=${news.id}`)
}

// -------------------- Lifecycle --------------------

onMounted(() => {
  loadBanners()
  loadStatistics()
  loadNews()
  loadPartners()
  loadCases()
})
</script>

<style scoped lang="scss">
/* ===== Section common ===== */
.section-inner {
  max-width: var(--max-width);
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  text-align: center;
  margin-bottom: 40px;
}

/* ===== Section 1: Hero Banner ===== */
.hero-banner {
  width: 100%;
  min-height: 350px;
  background: linear-gradient(135deg, #2B68C0, #3860F4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-inner {
  max-width: var(--max-width);
  width: 100%;
  padding: 60px 20px;
  text-align: center;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 20px;
  letter-spacing: 2px;
}

.hero-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 40px;
  line-height: 1.6;
}

.hero-cta {
  display: inline-block;
  padding: 12px 32px;
  font-size: 16px;
  font-weight: 500;
  color: var(--color-primary);
  background-color: #ffffff;
  border-radius: 4px;
  text-decoration: none;
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    background-color: #f0f5ff;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    transform: translateY(-1px);
  }
}

/* ===== Section 2: Feature Highlights ===== */
.feature-highlights {
  background-color: #ffffff;
  padding: 60px 0;
}

.feature-card {
  text-align: center;
  padding: 30px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: default;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }
}

.feature-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #E1E8FF;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: var(--color-primary);
}

.feature-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

.feature-desc {
  font-size: 14px;
  color: var(--color-text-regular);
  line-height: 1.6;
}

/* ===== Section 3: Statistics Panel ===== */
.statistics-panel {
  background-color: var(--color-bg-light);
  padding: 60px 0;
}

.stat-counter {
  text-align: center;
  padding: 20px 10px;
}

.stat-value-row {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
  margin-bottom: 12px;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-primary);
  font-variant-numeric: tabular-nums;
}

.stat-unit {
  font-size: 16px;
  font-weight: 500;
  color: var(--color-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-regular);
}

/* ===== Section 4: News Section ===== */
.news-section {
  background-color: #ffffff;
  padding: 60px 0;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  margin-bottom: 40px;

  .section-title {
    margin-bottom: 0;
  }

  .more-link {
    position: absolute;
    right: 0;
    font-size: 14px;
    color: var(--color-text-secondary);
    text-decoration: none;
    transition: color 0.2s ease;

    &:hover {
      color: var(--color-primary);
    }
  }
}

.news-card {
  background-color: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 20px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    border-color: var(--color-primary);
  }
}

.news-card-inner {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.news-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.news-date {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.news-summary {
  font-size: 14px;
  color: var(--color-text-regular);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ===== Section 5: Partner Logos ===== */
.partner-logos {
  background-color: var(--color-bg-page);
  padding: 60px 0;
}

.partner-row {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 30px;
}

.partner-item {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
}

.partner-logo {
  width: 100px;
  height: auto;
  object-fit: contain;
  filter: grayscale(100%);
  opacity: 0.7;
  transition: all 0.3s ease;

  &:hover {
    filter: grayscale(0%);
    opacity: 1;
    transform: scale(1.05);
  }
}
</style>
