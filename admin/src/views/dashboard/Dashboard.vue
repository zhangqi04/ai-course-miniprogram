<template>
  <div class="dashboard-page">
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in statCards" :key="card.key">
        <el-card shadow="never" class="stat-card">
          <div class="stat-card-inner">
            <div class="stat-info">
              <div class="stat-label">{{ card.label }}</div>
              <div class="stat-value">
                {{ card.suffix ? (data[card.key] ?? '-') + card.suffix : (data[card.key] ?? '-') }}
              </div>
            </div>
            <div class="stat-icon" :style="{ background: card.bg }">
              <el-icon :size="28" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 渠道来源分布 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span style="font-weight: 600">渠道来源分布</span>
      </template>
      <div v-if="channelStats.length === 0" class="empty-text">暂无数据</div>
      <div v-else class="channel-list">
        <div class="channel-item" v-for="item in channelStats" :key="item.channel">
          <span class="channel-name">{{ channelMap[item.channel] || item.channel }}</span>
          <el-progress
            :percentage="calcPercent(item.count)"
            :stroke-width="20"
            :format="() => item.count + '人'"
          />
        </div>
      </div>
    </el-card>

    <!-- 各渠道转化分析 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span style="font-weight: 600">渠道转化分析</span>
      </template>
      <div v-if="channelConversions.length === 0" class="empty-text">暂无数据</div>
      <el-table v-else :data="channelConversions" stripe style="width: 100%">
        <el-table-column prop="channelName" label="渠道" width="120" />
        <el-table-column prop="pageViews" label="访问量" width="110" />
        <el-table-column prop="leads" label="留资数" width="110" />
        <el-table-column prop="orders" label="订单数" width="110" />
        <el-table-column label="转化率" width="110">
          <template #default="{ row }">
            <span :style="{ color: row.conversionRate > 0 ? '#52c41a' : '#ccc', fontWeight: row.conversionRate > 0 ? 600 : 400 }">
              {{ row.conversionRate }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column label="漏斗">
          <template #default="{ row }">
            <div style="display:flex; height:16px; border-radius:8px; overflow:hidden; background:#f0f0f0;">
              <div :style="{ width:'100%', background:'#4A90D9' }" :title="'访问 '+row.pageViews"></div>
              <div :style="{ width: row.pageViews>0 ? Math.round(row.leads/row.pageViews*100)+'%' : '0%', background:'#fa8c16', minWidth: row.leads>0?'4px':'0' }" :title="'留资 '+row.leads"></div>
              <div :style="{ width: row.pageViews>0 ? Math.round(row.orders/row.pageViews*100)+'%' : '0%', background:'#f5222d', minWidth: row.orders>0?'4px':'0' }" :title="'订单 '+row.orders"></div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 近7日趋势图 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span style="font-weight: 600">近7日行为趋势</span>
      </template>
      <div ref="chartRef" style="width: 100%; height: 320px;"></div>
    </el-card>

    <!-- 快速入口 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span style="font-weight: 600">快捷操作</span>
      </template>
      <el-row :gutter="16">
        <el-col :span="6" v-for="item in quickLinks" :key="item.path">
          <el-card shadow="hover" class="quick-card" @click="goTo(item.path)">
            <el-icon :size="32" :color="item.color"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboard } from '@/api/dashboard'
import * as echarts from 'echarts/core'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([LineChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

const router = useRouter()
const data = ref({})
const channelStats = ref([])
const channelConversions = ref([])
const chartRef = ref(null)
let chartInstance = null

const statCards = [
  { key: 'totalUsers',           label: '累计用户',    icon: 'User',         bg: '#4A90D9' },
  { key: 'todayNewUsers',        label: '今日新增',    icon: 'UserFilled',   bg: '#52c41a' },
  { key: 'totalPageViews',       label: '总访问量',    icon: 'View',         bg: '#722ed1' },
  { key: 'totalLeads',           label: '留资线索',    icon: 'PhoneFilled',  bg: '#fa8c16' },
  { key: 'totalOrders',          label: '累计订单',    icon: 'List',         bg: '#eb2f96' },
  { key: 'totalCouponClaims',    label: '优惠券领取',  icon: 'Ticket',       bg: '#f5222d' },
  { key: 'leadsConversionRate',  label: '线索转化率',  icon: 'TrendCharts',  bg: '#13c2c2', suffix: '%' },
  { key: 'todayOrders',          label: '今日订单',    icon: 'ShoppingCart', bg: '#1890ff' },
]

const channelMap = {
  bilibili: 'B站', xiaohongshu: '小红书', pengyouquan: '朋友圈',
  shequn: '社群', shipinhao: '视频号', douyin: '抖音',
  search: '搜索引擎', referral: '朋友推荐',
  direct: '直接访问', other: '其他渠道'
}

const quickLinks = [
  { path: '/course-config',  label: '课程配置',  icon: 'Setting',        color: '#4A90D9' },
  { path: '/landing-config', label: '落地页配置', icon: 'PictureFilled',  color: '#722ed1' },
  { path: '/trial-lessons',  label: '试听课',    icon: 'VideoPlay',      color: '#52c41a' },
  { path: '/leads',          label: '线索管理',  icon: 'PhoneFilled',    color: '#fa8c16' },
  { path: '/orders',         label: '订单',      icon: 'List',           color: '#f5222d' },
]

const totalCount = computed(() => channelStats.value.reduce((s, c) => s + c.count, 0))

function calcPercent(count) {
  if (totalCount.value === 0) return 0
  return Math.round((count / totalCount.value) * 100)
}

function goTo(path) { router.push(path) }

function renderChart(uvTrend, signupTrend) {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  const dates = uvTrend.map(p => p.date)
  chartInstance.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['访问量', '报名点击'] },
    grid: { left: 40, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '访问量', type: 'line',
        data: uvTrend.map(p => p.count),
        smooth: true, itemStyle: { color: '#4A90D9' },
        areaStyle: { color: 'rgba(74,144,217,0.1)' }
      },
      {
        name: '报名点击', type: 'line',
        data: signupTrend.map(p => p.count),
        smooth: true, itemStyle: { color: '#52c41a' },
        areaStyle: { color: 'rgba(82,196,26,0.1)' }
      }
    ]
  })
}

onMounted(async () => {
  try {
    const res = await getDashboard()
    data.value = res
    channelStats.value = res.channelStats || []
    channelConversions.value = res.channelConversions || []
    await nextTick()
    renderChart(res.uvTrend || [], res.signupTrend || [])
  } catch (e) {
    console.error('加载数据看板失败', e)
  }
})
</script>

<style scoped>
.dashboard-page { max-width: 1400px; }

.stat-card { border-radius: 12px; margin-bottom: 20px; }
.stat-card-inner { display: flex; justify-content: space-between; align-items: center; }
.stat-value { font-size: 28px; font-weight: 700; color: #1a1a2e; margin-top: 8px; }
.stat-label { font-size: 14px; color: #999; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }

.section-card { border-radius: 12px; margin-bottom: 20px; }

.channel-list { display: flex; flex-direction: column; gap: 16px; }
.channel-item { display: flex; align-items: center; gap: 16px; }
.channel-name { width: 80px; font-size: 14px; color: #333; flex-shrink: 0; }

.quick-card {
  border-radius: 12px; cursor: pointer;
  display: flex; flex-direction: column;
  align-items: center; gap: 12px;
  padding: 16px; font-size: 14px;
  color: #666; text-align: center;
}
.quick-card:hover { color: #4A90D9; }

.empty-text { color: #999; font-size: 14px; text-align: center; padding: 20px; }
</style>
