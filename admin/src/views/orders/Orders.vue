<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">订单管理</span>
          <el-button type="success" @click="handleExport">导出 Excel</el-button>
        </div>
      </template>

      <!-- 筛选 -->
      <div style="margin-bottom: 16px; display: flex; gap: 12px;">
        <el-select v-model="channelFilter" placeholder="渠道筛选" clearable style="width: 160px" @change="handleFilter">
          <el-option label="全部" value="" />
          <el-option label="B站" value="bilibili" />
          <el-option label="小红书" value="xiaohongshu" />
          <el-option label="朋友圈" value="pengyouquan" />
          <el-option label="社群" value="shequn" />
          <el-option label="视频号" value="shipinhao" />
        </el-select>
      </div>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column label="课程价格" width="100">
          <template #default="{ row }">¥{{ row.originalPrice }}</template>
        </el-table-column>
        <el-table-column label="优惠减免" width="100">
          <template #default="{ row }">
            <span style="color: #52c41a;" v-if="row.discountAmount > 0">-¥{{ row.discountAmount }}</span>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
        <el-table-column label="实付" width="100">
          <template #default="{ row }">
            <b style="color: #f5222d;">¥{{ row.finalPrice }}</b>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="channel" label="渠道" width="100">
          <template #default="{ row }">{{ row.channel || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="备注" min-width="160">
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="loadData"
        />
      </div>

      <div v-if="list.length === 0 && !loading" style="padding: 40px; text-align: center; color: #999;">
        暂无订单记录
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listOrders, exportOrders } from '@/api/orders'

const loading = ref(false)
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const channelFilter = ref('')

onMounted(() => loadData())

function statusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[status] || ''
}

function statusText(status) {
  const map = { 0: '待处理', 1: '已跳转', 2: '已取消' }
  return map[status] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (channelFilter.value) params.channel = channelFilter.value
    const res = await listOrders(params)
    list.value = res.records || []
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

function handleFilter() {
  page.value = 1
  loadData()
}

async function handleExport() {
  try {
    ElMessage.info('正在导出，请稍候...')
    const params = {}
    if (channelFilter.value) params.channel = channelFilter.value
    await exportOrders(params)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败，请重试')
  }
}
</script>
