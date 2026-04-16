<template>
  <div class="record-page">
    <div class="page-header">
      <h1 class="page-title">学习记录</h1>
      <p class="page-desc">查看您的学习历史和进度</p>
    </div>

    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :lg="8">
        <div class="stat-card">
          <div class="stat-value">{{ totalHours }}</div>
          <div class="stat-label">累计学习时长（小时）</div>
        </div>
      </a-col>
      <a-col :xs="24" :lg="8">
        <div class="stat-card">
          <div class="stat-value">{{ completedCourses }}</div>
          <div class="stat-label">已完成课程</div>
        </div>
      </a-col>
      <a-col :xs="24" :lg="8">
        <div class="stat-card">
          <div class="stat-value">{{ avgScore }}</div>
          <div class="stat-label">平均考试成绩</div>
        </div>
      </a-col>
    </a-row>

    <div class="card" style="margin-top: 16px">
      <h3 class="card-title">最近学习</h3>
      <a-timeline>
        <a-timeline-item v-for="record in allRecords" :key="record.id" :color="record.color">
          <p class="record-title">{{ record.title }}</p>
          <p class="record-time">{{ record.time }}</p>
        </a-timeline-item>
      </a-timeline>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getStudyStats, getRecentRecords } from '@/api/studyRecord'
import { getExamResults } from '@/api/exam'

const totalHours = ref(0)
const completedCourses = ref(0)
const avgScore = ref(0)
const recentRecords = ref([])
const examResults = ref([])

const allRecords = computed(() => {
  const courseRecords = (recentRecords.value || []).map(item => ({
    id: `course-${item.id}`,
    title: item.progress >= 100 
      ? `完成《${item.courseTitle}》全部课程`
      : `学习《${item.courseTitle}》进度${item.progress}%`,
    time: item.lastStudyTime?.replace('T', ' ').substring(0, 16) || '',
    color: item.progress >= 100 ? 'green' : 'blue',
    type: 'course'
  }))

  const examRecords = (examResults.value || []).map(item => ({
    id: `exam-${item.id}`,
    title: `参加"${item.examName || '考试'}"，得分：${item.score}分`,
    time: item.submitTime?.replace('T', ' ').substring(0, 16) || '',
    color: item.score >= 60 ? 'green' : 'red',
    type: 'exam'
  }))

  return [...courseRecords, ...examRecords].sort((a, b) => {
    return new Date(b.time) - new Date(a.time)
  }).slice(0, 10)
})

const calculatedAvgScore = computed(() => {
  if (examResults.value.length === 0) return 0
  const total = examResults.value.reduce((sum, item) => sum + (item.score || 0), 0)
  return Math.round(total / examResults.value.length)
})

const fetchData = async () => {
  try {
    const [stats, records, exams] = await Promise.all([
      getStudyStats(),
      getRecentRecords(5),
      getExamResults()
    ])
    
    totalHours.value = stats.totalHours || 0
    completedCourses.value = stats.completedCourses || 0
    avgScore.value = stats.avgScore || calculatedAvgScore.value
    
    recentRecords.value = records || []
    examResults.value = exams || []

    if (avgScore.value === 0 && examResults.value.length > 0) {
      avgScore.value = calculatedAvgScore.value
    }
  } catch (error) {
    console.error('获取学习记录失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.record-page {
  .stat-card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-xl;
    text-align: center;

    .stat-value {
      font-size: 36px;
      font-weight: 600;
      color: $primary-color;
    }

    .stat-label {
      font-size: $font-size-md;
      color: $text-color-secondary;
      margin-top: $spacing-sm;
    }
  }

  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;

    .card-title {
      font-size: $font-size-lg;
      font-weight: 600;
      margin-bottom: $spacing-lg;
    }
  }

  .record-title {
    margin: 0;
    color: $text-color-primary;
  }

  .record-time {
    margin: 0;
    font-size: $font-size-xs;
    color: $text-color-secondary;
  }
}
</style>
