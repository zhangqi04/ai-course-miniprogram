<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">试听课管理</span>
          <el-button type="primary" size="small" @click="openDialog(null)">新增试听课</el-button>
        </div>
      </template>

      <el-table :data="lessons" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="标题" min-width="180">
          <template #default="{ row }">{{ row.title }}</template>
        </el-table-column>
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.lessonType === 'external' ? 'warning' : 'primary'" size="small">
              {{ row.lessonType === 'external' ? '外链' : '视频' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长(秒)" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑试听课' : '新增试听课'" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="课程标题" required>
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="form.summary" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="封面图URL">
          <el-input v-model="form.coverImage" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="课程类型" required>
          <el-radio-group v-model="form.lessonType">
            <el-radio value="video">内嵌视频</el-radio>
            <el-radio value="external">外链跳转</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="视频URL" v-if="form.lessonType === 'video'">
          <el-input v-model="form.videoUrl" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="时长（秒）" v-if="form.lessonType === 'video'">
          <el-input-number v-model="form.duration" :min="0" />
        </el-form-item>
        <el-form-item label="外链地址" v-if="form.lessonType === 'external'">
          <el-input v-model="form.externalLink" placeholder="小鹅通试听链接" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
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
import { listTrialLessons, addTrialLesson, updateTrialLesson, deleteTrialLesson } from '@/api/course'

const loading = ref(false)
const lessons = ref([])
const page = ref(1)
const size = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)

const form = ref({
  title: '', summary: '', coverImage: '',
  lessonType: 'video', videoUrl: '', duration: 0,
  externalLink: '', sortOrder: 0, status: 1
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await listTrialLessons({ page: page.value, size: size.value })
    lessons.value = res.records || []
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true; editId.value = row.id
    form.value = { ...row }
  } else {
    isEdit.value = false; editId.value = null
    form.value = { title: '', summary: '', coverImage: '', lessonType: 'video', videoUrl: '', duration: 0, externalLink: '', sortOrder: 0, status: 1 }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.title) { ElMessage.warning('请输入标题'); return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateTrialLesson(editId.value, form.value)
    } else {
      await addTrialLesson(form.value)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch {} finally { submitting.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定下架该试听课吗？', '提示')
    await deleteTrialLesson(row.id)
    ElMessage.success('已下架')
    await loadData()
  } catch {}
}
</script>
