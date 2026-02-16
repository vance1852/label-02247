import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏折叠状态
  const sidebarCollapsed = ref(false)
  
  // 当前选中的菜单
  const selectedKeys = ref(['Dashboard'])
  
  // 展开的子菜单
  const openKeys = ref([])

  // 切换侧边栏折叠
  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // 设置选中菜单
  const setSelectedKeys = (keys) => {
    selectedKeys.value = keys
  }

  // 设置展开菜单
  const setOpenKeys = (keys) => {
    openKeys.value = keys
  }

  return {
    sidebarCollapsed,
    selectedKeys,
    openKeys,
    toggleSidebar,
    setSelectedKeys,
    setOpenKeys
  }
})
