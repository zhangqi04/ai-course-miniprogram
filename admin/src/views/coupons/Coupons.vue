<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">优惠券管理</span>
          <div>
            <el-button size="small" type="warning" @click="handleReset">重置领取</el-button>
            <el-button type="primary" size="small" @click="openDialog(null)">新增优惠券</el-button>
          </div>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 'fixed' ? 'danger' : 'warning'" size="small">
              {{ row.type === 'fixed' ? '满减' : '折扣' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="面值" width="100">
          <template #default="{ row }">
            <b>{{ row.type === 'fixed' ? '¥' + row.value : (row.value * 100) + '%' }}</b>
          </template>
        </el-table-column>
        <el-table-column label="最高减免" width="100">
          <template #default="{ row }">{{ row.maxAmount ? '¥' + row.maxAmount : '不限' }}</template>
        </el-table-column>
        <el-table-column prop="remainCount" label="剩余" width="80">
          <template #default="{ row }">{{ row.remainCount ?? '不限' }}</template>
        </el-table-column>
        <el-table-column label="有效期" width="250">
          <template #default="{ row }">
            {{ row.startTime ? row.startTime : '-' }} ~ {{ row.endTime ? row.endTime : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status !== 0 ? 'success' : 'danger'" size="small">
              {{ row.status !== 0 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDisable(row)" :disabled="row.status === 0">停用</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑优惠券' : '新增优惠券'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="优惠券名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="form.type">
            <el-radio value="fixed">满减（固定金额）</el-radio>
            <el-radio value="percent">折扣（百分比）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="form.type === 'fixed' ? '减免金额' : '折扣率'">
          <el-input-number
            v-model="form.value"
            :precision="form.type === 'fixed' ? 2 : 2"
            :min="0"
            :step="form.type === 'fixed' ? 50 : 0.05"
            :max="form.type === 'fixed' ? 9999 : 1"
          />
          <span style="margin-left: 8px; color: #999; font-size: 12px;">
            {{ form.type === 'fixed' ? '元' : '如0.85=8.5折' }}
          </span>
        </el-form-item>
        <el-form-item label="折扣上限(元)" v-if="form.type === 'percent'">
          <el-input-number v-model="form.maxAmount" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="使用说明">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="-1" />
          <span style="margin-left: 8px; color: #999; font-size: 12px;">-1 表示不限量</span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="不选则即时生效" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="不选则永不过期" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listCoupons, addCoupon, updateCoupon, disableCoupon, resetCouponClaims } from '@/api/coupons'

const loading = ref(false)
const list = ref([])
const page = ref(1)
const size = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)

const form = ref({
  name: '', type: 'fixed', value: 100, maxAmount: null,
  description: '', totalCount: -1, startTime: '', endTime: '', status: 1
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await listCoupons({ page: page.value, size: size.value })
    list.value = res.records || []
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true; editId.value = row.id
    form.value = { ...row }
  } else {
    isEdit.value = false; editId.value = null
    form.value = { name: '', type: 'fixed', value: 100, maxAmount: null, description: '', totalCount: -1, startTime: '', endTime: '', status: 1 }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.name) { ElMessage.warning('请输入名称'); return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateCoupon(editId.value, form.value)
    } else {
      await addCoupon(form.value)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch {} finally { submitting.value = false }
}

async function handleDisable(row) {
  try {
    await ElMessageBox.confirm('确定停用该优惠券吗？', '提示')
    await disableCoupon(row.id)
    ElMessage.success('已停用')
    await loadData()
  } catch {}
}

async function handleReset() {
  try {
    await ElMessageBox.confirm('确定重置所有优惠券的领取记录吗？\n所有用户已领取的优惠券将被清空，恢复初始数量。', '确认重置', { type: 'warning', confirmButtonText: '确定重置', cancelButtonText: '取消' })
    await resetCouponClaims()
    ElMessage.success('已重置所有领取记录')
    await loadData()
  } catch {}
}
</script>
