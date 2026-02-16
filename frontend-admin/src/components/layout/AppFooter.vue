<template>
  <footer class="app-footer">
    <div class="footer-content">
      <div class="footer-links">
        <a href="javascript:;" @click="showHelp">帮助中心</a>
        <a-divider type="vertical" />
        <a href="javascript:;" @click="showPrivacy">隐私政策</a>
        <a-divider type="vertical" />
        <a href="javascript:;" @click="showTerms">服务条款</a>
        <a-divider type="vertical" />
        <a href="javascript:;" @click="showAbout">关于我们</a>
      </div>
      <div class="footer-copyright">
        Copyright © {{ currentYear }} OA电子政务学习通 版权所有
      </div>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'
import { message } from 'ant-design-vue'

const currentYear = computed(() => new Date().getFullYear())

const showHelp = () => {
  message.warning('该功能暂未实现')
}

const showPrivacy = () => {
  message.warning('该功能暂未实现')
}

const showTerms = () => {
  message.warning('该功能暂未实现')
}

const showAbout = () => {
  message.warning('该功能暂未实现')
}
</script>

<style lang="scss" scoped>
.app-footer {
  height: $footer-height;
  background: $bg-color-white;
  border-top: 1px solid $border-color-lighter;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: $spacing-xs;
}

.footer-links {
  display: flex;
  align-items: center;
  
  a {
    font-size: $font-size-xs;
    color: $text-color-secondary;
    transition: color $transition-fast;

    &:hover {
      color: $primary-color;
    }
  }

  :deep(.ant-divider) {
    margin: 0 $spacing-sm;
    border-color: $border-color-light;
  }
}

.footer-copyright {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}
</style>
