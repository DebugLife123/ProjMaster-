<template>
  <div class="sidebar">
    <div class="sidebar-logo">
      <el-icon :size="28"><Monitor /></el-icon>
      <span class="sidebar-title">ProjMaster 项目大师</span>
    </div>
    <el-menu
      :default-active="activeMenu"
      :collapse="appStore.sidebarCollapsed"
      :collapse-transition="false"
      router
      class="sidebar-menu"
      background-color="#001529"
      text-color="#ffffffb3"
      active-text-color="#ffffff"
    >
      <el-menu-item index="/dashboard">
        <el-icon><Odometer /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>

      <el-sub-menu index="project">
        <template #title>
          <el-icon><FolderOpened /></el-icon>
          <span>项目管理</span>
        </template>
        <el-menu-item index="/projects">项目列表</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/tasks">
        <el-icon><List /></el-icon>
        <span>任务管理</span>
      </el-menu-item>

      <el-menu-item index="/requirements">
        <el-icon><Document /></el-icon>
        <span>需求管理</span>
      </el-menu-item>

      <el-menu-item index="/defects">
        <el-icon><Warning /></el-icon>
        <span>缺陷管理</span>
      </el-menu-item>

      <el-menu-item index="/resources">
        <el-icon><UserFilled /></el-icon>
        <span>资源管理</span>
      </el-menu-item>

      <el-menu-item index="/collaboration">
        <el-icon><ChatDotRound /></el-icon>
        <span>协同管理</span>
      </el-menu-item>

      <el-sub-menu index="system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item v-if="hasPerm('system:role:list')" index="/roles">角色管理</el-menu-item>
        <el-menu-item v-if="hasPerm('system:log:list')" index="/operation-logs">操作日志</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const hasPerm = (perm) => userStore.permissions.includes(perm)
</script>

<style scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  height: 100vh;
  width: 240px;
  background: #001529;
  z-index: 100;
  transition: width 0.3s;
  overflow: hidden;
}

.collapsed .sidebar {
  width: 64px;
}

.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  gap: 10px;
}

.sidebar-title {
  white-space: nowrap;
  overflow: hidden;
}

.collapsed .sidebar-title {
  display: none;
}

.sidebar-menu {
  border-right: none;
}
</style>
