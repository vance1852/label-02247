<template>
  <div class="exam-result-page">
    <div class="result-card">
      <div class="result-header">
        <CheckCircleOutlined v-if="isPassed" class="icon success" />
        <CloseCircleOutlined v-else class="icon failed" />
        <h1 class="result-title">{{ isPassed ? '恭喜您，考试通过！' : '很遗憾，考试未通过' }}</h1>
      </div>

      <div class="score-display">
        <div class="score-circle">
          <span class="score-value">{{ result?.score || 0 }}</span>
          <span class="score-label">分</span>
        </div>
      </div>

      <div class="result-info">
        <a-descriptions :column="2" bordered>
          <a-descriptions-item label="考试名称">{{ examName }}</a-descriptions-item>
          <a-descriptions-item label="考试状态">
            <a-tag :color="isPassed ? 'green' : 'red'">{{ isPassed ? '通过' : '未通过' }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="提交时间">{{ submitTimeText }}</a-descriptions-item>
          <a-descriptions-item label="满分">{{ totalScore }}分</a-descriptions-item>
        </a-descriptions>
      </div>

      <div class="action-buttons">
        <a-button type="primary" @click="goBack">
          返回考试中心
        </a-button>
        <a-button @click="goToRecord">
          查看学习记录
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons-vue'
import { getExamResult, getExamDetail } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const examId = route.params.id

const result = ref(null)
const examName = ref('')
const totalScore = ref(100)

const isPassed = computed(() => {
  return (result.value?.score || 0) >= 60
})

const submitTimeText = computed(() => {
  if (!result.value?.submitTime) return '-'
  return result.value.submitTime.replace('T', ' ').substring(0, 19)
})

const fetchData = async () => {
  try {
    const [examData, resultData] = await Promise.all([
      getExamDetail(examId),
      getExamResult(examId)
    ])
    examName.value = examData.name
    totalScore.value = examData.totalScore || 100
    result.value = resultData
  } catch (error) {
    message.error('加载成绩失败')
  }
}

const goBack = () => {
  router.push('/study/exam')
}

const goToRecord = () => {
  router.push('/study/record')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.exam-result-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 120px);
  padding: $spacing-xl;

  .result-card {
    width: 100%;
    max-width: 600px;
    background: $bg-color-white;
    border-radius: $border-radius-lg;
    box-shadow: $box-shadow-lg;
    padding: $spacing-xxl;
    text-align: center;

    .result-header {
      margin-bottom: $spacing-xl;

      .icon {
        font-size: 64px;
        margin-bottom: $spacing-md;

        &.success {
          color: #52c41a;
        }

        &.failed {
          color: #ff4d4f;
        }
      }

      .result-title {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
        color: $text-color-primary;
      }
    }

    .score-display {
      margin-bottom: $spacing-xl;

      .score-circle {
        display: inline-flex;
        align-items: baseline;
        justify-content: center;
        width: 160px;
        height: 160px;
        border-radius: 50%;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;

        .score-value {
          font-size: 64px;
          font-weight: 700;
          line-height: 160px;
        }

        .score-label {
          font-size: 20px;
          margin-left: 4px;
        }
      }
    }

    .result-info {
      margin-bottom: $spacing-xl;
      text-align: left;
    }

    .action-buttons {
      display: flex;
      gap: $spacing-md;
      justify-content: center;
    }
  }
}
</style>
