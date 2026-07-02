<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">章节管理</span>
          <el-button type="primary" size="small" @click="openDialog(null)">新增章节</el-button>
        </div>
      </template>

      <el-table :data="chapters" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="章节名称" min-width="200">
          <template #default="{ row }">{{ row.chapterName }}</template>
        </el-table-column>
        <el-table-column prop="lessonCount" label="课时数" width="80" />
        <el-table-column prop="duration" label="时长" width="120">
          <template #default="{ row }">{{ row.duration || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="chapters.length === 0 && !loading" class="empty-text" style="padding: 40px; text-align: center; color: #999;">
        暂无章节，点击"新增章节"添加
      </div>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑章节' : '新增章节'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="章节名称" required>
          <el-input v-model="form.chapterName" />
        </el-form-item>
        <el-form-item label="课时数">
          <el-input-number v-model="form.lessonCount" :min="0" />
        </el-form-item>
        <el-form-item label="时长描述">
          <el-input v-model="form.duration" placeholder="如：2小时30分" />
        </el-form-item>
        <el-form-item label="排序权重">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { listChapters, addChapter, updateChapter, deleteChapter } from '@/api/course'

const loading = ref(false)
const chapters = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)

const form = ref({
  chapterName: '',
  lessonCount: 0,
  duration: '',
  sortOrder: 0
})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    chapters.value = await listChapters() || []
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    form.value = {
      chapterName: row.chapterName,
      lessonCount: row.lessonCount,
      duration: row.duration || '',
      sortOrder: row.sortOrder
    }
  } else {
    isEdit.value = false
    editId.value = null
    form.value = { chapterName: '', lessonCount: 0, duration: '', sortOrder: 0 }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.chapterName) {
    ElMessage.warning('请输入章节名称')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateChapter(editId.value, form.value)
    } else {
      form.value.courseId = 1
      await addChapter(form.value)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch {} finally { submitting.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该章节吗？', '提示')
    await deleteChapter(row.id)
    ElMessage.success('删除成功')
    await loadData()
  } catch {}
}
</script>
