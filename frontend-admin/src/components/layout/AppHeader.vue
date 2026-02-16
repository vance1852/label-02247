<template>
  <header class="app-header">
    <div class="header-left">
      <div class="logo" @click="goHome">
        <img src="/favicon.svg" alt="Logo" class="logo-img" />
        <span v-show="!collapsed" class="logo-text">OA电子政务学习通</span>
      </div>
      <div class="collapse-trigger" @click="toggleCollapse">
        <MenuUnfoldOutlined v-if="collapsed" />
        <MenuFoldOutlined v-else />
      </div>
    </div>

    <div class="header-center">
      <a-input-search
        v-model:value="searchValue"
        placeholder="搜索功能、文档..."
        class="global-search"
        @search="onSearch"
      />
    </div>

    <div class="header-right">
      <div class="header-action" @click="showMessages">
        <a-tooltip title="消息通知">
          <a-badge :count="messageCount" :offset="[-2, 2]">
            <BellOutlined class="action-icon" />
          </a-badge>
        </a-tooltip>
      </div>

      <div class="header-action" @click="showHelp">
        <a-tooltip title="帮助中心">
          <QuestionCircleOutlined class="action-icon" />
        </a-tooltip>
      </div>

      <a-dropdown :trigger="['click']">
        <div class="user-info">
          <a-avatar :size="32" class="user-avatar">
            {{ avatarText }}
          </a-avatar>
          <span class="user-name">{{ userInfo.realName }}</span>
          <DownOutlined class="dropdown-icon" />
        </div>
        <template #overlay>
          <a-menu @click="handleUserMenu">
            <a-menu-item key="profile">
              <UserOutlined />
              <span>个人中心</span>
            </a-menu-item>
            <a-menu-item key="settings">
              <SettingOutlined />
              <span>账号设置</span>
            </a-menu-item>
            <a-menu-divider />
            <a-menu-item key="logout">
              <LogoutOutlined />
              <span>退出登录</span>
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>
    </div>
  </header>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  BellOutlined,
  QuestionCircleOutlined,
  UserOutlined,
  SettingOutlined,
  LogoutOutlined,
  DownOutlined
} from '@ant-design/icons-vue'
import { useAppStore, useUserStore } from '@/store'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const searchValue = ref('')
const messageCount = ref(5)

const collapsed = computed(() => appStore.sidebarCollapsed)
const userInfo = computed(() => userStore.userInfo)
const avatarText = computed(() => userStore.avatarText)

const toggleCollapse = () => {
  appStore.toggleSidebar()
}

const goHome = () => {
  router.push('/')
}

const onSearch = (value) => {
  if (value) {
    message.warning('搜索功能暂未实现')
  }
}

const showMessages = () => {
  message.warning('该功能暂未实现')
}

const showHelp = () => {
  message.warning('该功能暂未实现')
}

const handleUserMenu = ({ key }) => {
  switch (key) {
    case 'profile':
      message.warning('该功能暂未实现')
      break
    case 'settings':
      message.warning('该功能暂未实现')
      break
    case 'logout':
      userStore.clearUserInfo()
      message.success('已退出登录')
      router.push('/login')
      break
  }
}
</script>

<style lang="scss" scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: $header-height;
  padding: 0 $spacing-lg;
  background: $bg-color-white;
  box-shadow: $box-shadow-sm;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: $spacing-md;
}

.logo {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  cursor: pointer;
  transition: opacity $transition-fast;

  &:hover {
    opacity: 0.8;
  }

  .logo-img {
    width: 36px;
    height: 36px;
  }

  .logo-text {
    font-size: $font-size-lg;
    font-weight: 600;
    color: $primary-color;
    white-space: nowrap;
  }
}

.collapse-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  font-size: 18px;
  color: $text-color-regular;
  cursor: pointer;
  border-radius: $border-radius-sm;
  transition: all $transition-fast;

  &:hover {
    background: $bg-color;
    color: $primary-color;
  }
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  max-width: 400px;
  margin: 0 $spacing-xl;

  .global-search {
    width: 100%;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
}

.header-action {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  cursor: pointer;
  border-radius: $border-radius-sm;
  transition: all $transition-fast;

  &:hover {
    background: $bg-color;
  }

  .action-icon {
    font-size: 18px;
    color: $text-color-regular;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  padding: $spacing-xs $spacing-sm;
  cursor: pointer;
  border-radius: $border-radius-sm;
  transition: all $transition-fast;

  &:hover {
    background: $bg-color;
  }

  .user-avatar {
    background: $primary-color;
    color: $bg-color-white;
    font-weight: 500;
  }

  .user-name {
    font-size: $font-size-md;
    color: $text-color-primary;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .dropdown-icon {
    font-size: 12px;
    color: $text-color-secondary;
  }
}
</style>
