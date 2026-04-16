<template>
  <div class="exam-page">
    <div class="page-header">
      <h1 class="page-title">考试中心</h1>
      <p class="page-desc">参加在线考试和测评</p>
    </div>

    <div class="card">
      <a-table :columns="columns" :data-source="examList" :loading="loading" row-key="id">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">{{ record.statusText }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-button v-if="record.status === 'available'" type="primary" size="small" @click="startExam(record)">
              开始考试
            </a-button>
            <a-button v-else-if="record.status === 'completed'" size="small" @click="viewResult(record)">
              查看成绩
            </a-button>
            <span v-else class="text-muted">暂不可用</span>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { getExamList } from '@/api/exam'

const router = useRouter()
const loading = ref(false)
const examList = ref([])

const columns = [
  { title: '考试名称', dataIndex: 'name', key: 'name' },
  { title: '考试时长', dataIndex: 'durationText', key: 'duration', width: 100 },
  { title: '总分', dataIndex: 'totalScore', key: 'totalScore', width: 80 },
  { title: '我的成绩', dataIndex: 'scoreText', key: 'score', width: 100 },
  { title: '截止时间', dataIndex: 'deadlineText', key: 'deadline', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 120 }
]

const statusMap = {
  'upcoming': { text: '未开始', status: 'upcoming' },
  'available': { text: '可参加', status: 'available' },
  'completed': { text: '已完成', status: 'completed' }
}

const getStatusColor = (status) => {
  const colors = { available: 'green', completed: 'blue', upcoming: 'orange' }
  return colors[status] || 'default'
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getExamList()
    examList.value = (data || []).map(item => ({
      ...item,
      durationText: item.duration ? `${item.duration}分钟` : '未知',
      deadlineText: item.deadline?.split('T')[0] || '',
      statusText: statusMap[item.status]?.text || item.statusText || '未知',
      status: statusMap[item.status]?.status || item.status || 'upcoming',
      scoreText: item.score !== undefined && item.score !== null ? `${item.score}分` : '-'
    }))
  } catch (error) {
    console.error('获取考试列表失败:', error)
  } finally {
    loading.value = false
  }
}

const startExam = (record) => {
  Modal.confirm({
    title: '确认开始考试',
    content: `您确定要开始"${record.name}"吗？考试开始后将计时，中途退出视为自动交卷。`,
    okText: '开始考试',
    cancelText: '取消',
    onOk: () => {
      router.push(`/study/exam/take/${record.id}`)
    }
  })
}

const viewResult = (record) => {
  router.push(`/study/exam/result/${record.id}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.exam-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }

  .text-muted {
    color: $text-color-placeholder;
  }
}
</style>
