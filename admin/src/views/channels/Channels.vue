<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">来源渠道管理</span>
          <el-button type="primary" size="small" @click="openDialog(null)">新增渠道</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="渠道名称" width="140" />
        <el-table-column prop="code" label="渠道编码" width="140">
          <template #default="{ row }">
            <el-tag size="small">{{ row.code }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="200">
          <template #default="{ row }">{{ row.description || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.isActive === 1" type="success" size="small">启用</el-tag>
            <el-tag v-else type="danger" size="small">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="list.length === 0 && !loading" style="padding: 40px; text-align: center; color: #999;">
        暂无渠道，点击上方「新增渠道」添加
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑渠道' : '新增渠道'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="渠道名称" required>
          <el-input v-model="form.name" placeholder="如：B站、抖音" maxlength="64" />
        </el-form-item>
        <el-form-item label="渠道编码" required>
          <el-input v-model="form.code" placeholder="如：bilibili、douyin（唯一标识）" maxlength="64" />
          <div style="font-size: 12px; color: #999; margin-top: 4px;">英文标识，设置后不可与其他渠道重复</div>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" placeholder="渠道说明（选填）" maxlength="255" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.isActive" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listChannels, addChannel, updateChannel, deleteChannel } from '@/api/channels'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const form = ref({ name: '', code: '', description: '', sortOrder: 0, isActive: 1 })

onMounted(() => loadList())

async function loadList() {
  loading.value = true
  try {
    list.value = await listChannels()
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    form.value = { ...row }
  } else {
    isEdit.value = false
    editId.value = null
    form.value = { name: '', code: '', description: '', sortOrder: 0, isActive: 1 }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.name || !form.value.code) {
    ElMessage.warning('请填写渠道名称和编码')
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await updateChannel(editId.value, form.value)
      ElMessage.success('更新成功')
    } else {
      await addChannel(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadList()
  } catch {} finally { saving.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除渠道「${row.name}」吗？`, '确认删除', { type: 'warning' })
    await deleteChannel(row.id)
    ElMessage.success('已删除')
    loadList()
  } catch {}
}
</script>

<style scoped>
.page-card { border-radius: 12px; }
</style>
