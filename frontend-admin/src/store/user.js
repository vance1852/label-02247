import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref({
    id: 1,
    username: 'admin',
    realName: '管理员',
    avatar: '',
    department: '信息技术部',
    role: 'admin'
  })

  // 是否已登录
  const isLoggedIn = computed(() => !!userInfo.value.id)

  // 用户名首字母（用于头像占位）
  const avatarText = computed(() => {
    return userInfo.value.realName ? userInfo.value.realName.charAt(0) : 'U'
  })

  // 设置用户信息
  const setUserInfo = (info) => {
    userInfo.value = info
  }

  // 清除用户信息（登出）
  const clearUserInfo = () => {
    userInfo.value = {
      id: null,
      username: '',
      realName: '',
      avatar: '',
      department: '',
      role: ''
    }
  }

  return {
    userInfo,
    isLoggedIn,
    avatarText,
    setUserInfo,
    clearUserInfo
  }
})
