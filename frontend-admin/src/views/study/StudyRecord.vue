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
        <a-timeline-item v-for="record in recentRecords" :key="record.id" :color="record.color">
          <p class="record-title">{{ record.title }}</p>
          <p class="record-time">{{ record.time }}</p>
        </a-timeline-item>
      </a-timeline>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStudyStats, getRecentRecords } from '@/api/studyRecord'
import { getMyExamRecords } from '@/api/exam'

const totalHours = ref(0)
const completedCourses = ref(0)
const avgScore = ref(0)
const recentRecords = ref([])

const fetchData = async () => {
  try {
    const [stats, records, examRecords] = await Promise.all([
      getStudyStats(),
      getRecentRecords(10),
      getMyExamRecords()
    ])
    
    totalHours.value = stats.totalHours || 0
    completedCourses.value = stats.completedCourses || 0
    
    // 计算平均考试成绩
    if (examRecords && examRecords.length > 0) {
      const totalScore = examRecords.reduce((sum, record) => sum + (record.score || 0), 0)
      avgScore.value = Math.round(totalScore / examRecords.length)
    } else {
      avgScore.value = 0
    }
    
    // 处理课程记录
    const courseRecords = (records || []).map(item => ({
      id: `course_${item.id}`,
      title: item.progress >= 100 
        ? `完成《${item.courseTitle}》全部课程`
        : `学习《${item.courseTitle}》进度${item.progress}%`,
      time: item.lastStudyTime?.replace('T', ' ').substring(0, 16) || '',
      color: item.progress >= 100 ? 'green' : 'blue',
      timestamp: item.lastStudyTime ? new Date(item.lastStudyTime).getTime() : 0
    }))
    
    // 处理考试记录
    const examRecordList = (examRecords || []).map(item => ({
      id: `exam_${item.id}`,
      title: `参加《${item.examName}》考试，得分${item.score}分，${item.isPassed ? '通过' : '未通过'}`,
      time: item.submitTime?.replace('T', ' ').substring(0, 16) || '',
      color: item.isPassed ? 'green' : 'red',
      timestamp: item.submitTime ? new Date(item.submitTime).getTime() : 0
    }))
    
    // 合并并按时间倒序排序
    const allRecords = [...courseRecords, ...examRecordList]
    allRecords.sort((a, b) => b.timestamp - a.timestamp)
    recentRecords.value = allRecords.slice(0, 10)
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
