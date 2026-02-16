<template>
  <div class="error-page">
    <div class="error-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">抱歉，您访问的页面不存在</p>
      <a-button type="primary" @click="goHome">返回首页</a-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: calc(100vh - #{$header-height} - #{$footer-height});
  display: flex;
  align-items: center;
  justify-content: center;
}

.error-content {
  text-align: center;

  .error-code {
    font-size: 120px;
    font-weight: 700;
    color: $primary-color;
    margin: 0;
    line-height: 1;
  }

  .error-message {
    font-size: $font-size-lg;
    color: $text-color-secondary;
    margin: $spacing-lg 0 $spacing-xl;
  }
}
</style>
