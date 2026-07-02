<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">用户管理</span>
          <el-button type="success" @click="handleExport">导出 Excel</el-button>
        </div>
      </template>

      <!-- 搜索 + 渠道筛选 -->
      <div class="search-bar" style="margin-bottom: 16px;">
        <el-input
          v-model="keyword"
          placeholder="搜索昵称/手机号/OpenID"
          clearable
          style="width: 280px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="channelFilter" clearable placeholder="来源渠道" style="width: 160px" @change="handleSearch">
          <el-option label="全部渠道" value="" />
          <el-option label="B站" value="bilibili" />
          <el-option label="小红书" value="xiaohongshu" />
          <el-option label="朋友圈" value="pengyouquan" />
          <el-option label="社群" value="shequn" />
          <el-option label="视频号" value="shipinhao" />
          <el-option label="其他" value="other" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="users" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="phone" label="手机号" width="130">
          <template #default="{ row }">{{ row.phone || '-' }}</template>
        </el-table-column>
        <el-table-column prop="wechatId" label="微信号" width="130">
          <template #default="{ row }">{{ row.wechatId || '-' }}</template>
        </el-table-column>
        <el-table-column prop="channel" label="来源渠道" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.channel || '直接' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="180">
          <template #default="{ row }">{{ row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" fixed="right">
          <template #default="{ row }">
            <el-tag v-if="row.status !== 0" type="success" size="small">正常</el-tag>
            <el-tag v-else type="danger" size="small">已禁用</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="loadUsers"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listUsers, exportUsers } from '@/api/users'

const loading = ref(false)
const users = ref([])
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')
const channelFilter = ref('')

onMounted(() => loadUsers())

async function loadUsers() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value, keyword: keyword.value }
    if (channelFilter.value) params.channel = channelFilter.value
    const res = await listUsers(params)
    users.value = res.records || []
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

function handleSearch() {
  page.value = 1
  loadUsers()
}

async function handleExport() {
  try {
    ElMessage.info('正在导出，请稍候...')
    const params = {}
    if (keyword.value) params.keyword = keyword.value
    if (channelFilter.value) params.channel = channelFilter.value
    await exportUsers(params)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败，请重试')
  }
}
</script>

<style scoped>
.search-bar { display: flex; gap: 12px; flex-wrap: wrap; }
</style>
