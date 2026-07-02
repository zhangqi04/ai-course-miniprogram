<template>
  <div>
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">课程配置</span>
        </div>
      </template>

      <el-form :model="config" label-width="120px" v-loading="loading">
        <el-form-item label="课程名称">
          <el-input v-model="config.courseName" placeholder="如：AI实战训练营" />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="config.courseDesc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="现售价（元）">
          <el-input-number v-model="config.price" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="原价（划线价）">
          <el-input-number v-model="config.originalPrice" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="购买跳转链接">
          <el-input v-model="config.targetUrl" placeholder="小鹅通课程链接" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 落地页配置 -->
    <el-card shadow="never" class="page-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">落地页配置</span>
        </div>
      </template>

      <el-form :model="landing" label-width="120px" v-loading="landingLoading">
        <el-form-item label="主标题">
          <el-input v-model="landing.title" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="landing.subtitle" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="课程亮点（一行一个）">
          <el-input
            v-model="sellPointsText"
            type="textarea"
            :rows="4"
            placeholder="每行一个卖点&#10;如：名师直播授课&#10;项目实战训练"
          />
        </el-form-item>
        <el-form-item label="适合人群（一行一个）">
          <el-input
            v-model="audienceText"
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="老师姓名">
          <el-input v-model="landing.teacherName" />
        </el-form-item>
        <el-form-item label="老师头衔">
          <el-input v-model="landing.teacherTitle" />
        </el-form-item>
        <el-form-item label="老师简介">
          <el-input v-model="landing.teacherDesc" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="老师头像URL">
          <el-input v-model="landing.teacherAvatar" placeholder="https://..." />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="savingLanding" @click="handleSaveLanding">保存落地页</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCourseConfig, updateCourseConfig, getLandingConfig, updateLandingConfig } from '@/api/course'

const loading = ref(false)
const saving = ref(false)
const config = ref({})

const landingLoading = ref(false)
const savingLanding = ref(false)
const landing = ref({})

// 卖点数组 <-> 文本转换
const sellPointsText = computed({
  get: () => (landing.value.sellPoints || []).join('\n'),
  set: val => { landing.value.sellPoints = val.split('\n').filter(Boolean) }
})

const audienceText = computed({
  get: () => landing.value.targetAudience || '',
  set: val => { landing.value.targetAudience = val }
})

onMounted(async () => {
  await Promise.all([loadConfig(), loadLanding()])
})

async function loadConfig() {
  loading.value = true
  try {
    const res = await getCourseConfig()
    config.value = res || {}
  } catch {} finally { loading.value = false }
}

async function loadLanding() {
  landingLoading.value = true
  try {
    const res = await getLandingConfig()
    landing.value = res || {}
  } catch {} finally { landingLoading.value = false }
}

async function handleSave() {
  saving.value = true
  try {
    await updateCourseConfig(config.value.id, {
      courseName: config.value.courseName,
      courseDesc: config.value.courseDesc,
      price: config.value.price,
      originalPrice: config.value.originalPrice,
      targetUrl: config.value.targetUrl
    })
    ElMessage.success('保存成功')
  } catch {} finally { saving.value = false }
}

async function handleSaveLanding() {
  savingLanding.value = true
  try {
    await updateLandingConfig(landing.value.id, {
      title: landing.value.title,
      subtitle: landing.value.subtitle,
      sellPoints: JSON.stringify(landing.value.sellPoints || []),
      targetAudience: landing.value.targetAudience,
      teacherName: landing.value.teacherName,
      teacherTitle: landing.value.teacherTitle,
      teacherDesc: landing.value.teacherDesc,
      teacherAvatar: landing.value.teacherAvatar
    })
    ElMessage.success('保存成功')
  } catch {} finally { savingLanding.value = false }
}
</script>
