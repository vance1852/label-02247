<template>
  <div class="notice-page">
    <div class="page-header">
      <h1 class="page-title">公告通知</h1>
      <p class="page-desc">查看最新的公告和通知信息</p>
    </div>

    <div class="card">
      <a-list :data-source="noticeList" :loading="loading" item-layout="vertical">
        <template #renderItem="{ item }">
          <a-list-item>
            <a-list-item-meta>
              <template #title>
                <div class="notice-title-row">
                  <a-tag v-if="item.isTop" color="red">置顶</a-tag>
                  <a class="notice-title" @click="viewDetail(item)">{{ item.title }}</a>
                </div>
              </template>
              <template #description>
                <div class="notice-meta">
                  <span><UserOutlined /> {{ item.author }}</span>
                  <span><ClockCircleOutlined /> {{ item.time }}</span>
                  <span><EyeOutlined /> {{ item.views }} 次阅读</span>
                </div>
              </template>
            </a-list-item-meta>
            <div class="notice-content">{{ item.summary }}</div>
          </a-list-item>
        </template>
      </a-list>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { UserOutlined, ClockCircleOutlined, EyeOutlined } from '@ant-design/icons-vue'
import { getNoticeList } from '@/api/notice'

const loading = ref(false)
const noticeList = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getNoticeList({ page: 1, size: 20 })
    noticeList.value = (data.records || []).map(item => ({
      ...item,
      time: item.createTime?.split('T')[0] || '',
      author: item.author || '系统',
      views: item.viewCount || 0,
      isTop: item.isTop === 1,
      summary: item.content?.substring(0, 100) || ''
    }))
  } catch (error) {
    console.error('获取公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (item) => {
  message.warning('该功能暂未实现')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.notice-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }

  .notice-title-row {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
  }

  .notice-title {
    font-size: $font-size-lg;
    color: $text-color-primary;
    font-weight: 500;

    &:hover {
      color: $primary-color;
    }
  }

  .notice-meta {
    display: flex;
    gap: $spacing-lg;
    font-size: $font-size-sm;
    color: $text-color-secondary;

    span {
      display: flex;
      align-items: center;
      gap: $spacing-xs;
    }
  }

  .notice-content {
    color: $text-color-regular;
    line-height: 1.6;
    margin-top: $spacing-sm;
  }
}
</style>
