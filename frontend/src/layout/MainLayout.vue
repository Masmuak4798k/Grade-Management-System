<template>
  <el-container class="layout">
    <el-aside
      :width="isMobile ? '220px' : (collapsed ? '64px' : '220px')"
      class="aside"
      :class="{ mobile: isMobile, open: isMobile && mobileOpen }"
    >
      <div class="logo">
        <el-icon><Reading /></el-icon>
        <span v-if="!collapsed || isMobile">成绩管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="collapsed && !isMobile"
        router
        background-color="#1f2d3d"
        text-color="#c7d1de"
        active-text-color="#ffffff"
        class="menu"
        @select="onMenuSelect"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <div v-if="isMobile && mobileOpen" class="mask" @click="mobileOpen = false" />

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleAside">
            <component :is="isMobile ? 'Menu' : (collapsed ? 'Expand' : 'Fold')" />
          </el-icon>
          <span class="crumb">{{ route.meta.title }}</span>
        </div>
        <div class="header-right">
          <el-tag :type="roleTagType" effect="light" size="small">{{ roleText }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user">
              <el-avatar :size="30">{{ (userStore.realName || 'U').slice(0, 1) }}</el-avatar>
              <span class="name">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)
const isMobile = ref(false)
const mobileOpen = ref(false)

const mql = typeof window !== 'undefined' && window.matchMedia
  ? window.matchMedia('(max-width: 768px)')
  : null

function syncMobile() {
  isMobile.value = mql ? mql.matches : window.innerWidth <= 768
  if (!isMobile.value) mobileOpen.value = false
}

onMounted(() => {
  syncMobile()
  if (mql && mql.addEventListener) mql.addEventListener('change', syncMobile)
  else if (mql && mql.addListener) mql.addListener(syncMobile)
})

onBeforeUnmount(() => {
  if (mql && mql.removeEventListener) mql.removeEventListener('change', syncMobile)
  else if (mql && mql.removeListener) mql.removeListener(syncMobile)
})

function toggleAside() {
  if (isMobile.value) mobileOpen.value = !mobileOpen.value
  else collapsed.value = !collapsed.value
}

// 移动端点击菜单后自动收起抽屉
function onMenuSelect() {
  if (isMobile.value) mobileOpen.value = false
}

const allMenus = [
  { path: '/dashboard', title: '首页概览', icon: 'HomeFilled', roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/students', title: '学生管理', icon: 'User', roles: ['ADMIN'] },
  { path: '/teachers', title: '教师管理', icon: 'Avatar', roles: ['ADMIN'] },
  { path: '/classes', title: '专业与班级', icon: 'School', roles: ['ADMIN'] },
  { path: '/courses', title: '课程管理', icon: 'Notebook', roles: ['ADMIN'] },
  { path: '/offerings', title: '教学班管理', icon: 'Calendar', roles: ['ADMIN'] },
  { path: '/audit', title: '成绩审核', icon: 'DocumentChecked', roles: ['ADMIN'] },
  { path: '/statistics', title: '成绩统计', icon: 'DataLine', roles: ['ADMIN', 'TEACHER'] },
  { path: '/score-entry', title: '成绩录入', icon: 'EditPen', roles: ['TEACHER'] },
  { path: '/my-scores', title: '我的成绩', icon: 'Tickets', roles: ['STUDENT'] },
  { path: '/course-select', title: '网上选课', icon: 'ShoppingCart', roles: ['STUDENT'] },
  { path: '/profile', title: '个人中心', icon: 'Setting', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
]

const menus = computed(() => allMenus.filter((item) => item.roles.includes(userStore.role)))
const roleText = computed(() => ({ ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || '访客'))
const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #1f2d3d;
  transition: width 0.2s, transform 0.25s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-weight: 600;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.menu {
  border-right: none;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  z-index: 1;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.crumb {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #303133;
}

.name {
  font-size: 14px;
}

.main {
  padding: 16px;
  overflow-y: auto;
}

/* 窄屏：侧边栏改为抽屉，通过顶部按钮控制展开/收起 */
@media (max-width: 768px) {
  .aside.mobile {
    position: fixed;
    top: 0;
    left: 0;
    height: 100vh;
    z-index: 2001;
    transform: translateX(-100%);
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.3);
  }

  .aside.mobile.open {
    transform: translateX(0);
  }

  .mask {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 2000;
  }

  .main {
    padding: 10px;
  }

  .name {
    display: none;
  }

  .crumb {
    font-size: 14px;
  }
}
</style>
