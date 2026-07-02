<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">线索管理
            <el-tag type="info" size="small" style="margin-left:8px;">lead_contact 表</el-tag>
          </span>
          <el-button type="success" @click="handleExport">导出 Excel</el-button>
        </div>
      </template>

      <!-- 筛选栏 -->
      <div style="margin-bottom: 16px; display: flex; gap: 12px; flex-wrap: wrap; align-items: center;">
        <el-select v-model="channelFilter" clearable placeholder="来源渠道" style="width: 150px" @change="handleFilter">
          <el-option label="全部渠道" value="" />
          <el-option label="B站" value="bilibili" />
          <el-option label="小红书" value="xiaohongshu" />
          <el-option label="朋友圈" value="pengyouquan" />
          <el-option label="社群" value="shequn" />
          <el-option label="视频号" value="shipinhao" />
          <el-option label="其他" value="other" />
        </el-select>
        <el-select v-model="followFilter" clearable placeholder="跟进状态" style="width: 140px" @change="handleFilter">
          <el-option label="全部状态" value="" />
          <el-option label="未跟进" :value="0" />
          <el-option label="已联系" :value="1" />
          <el-option label="已转化" :value="2" />
          <el-option label="无意向" :value="3" />
        </el-select>
        <el-button type="primary" @click="handleFilter">筛选</el-button>
        <span style="line-height:32px; color:#999; font-size:13px;">共 {{ total }} 条线索</span>
      </div>

      <!-- 表格 -->
      <el-table :data="leads" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="phone" label="手机号" width="140">
          <template #default="{ row }">
            <span style="color:#1677ff; font-weight:500;">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="wechatId" label="微信号" width="130">
          <template #default="{ row }">
            <span style="color:#1677ff;">{{ row.wechatId || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="learningGoal" label="学习目标" width="110">
          <template #default="{ row }">
            <el-tag v-if="row.learningGoal" size="small" type="success">{{ row.learningGoal }}</el-tag>
            <span v-else style="color:#ccc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="channel" label="来源渠道" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="channelTagType(row.channel)">
              {{ channelName(row.channel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="page" label="留资页面" min-width="160">
          <template #default="{ row }">
            <span style="font-size:12px; color:#888;">{{ row.page || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="跟进状态" width="120">
          <template #default="{ row }">
            <el-tag :type="followTagType(row.followStatus)" size="small">
              {{ followStatusText(row.followStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="留资时间" width="170">
          <template #default="{ row }">{{ row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link size="small" type="primary" @click="openFollow(row)">跟进</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="loadLeads"
        />
      </div>
    </el-card>

    <!-- 跟进状态更新弹窗 -->
    <el-dialog v-model="followDialogVisible" title="更新跟进状态" width="480px">
      <el-form :model="followForm" label-width="90px">
        <el-form-item label="手机号">
          <span style="color:#1677ff;">{{ currentLead?.phone || '-' }}</span>
        </el-form-item>
        <el-form-item label="微信号">
          <span>{{ currentLead?.wechatId || '-' }}</span>
        </el-form-item>
        <el-form-item label="跟进状态" required>
          <el-radio-group v-model="followForm.followStatus">
            <el-radio :value="0">未跟进</el-radio>
            <el-radio :value="1">已联系</el-radio>
            <el-radio :value="2">已转化</el-radio>
            <el-radio :value="3">无意向</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="跟进备注">
          <el-input
            v-model="followForm.followRemark"
            type="textarea"
            :rows="3"
            placeholder="记录跟进情况（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="followSaving" @click="saveFollow">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listLeads, exportLeads, updateLeadFollow } from '@/api/users'

const loading = ref(false)
const leads = ref([])
const page = ref(1)
const size = ref(20)
const total = ref(0)
const channelFilter = ref('')
const followFilter = ref('')

// 跟进弹窗
const followDialogVisible = ref(false)
const followSaving = ref(false)
const currentLead = ref(null)
const followForm = ref({ followStatus: 0, followRemark: '' })

const channelMap = {
  bilibili: 'B站', xiaohongshu: '小红书', pengyouquan: '朋友圈',
  shequn: '社群', shipinhao: '视频号', other: '其他', direct: '直接'
}

onMounted(() => loadLeads())

async function loadLeads() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (channelFilter.value) params.channel = channelFilter.value
    if (followFilter.value !== '') params.followStatus = followFilter.value
    const res = await listLeads(params)
    leads.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  loadLeads()
}

function channelName(ch) {
  return channelMap[ch] || ch || '直接'
}

function channelTagType(ch) {
  const map = { bilibili: 'danger', xiaohongshu: 'warning', pengyouquan: 'success', shequn: 'primary', shipinhao: 'info' }
  return map[ch] || ''
}

function followStatusText(status) {
  const map = { 0: '未跟进', 1: '已联系', 2: '已转化', 3: '无意向' }
  return map[status] ?? '未知'
}

function followTagType(status) {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return map[status] ?? 'info'
}

function openFollow(row) {
  currentLead.value = row
  followForm.value = {
    followStatus: row.followStatus ?? 0,
    followRemark: row.followRemark || ''
  }
  followDialogVisible.value = true
}

async function saveFollow() {
  followSaving.value = true
  try {
    await updateLeadFollow(currentLead.value.id, followForm.value)
    ElMessage.success('跟进状态已更新')
    followDialogVisible.value = false
    loadLeads()
  } catch {
    ElMessage.error('更新失败，请重试')
  } finally {
    followSaving.value = false
  }
}

async function handleExport() {
  try {
    ElMessage.info('正在导出，请稍候...')
    const params = {}
    if (channelFilter.value) params.channel = channelFilter.value
    if (followFilter.value !== '') params.followStatus = followFilter.value
    await exportLeads(params)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败，请重试')
  }
}
</script>

<style scoped>
.page-card { border-radius: 12px; }
</style>
