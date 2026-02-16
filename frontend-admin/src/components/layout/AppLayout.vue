<template>
  <div class="app-layout">
    <AppHeader />
    <AppSidebar />
    <main class="app-main" :class="{ collapsed: sidebarCollapsed }">
      <div class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
    <AppFooter class="app-footer" :class="{ collapsed: sidebarCollapsed }" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AppFooter from './AppFooter.vue'
import { useAppStore } from '@/store'

const appStore = useAppStore()
const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
</script>

<style lang="scss" scoped>
.app-layout {
  height: 100vh;
  overflow: hidden;
  background: $bg-color;
}

.app-main {
  margin-left: $sidebar-width;
  margin-top: $header-height;
  height: calc(100vh - #{$header-height} - #{$footer-height});
  display: flex;
  flex-direction: column;
  transition: margin-left $transition-normal;
  overflow-y: auto;

  &.collapsed {
    margin-left: $sidebar-collapsed-width;
  }
}

.main-content {
  flex: 1;
  padding: $spacing-lg;
  overflow-x: hidden;
}

.app-footer {
  position: fixed;
  bottom: 0;
  left: $sidebar-width;
  right: 0;
  z-index: 98;
  transition: left $transition-normal;

  &.collapsed {
    left: $sidebar-collapsed-width;
  }
}

// 页面切换动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
