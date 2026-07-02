<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">二维码管理</span>
          <el-button type="primary" size="small" @click="openDialog(null)">新增二维码</el-button>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="名称" width="160" />
        <el-table-column label="二维码" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              style="width: 60px; height: 60px; border-radius: 4px;"
              fit="cover"
            >
              <template #error>
                <div style="width: 60px; height: 60px; background: #f5f6fa; display: flex; align-items: center; justify-content: center; font-size: 12px; color: #ccc;">无图</div>
              </template>
            </el-image>
            <span v-else style="color: #ccc;">无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="扫码链接" min-width="200">
          <template #default="{ row }">{{ row.targetUrl || '-' }}</template>
        </el-table-column>
        <el-table-column prop="channel" label="渠道" width="100">
          <template #default="{ row }">{{ row.channel || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="list.length === 0 && !loading" style="padding: 40px; text-align: center; color: #999;">
        暂无二维码
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑二维码' : '新增二维码'" width="550px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="如：老师微信二维码" />
        </el-form-item>
        <el-form-item label="图片URL" required>
          <el-input v-model="form.imageUrl" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="扫码目标链接">
          <el-input v-model="form.targetUrl" placeholder="选填" />
        </el-form-item>
        <el-form-item label="渠道标识">
          <el-input v-model="form.channel" placeholder="如：bilibili，选填" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.isActive">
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
import { listQrcodes, addQrcode, updateQrcode, deleteQrcode } from '@/api/qrcodes'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref(null)

const form = ref({ name: '', imageUrl: '', targetUrl: '', channel: '', sortOrder: 0, isActive: 1 })

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    list.value = await listQrcodes() || []
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true; editId.value = row.id
    form.value = { ...row }
  } else {
    isEdit.value = false; editId.value = null
    form.value = { name: '', imageUrl: '', targetUrl: '', channel: '', sortOrder: 0, isActive: 1 }
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.name || !form.value.imageUrl) {
    ElMessage.warning('请填写名称和图片URL')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateQrcode(editId.value, form.value)
    } else {
      await addQrcode(form.value)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    await loadData()
  } catch {} finally { submitting.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该二维码吗？', '提示')
    await deleteQrcode(row.id)
    ElMessage.success('删除成功')
    await loadData()
  } catch {}
}
</script>
