<template>
  <el-container class="layout">
    <el-aside :width="isMobile ? (drawerOpen ? '240px' : '0px') : (collapsed ? '64px' : '236px')" class="aside">
      <div class="brand">
        <div class="brand-logo"><el-icon :size="20"><DataAnalysis /></el-icon></div>
        <div v-if="!collapsed || isMobile" class="brand-text">
          <div class="brand-title">大学成绩管理系统</div>
          <div class="brand-sub">Academic Grade Platform</div>
        </div>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="!isMobile && collapsed"
        :collapse-transition="false"
        router
        background-color="#0f172a"
        text-color="#94a3b8"
        active-text-color="#ffffff"
        class="menu"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
      <div v-if="!collapsed || isMobile" class="aside-footer">Spring Boot 4 · Vue 3 · Docker</div>
    </el-aside>

    <el-container class="main-wrap">
      <el-header class="header">
        <div class="header-left">
          <el-button text @click="toggleSidebar" aria-label="切换菜单">
            <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <span class="crumb">{{ currentTitle }}</span>
          <el-tag v-if="userStore.meta?.currentSemester" size="small" effect="plain" class="semester-tag">
            {{ userStore.meta.currentSemester.name }}
          </el-tag>
        </div>
        <div class="header-right">
          <el-dropdown @command="onCommand">
            <div class="user-chip">
              <el-avatar :size="32" class="avatar">{{ (userStore.user?.realName || 'U').slice(0, 1) }}</el-avatar>
              <div class="user-meta">
                <div class="user-name">{{ userStore.user?.realName }}</div>
                <div class="user-role">{{ userStore.roleLabel }}</div>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="content">
        <router-view :key="route.fullPath" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)
const isMobile = ref(window.innerWidth < 768)
const drawerOpen = ref(true)

const allMenus = router.getRoutes()
  .filter(r => r.meta?.title && r.path !== '/login')
  .map(r => ({ path: r.path, title: r.meta.title, icon: r.meta.icon || 'Menu' }))

const menuItems = computed(() => allMenus.filter(m => {
  const record = router.getRoutes().find(r => r.path === m.path)
  return !record?.meta?.roles || record.meta.roles.includes(userStore.user?.role)
}))

const currentTitle = computed(() => route.meta?.title || '工作台')

function toggleSidebar() {
  if (isMobile.value) drawerOpen.value = !drawerOpen.value
  else collapsed.value = !collapsed.value
}
function onResize() {
  isMobile.value = window.innerWidth < 768
}
function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}
onMounted(() => window.addEventListener('resize', onResize))
onUnmounted(() => window.removeEventListener('resize', onResize))
</script>

<style scoped>
.layout { height: 100vh; }
.aside {
  background: var(--ugs-sidebar);
  transition: width .22s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.brand {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border-bottom: 1px solid rgba(148, 163, 184, .14);
  flex-shrink: 0;
}
.brand-logo {
  width: 36px; height: 36px; border-radius: 10px;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  color: #fff; display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.brand-title { color: #f8fafc; font-weight: 700; font-size: 15px; white-space: nowrap; }
.brand-sub { color: #64748b; font-size: 10px; letter-spacing: .4px; white-space: nowrap; }
.menu { flex: 1; border-right: none; padding: 8px 0; }
.menu :deep(.el-menu-item) { height: 46px; margin: 3px 8px; border-radius: 8px; }
.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #1d4ed8, #2563eb);
  color: #fff !important;
}
.aside-footer { padding: 12px 16px; color: #475569; font-size: 11px; white-space: nowrap; }

.main-wrap { min-width: 0; background: var(--ugs-bg); }
.header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid var(--ugs-border);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 20px;
}
.header-left { display: flex; align-items: center; gap: 10px; min-width: 0; }
.crumb { font-size: 15px; font-weight: 600; white-space: nowrap; }
.semester-tag { margin-left: 6px; }
.user-chip { display: flex; align-items: center; gap: 10px; cursor: pointer; }
.avatar { background: linear-gradient(135deg, #1d4ed8, #0ea5e9); font-weight: 700; }
.user-name { font-size: 13px; font-weight: 600; line-height: 1.2; }
.user-role { font-size: 11px; color: var(--ugs-muted); line-height: 1.2; }
.content { padding: 20px; overflow-y: auto; }
@media (max-width: 768px) {
  .content { padding: 12px; }
  .header { padding: 0 10px; }
  .semester-tag { display: none; }
}
</style>
