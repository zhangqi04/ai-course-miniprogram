<template>
  <el-container style="height: 100vh">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="app-aside">
      <div class="aside-header">
        <el-icon v-if="isCollapse" :size="28" color="#fff"><DataAnalysis /></el-icon>
        <span v-else class="aside-title">AI课程管理后台</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :router="true"
        background-color="#1a1a2e"
        text-color="rgba(255,255,255,0.7)"
        active-text-color="#fff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据看板</template>
        </el-menu-item>

        <el-sub-menu index="content">
          <template #title>
            <el-icon><Notebook /></el-icon>
            <span>内容管理</span>
          </template>
          <el-menu-item index="/course-config">课程配置</el-menu-item>
          <el-menu-item index="/landing-config">落地页配置</el-menu-item>
          <el-menu-item index="/chapters">章节管理</el-menu-item>
          <el-menu-item index="/trial-lessons">试听课管理</el-menu-item>
          <el-menu-item index="/reviews">评价管理</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/coupons">
          <el-icon><Ticket /></el-icon>
          <template #title>优惠券管理</template>
        </el-menu-item>

        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>

        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>

        <el-menu-item index="/leads">
          <el-icon><PhoneFilled /></el-icon>
          <template #title>线索管理</template>
        </el-menu-item>

        <el-menu-item index="/qrcodes">
          <el-icon><Camera /></el-icon>
          <template #title>二维码管理</template>
        </el-menu-item>

        <el-menu-item index="/channels">
          <el-icon><Connection /></el-icon>
          <template #title>来源渠道</template>
        </el-menu-item>

        <el-menu-item index="/actions">
          <el-icon><TrendCharts /></el-icon>
          <template #title>行为埋点</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主区域 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="app-header">
        <div class="header-left">
          <el-icon
            class="collapse-btn"
            :size="20"
            @click="isCollapse = !isCollapse"
          >
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <span class="header-title">{{ currentTitle }}</span>
        </div>

        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="user-name">{{ adminInfo?.nickname || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><InfoFilled /></el-icon>账号信息
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const adminInfo = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('admin_info'))
  } catch {
    return null
  }
})

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => route.meta?.title || '')

function handleCommand(cmd) {
  if (cmd === 'logout') {
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_info')
    router.push('/login')
  } else if (cmd === 'profile') {
    ElMessage.info(`当前账号：${adminInfo.value?.username}\n角色：${adminInfo.value?.role}`)
  }
}
</script>

<style scoped>
.app-aside {
  background: #1a1a2e;
  overflow: hidden;
  transition: width 0.3s;
}

.aside-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.aside-title {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
}

.app-header {
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px !important;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  cursor: pointer;
  color: #666;
}

.collapse-btn:hover {
  color: #4A90D9;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
}

.user-info:hover {
  background: #f5f6fa;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.app-main {
  background: #f5f6fa;
  padding: 20px;
  overflow-y: auto;
}
</style>
