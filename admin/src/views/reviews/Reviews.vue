<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">评价管理</span>
          <el-button type="primary" size="small" @click="openDialog(null)">新增评价</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="studentName" label="学员" width="100" />
        <el-table-column label="评分" width="100">
          <template #default="{ row }">
            <span v-for="s in row.rating" :key="s" style="color: #faad14;">★</span>
            <span v-for="s in 5 - row.rating" :key="s" style="color: #eee;">☆</span>
          </template>
        </el-table-column>
        <el-table-column label="评价内容" min-width="300">
          <template #default="{ row }">
            <el-text line-clamp="2">{{ row.content }}</el-text>
          </template>
        </el-table-column>
        <el-table-column prop="employmentInfo" label="就业信息" width="160">
          <template #default="{ row }">{{ row.employmentInfo || '-' }}</template>
        </el-table-column>
        <el-table-column label="排序" width="70" prop="sortOrder" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="list.length === 0 && !loading" style="padding: 40px; text-align: center; color: #999;">
        暂无评价
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑评价' : '新增评价'" width="650px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学员名称" required>
          <el-input v-model="form.studentName" />
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="form.rating" :max="5" show-text />
        </el-form-item>
        <el-form-item label="评价内容" required>
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="头像URL">
          <el-input v-model="form.avatar" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="标签（逗号分隔）">
          <el-input v-model="tagsText" placeholder="如：零基础友好,实战项目多,讲师负责" />
        </el-form-item>
        <el-form-item label="就业信息">
          <el-input v-model="form.employmentInfo" placeholder="如：已拿到AI岗位offer" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="显示">
          <el-radio-group v-model="form.isShow">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listReviews, addReview, updateReview, deleteReview } from '@/api/reviews'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)

const form = ref({
  studentName: '', rating: 5, content: '', avatar: '',
  tags: [], employmentInfo: '', sortOrder: 0, isShow: 1
})

const tagsText = computed({
  get: () => (form.value.tags || []).join(','),
  set: val => { form.value.tags = val ? val.split(',').map(s => s.trim()).filter(Boolean) : [] }
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    list.value = await listReviews() || []
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true; editId.value = row.id
    form.value = { ...row, tags: row.tags || [] }
  } else {
    isEdit.value = false; editId.value = null
    form.value = { studentName: '', rating: 5, content: '', avatar: '', tags: [], employmentInfo: '', sortOrder: 0, isShow: 1 }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.studentName || !form.value.content) {
    ElMessage.warning('请填写学员名称和评价内容')
    return
  }
  submitting.value = true
  try {
    // 后端 SaveReviewRequest.tags 是 String 类型，需要把数组转成 JSON 字符串
    const payload = { ...form.value }
    if (Array.isArray(payload.tags)) {
      payload.tags = JSON.stringify(payload.tags)
    }
    if (isEdit.value) {
      await updateReview(editId.value, payload)
    } else {
      await addReview(payload)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch (e) {
    ElMessage.error('操作失败：' + (e.message || '请重试'))
  } finally { submitting.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该评价吗？（将隐藏不展示）', '提示')
    await deleteReview(row.id)
    ElMessage.success('已删除')
    await loadData()
  } catch {}
}
</script>
