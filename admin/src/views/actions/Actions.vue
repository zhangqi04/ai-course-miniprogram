<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">行为埋点
            <el-tag type="info" size="small" style="margin-left:8px;">用户行为数据</el-tag>
          </span>
          <span style="color:#999; font-size:13px;">共 {{ total }} 条记录</span>
        </div>
      </template>

      <!-- 筛选栏 -->
      <div style="margin-bottom: 16px; display: flex; gap: 12px; flex-wrap: wrap;">
        <el-select v-model="actionTypeFilter" clearable placeholder="行为类型" style="width: 180px" @change="handleFilter">
          <el-option label="全部类型" value="" />
          <el-option label="访问首页 view_home" value="view_home" />
          <el-option label="点击报名 click_signup" value="click_signup" />
          <el-option label="点击购买 click_buy" value="click_buy" />
          <el-option label="点击试听 click_trial" value="click_trial" />
          <el-option label="点击优惠券 click_coupon" value="click_coupon" />
          <el-option label="领取优惠券 claim_coupon" value="claim_coupon" />
          <el-option label="提交留资 submit_contact" value="submit_contact" />
          <el-option label="点击微信 click_wechat" value="click_wechat" />
          <el-option label="领取资料 claim_material" value="claim_material" />
          <el-option label="浏览试听列表 view_trial" value="view_trial" />
          <el-option label="浏览学员反馈 view_review" value="view_review" />
        </el-select>

        <el-select v-model="channelFilter" clearable placeholder="来源渠道" style="width: 150px" @change="handleFilter">
          <el-option label="全部渠道" value="" />
          <el-option label="B站" value="bilibili" />
          <el-option label="小红书" value="xiaohongshu" />
          <el-option label="朋友圈" value="pengyouquan" />
          <el-option label="社群" value="shequn" />
          <el-option label="视频号" value="shipinhao" />
          <el-option label="其他" value="other" />
        </el-select>

        <el-button type="primary" @click="handleFilter">查询</el-button>
        <el-button @click="resetFilter">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="actions" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userId" label="用户ID" width="90">
          <template #default="{ row }">{{ row.userId || '-' }}</template>
        </el-table-column>
        <el-table-column prop="actionType" label="行为类型" width="180">
          <template #default="{ row }">
            <el-tag size="small" :type="actionTagType(row.actionType)">{{ row.actionType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="actionValue" label="关联值" width="120">
          <template #default="{ row }">{{ row.actionValue || '-' }}</template>
        </el-table-column>
        <el-table-column prop="channel" label="渠道" width="120">
          <template #default="{ row }">
            <el-tag size="small" type="info" v-if="row.channel">{{ row.channel }}</el-tag>
            <span v-else style="color:#ccc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="page" label="页面" min-width="180">
          <template #default="{ row }">
            <span style="font-size:12px; color:#666;">{{ row.page || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="扩展数据" min-width="200">
          <template #default="{ row }">
            <el-popover v-if="row.extraData" placement="left" width="300" trigger="hover">
              <template #reference>
                <el-button link size="small" type="primary">查看</el-button>
              </template>
              <pre style="font-size:12px; white-space:pre-wrap; word-break:break-all;">{{ formatExtra(row.extraData) }}</pre>
            </el-popover>
            <span v-else style="color:#ccc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>

      <!-- 分页 -->
      <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[30, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchActions"
          @current-change="fetchActions"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listActions } from '@/api/users'

const loading = ref(false)
const actions = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(30)
const actionTypeFilter = ref('')
const channelFilter = ref('')

onMounted(fetchActions)

async function fetchActions() {
  loading.value = true
  try {
    const res = await listActions({
      page: currentPage.value,
      size: pageSize.value,
      actionType: actionTypeFilter.value,
      channel: channelFilter.value
    })
    actions.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载行为数据失败', e)
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  currentPage.value = 1
  fetchActions()
}

function resetFilter() {
  actionTypeFilter.value = ''
  channelFilter.value = ''
  currentPage.value = 1
  fetchActions()
}

function formatExtra(raw) {
  try {
    return JSON.stringify(JSON.parse(raw), null, 2)
  } catch {
    return raw
  }
}

function actionTagType(type) {
  const map = {
    click_buy: 'danger',
    click_signup: 'danger',
    claim_coupon: 'warning',
    submit_contact: 'warning',
    view_home: 'info',
    click_trial: 'success',
    view_trial: 'success',
    view_review: '',
    click_wechat: '',
    claim_material: 'warning'
  }
  return map[type] || ''
}
</script>
