<template>
  <div class="course-page">
    <div class="page-header">
      <h1 class="page-title">课程学习</h1>
      <p class="page-desc">浏览和学习在线课程</p>
    </div>

    <a-spin :spinning="loading">
      <a-row :gutter="[16, 16]">
        <a-col v-for="course in courseList" :key="course.id" :xs="24" :sm="12" :lg="8" :xl="6">
          <div class="course-card" @click="viewCourse(course)">
            <div class="course-cover">
              <div class="cover-placeholder">
                <ReadOutlined />
              </div>
              <div class="course-progress" v-if="course.progress > 0">
                <a-progress :percent="course.progress" :show-info="false" size="small" />
              </div>
            </div>
            <div class="course-info">
              <h3 class="course-title">{{ course.title }}</h3>
              <p class="course-desc">{{ course.description }}</p>
              <div class="course-meta">
                <span><ClockCircleOutlined /> {{ course.duration }}</span>
                <span><UserOutlined /> {{ course.students }}人学习</span>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
    </a-spin>

    <!-- 课程详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="currentCourse.title"
      width="600px"
      @ok="startLearning"
      okText="开始学习"
    >
      <div class="course-detail">
        <div class="detail-cover">
          <div class="cover-placeholder large">
            <ReadOutlined />
          </div>
        </div>
        <a-descriptions :column="2" bordered size="small">
          <a-descriptions-item label="课程分类">{{ currentCourse.category }}</a-descriptions-item>
          <a-descriptions-item label="课程时长">{{ currentCourse.duration }}</a-descriptions-item>
          <a-descriptions-item label="学习人数">{{ currentCourse.students }}人</a-descriptions-item>
          <a-descriptions-item label="学习进度">{{ currentCourse.progress }}%</a-descriptions-item>
          <a-descriptions-item label="课程简介" :span="2">{{ currentCourse.description }}</a-descriptions-item>
        </a-descriptions>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { ReadOutlined, ClockCircleOutlined, UserOutlined } from '@ant-design/icons-vue'
import { getCourseList, getCourseDetail } from '@/api/course'

const loading = ref(false)
const courseList = ref([])
const detailVisible = ref(false)
const currentCourse = ref({})

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getCourseList()
    courseList.value = (data || []).map(item => ({
      ...item,
      duration: item.duration || '未知',
      students: item.students || 0,
      progress: item.progress || 0
    }))
  } catch (error) {
    console.error('获取课程列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewCourse = async (course) => {
  try {
    const detail = await getCourseDetail(course.id)
    currentCourse.value = {
      ...detail,
      duration: detail.duration || '未知',
      students: detail.students || 0,
      progress: detail.progress || 0,
      category: detail.category || '未分类'
    }
    detailVisible.value = true
  } catch (error) {
    console.error('获取课程详情失败:', error)
  }
}

const startLearning = () => {
  message.success('开始学习课程：' + currentCourse.value.title)
  detailVisible.value = false
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.course-page {
  .course-card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    overflow: hidden;
    cursor: pointer;
    transition: transform $transition-fast, box-shadow $transition-fast;
    &:hover {
      transform: translateY(-4px);
      box-shadow: $box-shadow-lg;
    }
    .course-cover {
      position: relative;
      height: 140px;
      background: linear-gradient(135deg, $primary-color, #40a9ff);
      .cover-placeholder {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 48px;
        color: rgba(255, 255, 255, 0.5);
      }
      .course-progress {
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        padding: 0 $spacing-sm;
      }
    }
    .course-info {
      padding: $spacing-md;
      .course-title {
        font-size: $font-size-md;
        font-weight: 600;
        color: $text-color-primary;
        margin: 0 0 $spacing-xs;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      .course-desc {
        font-size: $font-size-sm;
        color: $text-color-secondary;
        margin: 0 0 $spacing-sm;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      .course-meta {
        display: flex;
        justify-content: space-between;
        font-size: $font-size-xs;
        color: $text-color-placeholder;
        span {
          display: flex;
          align-items: center;
          gap: $spacing-xs;
        }
      }
    }
  }
  .course-detail {
    .detail-cover {
      height: 180px;
      background: linear-gradient(135deg, $primary-color, #40a9ff);
      border-radius: $border-radius-md;
      margin-bottom: $spacing-lg;
      .cover-placeholder.large {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 64px;
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
}
</style>
