<template>
  <div>
    <el-card shadow="never" style="border-radius: 12px;" v-loading="loading">
      <template #header>
        <div style="display:flex; justify-content:space-between; align-items:center;">
          <span style="font-weight: 600">落地页配置
            <el-tag type="info" size="small" style="margin-left:8px;">landing_config 表</el-tag>
          </span>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
        </div>
      </template>

      <el-form :model="form" label-width="120px" v-if="form.id">
        <!-- 基础文案 -->
        <el-divider content-position="left">页面文案</el-divider>

        <el-form-item label="主标题">
          <el-input v-model="form.title" placeholder="如：AI实战训练营" />
        </el-form-item>

        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" placeholder="如：零基础入门到项目实战，30天掌握AI核心技能" />
        </el-form-item>

        <el-form-item label="试听入口文案">
          <el-input v-model="form.trialReminderText" placeholder="默认：免费试听" style="width:200px" />
        </el-form-item>

        <!-- 课程亮点 -->
        <el-divider content-position="left">课程亮点</el-divider>
        <el-form-item label="亮点列表">
          <div style="width:100%">
            <div
              v-for="(point, idx) in sellPointList"
              :key="idx"
              style="display:flex; gap:8px; margin-bottom:8px;"
            >
              <el-input v-model="sellPointList[idx]" placeholder="如：名师直播授课" style="flex:1" />
              <el-button type="danger" plain size="small" @click="removeSellPoint(idx)">删除</el-button>
            </div>
            <el-button size="small" @click="addSellPoint">+ 添加亮点</el-button>
          </div>
        </el-form-item>

        <!-- 适合人群 -->
        <el-divider content-position="left">适合人群</el-divider>
        <el-form-item label="适合人群">
          <el-input
            v-model="form.targetAudience"
            type="textarea"
            :rows="5"
            placeholder="每行一条，如：&#10;想转行AI行业的职场人&#10;在校学生/应届生&#10;希望用AI提升工作效率的人"
          />
          <div style="font-size:12px; color:#999; margin-top:4px;">每行一条，换行分隔</div>
        </el-form-item>

        <!-- 学习成果 -->
        <el-divider content-position="left">学习成果</el-divider>
        <el-form-item label="成果列表">
          <div style="width:100%">
            <div
              v-for="(outcome, idx) in outcomeList"
              :key="idx"
              style="display:flex; gap:8px; margin-bottom:8px;"
            >
              <el-input v-model="outcomeList[idx]" placeholder="如：掌握AI主流工具与框架" style="flex:1" />
              <el-button type="danger" plain size="small" @click="removeOutcome(idx)">删除</el-button>
            </div>
            <el-button size="small" @click="addOutcome">+ 添加成果</el-button>
          </div>
        </el-form-item>

        <!-- 主讲老师 -->
        <el-divider content-position="left">主讲老师</el-divider>

        <el-form-item label="老师姓名">
          <el-input v-model="form.teacherName" placeholder="如：张老师" style="width:200px" />
        </el-form-item>

        <el-form-item label="头像 URL">
          <el-input v-model="form.teacherAvatar" placeholder="https://..." />
          <el-image
            v-if="form.teacherAvatar"
            :src="form.teacherAvatar"
            style="width:60px; height:60px; border-radius:50%; margin-top:8px; border:2px solid #eee;"
            fit="cover"
          />
        </el-form-item>

        <el-form-item label="职称/头衔">
          <el-input v-model="form.teacherTitle" placeholder="如：AI领域资深讲师 / 前大厂算法工程师" />
        </el-form-item>

        <el-form-item label="老师简介">
          <el-input
            v-model="form.teacherDesc"
            type="textarea"
            :rows="3"
            placeholder="如：10年AI行业经验，累计带教学员2000+"
          />
        </el-form-item>

        <!-- 状态 -->
        <el-divider content-position="left">状态</el-divider>
        <el-form-item label="是否启用">
          <el-switch v-model="form.isActive" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>

        <!-- 最后更新时间 -->
        <el-form-item label="最后更新" v-if="form.updatedAt">
          <span style="color:#999; font-size:13px;">{{ form.updatedAt }}</span>
        </el-form-item>
      </el-form>

      <div v-else-if="!loading" style="padding:40px; text-align:center; color:#999;">
        暂无落地页配置，请先初始化数据库
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getLandingConfig, updateLandingConfig } from '@/api/course'

const loading = ref(false)
const saving = ref(false)
const form = ref({})
const sellPointList = ref([])
const outcomeList = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const data = await getLandingConfig()
    form.value = { ...data }
    // 解析 JSON 数组字段
    sellPointList.value = parseJsonArray(data.sellPoints)
    outcomeList.value = parseJsonArray(data.learningOutcomes)
  } catch (e) {
    ElMessage.error('加载落地页配置失败')
  } finally {
    loading.value = false
  }
})

function parseJsonArray(str) {
  if (!str) return ['']
  try {
    const arr = JSON.parse(str)
    return Array.isArray(arr) && arr.length > 0 ? arr : ['']
  } catch {
    return ['']
  }
}

function addSellPoint() {
  sellPointList.value.push('')
}

function removeSellPoint(idx) {
  sellPointList.value.splice(idx, 1)
  if (sellPointList.value.length === 0) sellPointList.value.push('')
}

function addOutcome() {
  outcomeList.value.push('')
}

function removeOutcome(idx) {
  outcomeList.value.splice(idx, 1)
  if (outcomeList.value.length === 0) outcomeList.value.push('')
}

async function handleSave() {
  saving.value = true
  try {
    const payload = {
      ...form.value,
      sellPoints: JSON.stringify(sellPointList.value.filter(s => s.trim())),
      learningOutcomes: JSON.stringify(outcomeList.value.filter(s => s.trim()))
    }
    await updateLandingConfig(form.value.id, payload)
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}
</script>
