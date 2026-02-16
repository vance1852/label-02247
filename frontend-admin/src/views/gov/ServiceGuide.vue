<template>
  <div class="guide-page">
    <div class="page-header">
      <h1 class="page-title">办事指南</h1>
      <p class="page-desc">查看各类事项办理流程和指南</p>
    </div>

    <a-row :gutter="[16, 16]">
      <a-col v-for="guide in guideList" :key="guide.id" :xs="24" :sm="12" :lg="8">
        <div class="guide-card" @click="viewGuide(guide)">
          <div class="guide-icon" :style="{ background: guide.bgColor }">
            <component :is="guide.icon" />
          </div>
          <div class="guide-info">
            <h3 class="guide-title">{{ guide.title }}</h3>
            <p class="guide-desc">{{ guide.description }}</p>
            <div class="guide-meta">
              <span>{{ guide.itemCount }}个事项</span>
            </div>
          </div>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { 
  UserOutlined, 
  TeamOutlined, 
  SafetyOutlined, 
  FileProtectOutlined,
  CarOutlined,
  HomeOutlined
} from '@ant-design/icons-vue'
import { getGuideCategories } from '@/api/guide'

const iconMap = {
  '个人事项': UserOutlined,
  '企业服务': TeamOutlined,
  '社会保障': SafetyOutlined,
  '证照办理': FileProtectOutlined,
  '交通出行': CarOutlined,
  '住房服务': HomeOutlined
}

const colorMap = {
  '个人事项': 'rgba(24, 144, 255, 0.1)',
  '企业服务': 'rgba(82, 196, 26, 0.1)',
  '社会保障': 'rgba(250, 173, 20, 0.1)',
  '证照办理': 'rgba(114, 46, 209, 0.1)',
  '交通出行': 'rgba(255, 77, 79, 0.1)',
  '住房服务': 'rgba(19, 194, 194, 0.1)'
}

const guideList = ref([])

const fetchData = async () => {
  try {
    const data = await getGuideCategories()
    guideList.value = Object.entries(data || {}).map(([category, count], index) => ({
      id: index + 1,
      title: category,
      description: getCategoryDesc(category),
      itemCount: count,
      icon: iconMap[category] || FileProtectOutlined,
      bgColor: colorMap[category] || 'rgba(24, 144, 255, 0.1)'
    }))
  } catch (error) {
    console.error('获取办事指南分类失败:', error)
  }
}

const getCategoryDesc = (category) => {
  const descMap = {
    '个人事项': '身份证、户口、社保等',
    '企业服务': '注册、变更、注销等',
    '社会保障': '医保、养老、失业等',
    '证照办理': '各类证件、执照办理',
    '交通出行': '驾照、车辆、违章等',
    '住房服务': '公积金、房产、物业等'
  }
  return descMap[category] || ''
}

const viewGuide = (guide) => {
  message.warning('该功能暂未实现')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.guide-page {
  .guide-card {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    padding: $spacing-lg;
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    cursor: pointer;
    transition: transform $transition-fast, box-shadow $transition-fast;

    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-lg;
    }

    .guide-icon {
      width: 56px;
      height: 56px;
      border-radius: $border-radius-md;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      color: $primary-color;
      flex-shrink: 0;
    }

    .guide-info {
      flex: 1;
      min-width: 0;

      .guide-title {
        font-size: $font-size-lg;
        font-weight: 600;
        color: $text-color-primary;
        margin: 0 0 $spacing-xs;
      }

      .guide-desc {
        font-size: $font-size-sm;
        color: $text-color-secondary;
        margin: 0 0 $spacing-xs;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .guide-meta {
        font-size: $font-size-xs;
        color: $text-color-placeholder;
      }
    }
  }
}
</style>
