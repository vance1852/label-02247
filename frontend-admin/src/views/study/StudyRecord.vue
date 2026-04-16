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
      <h3 class="card-title">考试成绩</h3>
      <a-table :columns="examColumns" :data-source="examRecords" :loading="loading" row-key="id" :pagination="false">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'score'">
            <span :class="{ 'score-passed': record.isPassed, 'score-failed': !record.isPassed }">
              {{ record.score }}分
            </span>
          </template>
          <template v-if="column.key === 'isPassed'">
            <a-tag :color="record.isPassed ? 'green' : 'red'">
              {{ record.isPassed ? '通过' : '未通过' }}
            </a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-button type="link" size="small" @click="viewExamResult(record)">查看详情</a-button>
          </template>
        </template>
      </a-table>
    </div>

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
import { useRouter } from 'vue-router'
import { getStudyStats, getRecentRecords } from '@/api/studyRecord'
import { getExamRecords } from '@/api/exam'

const router = useRouter()
const loading = ref(false)
const totalHours = ref(0)
const completedCourses = ref(0)
const avgScore = ref(0)
const recentRecords = ref([])
const examRecords = ref([])

const examColumns = [
  { title: '考试名称', dataIndex: 'examName', key: 'examName' },
  { title: '得分', dataIndex: 'score', key: 'score', width: 100 },
  { title: '总分', dataIndex: 'totalScore', key: 'totalScore', width: 80 },
  { title: '是否通过', dataIndex: 'isPassed', key: 'isPassed', width: 100 },
  { title: '提交时间', dataIndex: 'submitTimeText', key: 'submitTime', width: 160 },
  { title: '操作', key: 'action', width: 100 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const [stats, records, examData] = await Promise.all([
      getStudyStats(),
      getRecentRecords(5),
      getExamRecords()
    ])
    
    totalHours.value = stats.totalHours || 0
    completedCourses.value = stats.completedCourses || 0
    avgScore.value = stats.avgScore || 0
    
    recentRecords.value = (records || []).map(item => ({
      id: item.id,
      title: item.progress >= 100 
        ? `完成《${item.courseTitle}》全部课程`
        : `学习《${item.courseTitle}》进度${item.progress}%`,
      time: item.lastStudyTime?.replace('T', ' ').substring(0, 16) || '',
      color: item.progress >= 100 ? 'green' : 'blue'
    }))

    examRecords.value = (examData || []).map(item => ({
      ...item,
      submitTimeText: item.submitTime?.replace('T', ' ').substring(0, 16) || ''
    }))
  } catch (error) {
    console.error('获取学习记录失败:', error)
  } finally {
    loading.value = false
  }
}

const viewExamResult = (record) => {
  router.push(`/study/exam/${record.examId}/result`)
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

  .score-passed {
    color: #52c41a;
    font-weight: 600;
  }

  .score-failed {
    color: #ff4d4f;
    font-weight: 600;
  }
}
</style>
