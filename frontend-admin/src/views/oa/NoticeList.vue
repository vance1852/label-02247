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

    <!-- 公告详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="currentNotice.title"
      :footer="null"
      width="700px"
    >
      <div class="notice-detail">
        <div class="detail-meta">
          <span><UserOutlined /> {{ currentNotice.author }}</span>
          <span><ClockCircleOutlined /> {{ currentNotice.time }}</span>
          <span><EyeOutlined /> {{ currentNotice.views }} 次阅读</span>
        </div>
        <a-divider />
        <div class="detail-content">{{ currentNotice.content }}</div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { UserOutlined, ClockCircleOutlined, EyeOutlined } from '@ant-design/icons-vue'
import { getNoticeList, getNoticeDetail } from '@/api/notice'

const loading = ref(false)
const noticeList = ref([])
const detailVisible = ref(false)
const currentNotice = ref({})

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getNoticeList({ page: 1, size: 20 })
    noticeList.value = (data.records || []).map(item => ({
      ...item,
      time: item.createTime?.split('T')[0] || '',
      author: item.author || '系统',
      views: item.views || 0,
      isTop: item.isTop === 1,
      summary: item.content?.substring(0, 100) + (item.content?.length > 100 ? '...' : '') || ''
    }))
  } catch (error) {
    console.error('获取公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = async (item) => {
  try {
    const detail = await getNoticeDetail(item.id)
    currentNotice.value = {
      ...detail,
      time: detail.createTime?.split('T')[0] || '',
      author: detail.author || '系统',
      views: detail.views || 0
    }
    detailVisible.value = true
    // 刷新列表以更新阅读次数
    fetchData()
  } catch (error) {
    console.error('获取公告详情失败:', error)
  }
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
    &:hover { color: $primary-color; }
  }
  .notice-meta {
    display: flex;
    gap: $spacing-lg;
    font-size: $font-size-sm;
    color: $text-color-secondary;
    margin-top: $spacing-xs;
    span {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }
  .notice-content {
    color: $text-color-regular;
    line-height: 1.6;
    margin-top: $spacing-sm;
  }
}
</style>

<!-- Modal 内容渲染在 body 下，需要非 scoped 样式 -->
<style lang="scss">
@import '@/assets/styles/variables.scss';

.notice-detail {
  .detail-meta {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-lg;
    font-size: $font-size-sm;
    color: $text-color-secondary;
    padding: $spacing-sm 0 $spacing-md;
    
    span {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      
      .anticon {
        font-size: 14px;
      }
    }
  }
  
  .detail-content {
    color: $text-color-primary;
    font-size: $font-size-md;
    line-height: 1.8;
    white-space: pre-wrap;
    padding: $spacing-md 0;
  }
}
</style>
