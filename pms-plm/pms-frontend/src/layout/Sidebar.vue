<template>
  <div class="sidebar-container">
    <div class="logo">
      <img src="/vite.svg" alt="logo" class="logo-img" />
      <span v-show="!appStore.sidebarCollapsed" class="logo-title">PMS-PLM</span>
    </div>
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        :background-color="'#304156'"
        :text-color="'#bfcbd9'"
        :active-text-color="'#409EFF'"
        router
        class="sidebar-menu"
      >
        <template v-for="route in routes" :key="route.path">
          <template v-if="!route.meta?.hidden && route.children && route.children.length > 0">
            <el-sub-menu v-if="route.children.length > 1" :index="route.path">
              <template #title>
                <el-icon v-if="route.meta?.icon"><component :is="route.meta.icon" /></el-icon>
                <span>{{ route.meta?.title || route.path }}</span>
              </template>
              <el-menu-item v-for="child in route.children.filter(c => !c.meta?.hidden)" :key="child.path" :index="route.path + '/' + child.path">
                <span>{{ child.meta?.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="route.path + '/' + route.children[0].path">
              <el-icon v-if="route.meta?.icon"><component :is="route.meta.icon" /></el-icon>
              <template #title>{{ route.meta?.title || route.path }}</template>
            </el-menu-item>
          </template>
        </template>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { constantRoutes } from '@/router'

const route = useRoute()
const appStore = useAppStore()
const activeMenu = computed(() => route.path)
const routes = constantRoutes.filter((r) => r.path !== '/login' && r.path !== '/')
</script>

<style lang="scss" scoped>
.sidebar-container {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: $sidebarWidth;
  background: $menuBg;
  transition: width 0.28s;
  z-index: 1001;
  overflow: hidden;
  .sidebar-collapsed & { width: $sidebarCollapsedWidth; }
  .logo {
    height: 50px;
    display: flex;
    align-items: center;
    padding: 0 16px;
    background: #2b2f3a;
    .logo-img { width: 32px; height: 32px; }
    .logo-title { color: #fff; font-size: 16px; font-weight: 600; margin-left: 10px; white-space: nowrap; }
  }
  .sidebar-menu { border-right: none; }
  .el-scrollbar { height: calc(100% - 50px); }
}
</style>
