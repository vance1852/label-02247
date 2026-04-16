<template>
  <div class="exam-paper-page">
    <div class="exam-header" v-if="exam">
      <div class="exam-info">
        <h1 class="exam-title">{{ exam.name }}</h1>
        <div class="exam-meta">
          <span>总分：{{ exam.totalScore }}分</span>
          <span>及格分：{{ exam.passScore }}分</span>
        </div>
      </div>
      <div class="timer-box" :class="{ warning: remainingTime < 300 }">
        <div class="timer-label">剩余时间</div>
        <div class="timer-value">{{ formatTime(remainingTime) }}</div>
      </div>
    </div>

    <div class="question-list" v-loading="loading">
      <div v-for="(question, index) in questions" :key="question.id" class="question-card">
        <div class="question-header">
          <span class="question-number">第{{ index + 1 }}题</span>
          <span class="question-type">{{ getTypeText(question.type) }}</span>
          <span class="question-score">（{{ question.score }}分）</span>
        </div>
        <div class="question-content">{{ question.content }}</div>
        <div class="question-options">
          <template v-if="question.type === 'single'">
            <a-radio-group v-model="answers['q_' + question.id]">
              <div v-for="opt in parseOptions(question.options)" :key="opt.key" class="option-item">
                <a-radio :value="opt.key">{{ opt.key }}. {{ opt.value }}</a-radio>
              </div>
            </a-radio-group>
          </template>
          <template v-else-if="question.type === 'multiple'">
            <a-checkbox-group v-model="multipleAnswers['q_' + question.id]">
              <div v-for="opt in parseOptions(question.options)" :key="opt.key" class="option-item">
                <a-checkbox :value="opt.key">{{ opt.key }}. {{ opt.value }}</a-checkbox>
              </div>
            </a-checkbox-group>
          </template>
          <template v-else-if="question.type === 'judge'">
            <a-radio-group v-model="answers['q_' + question.id]">
              <div class="option-item">
                <a-radio value="true">正确</a-radio>
              </div>
              <div class="option-item">
                <a-radio value="false">错误</a-radio>
              </div>
            </a-radio-group>
          </template>
        </div>
      </div>
    </div>

    <div class="submit-bar">
      <a-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
        提交试卷
      </a-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { startExam, submitExam } from '@/api/exam'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const exam = ref(null)
const questions = ref([])
const answers = ref({})
const multipleAnswers = ref({})
const remainingTime = ref(0)
let timer = null

const getTypeText = (type) => {
  const map = { single: '单选题', multiple: '多选题', judge: '判断题' }
  return map[type] || type
}

const parseOptions = (optionsStr) => {
  try {
    return JSON.parse(optionsStr || '[]')
  } catch (e) {
    return []
  }
}

const formatTime = (seconds) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const fetchExamData = async () => {
  loading.value = true
  try {
    const data = await startExam(route.params.id)
    exam.value = data.exam
    questions.value = data.questions || []
    remainingTime.value = (exam.value.duration || 60) * 60
    startTimer()
  } catch (error) {
    message.error(error.message || '加载考试失败')
    router.push('/study/exam')
  } finally {
    loading.value = false
  }
}

const startTimer = () => {
  timer = setInterval(() => {
    remainingTime.value--
    if (remainingTime.value <= 0) {
      clearInterval(timer)
      handleTimeout()
    }
  }, 1000)
}

const handleTimeout = () => {
  Modal.warning({
    title: '考试超时',
    content: '考试时间已到，系统将自动提交您的答卷',
    okText: '确定',
    onOk: () => {
      handleSubmit(true)
    }
  })
}

const handleSubmit = async (isTimeout = false) => {
  const finalAnswers = { ...answers.value }
  Object.keys(multipleAnswers.value).forEach(key => {
    if (multipleAnswers.value[key]?.length > 0) {
      finalAnswers[key] = multipleAnswers.value[key].sort().join(',')
    }
  })

  const answeredCount = Object.keys(finalAnswers).filter(k => finalAnswers[k]).length
  const totalCount = questions.value.length
  
  if (!isTimeout && answeredCount < totalCount) {
    Modal.confirm({
      title: '确认提交',
      content: `您还有 ${totalCount - answeredCount} 道题未作答，确定要提交吗？`,
      okText: '确认提交',
      cancelText: '继续答题',
      onOk: async () => {
        await doSubmit(finalAnswers)
      }
    })
  } else {
    await doSubmit(finalAnswers)
  }
}

const doSubmit = async (finalAnswers) => {
  submitting.value = true
  try {
    await submitExam(route.params.id, finalAnswers)
    message.success('提交成功')
    router.push(`/study/exam/${route.params.id}/result`)
  } catch (error) {
    message.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchExamData()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style lang="scss" scoped>
.exam-paper-page {
  max-width: 900px;
  margin: 0 auto;
  padding-bottom: 80px;

  .exam-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: $bg-color-white;
    padding: $spacing-lg;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    margin-bottom: $spacing-lg;

    .exam-title {
      margin: 0 0 $spacing-sm 0;
      font-size: 20px;
    }

    .exam-meta {
      color: $text-color-secondary;
      font-size: 14px;
      gap: $spacing-lg;
      display: flex;
    }

    .timer-box {
      text-align: center;
      padding: $spacing-md $spacing-lg;
      background: #f0f5ff;
      border-radius: $border-radius-md;
      min-width: 120px;

      &.warning {
        background: #fff2e8;
        .timer-value {
          color: #fa8c16;
        }
      }

      .timer-label {
        font-size: 12px;
        color: $text-color-secondary;
        margin-bottom: 4px;
      }

      .timer-value {
        font-size: 24px;
        font-weight: 600;
        color: $primary-color;
        font-family: monospace;
      }
    }
  }

  .question-list {
    .question-card {
      background: $bg-color-white;
      padding: $spacing-lg;
      border-radius: $border-radius-md;
      box-shadow: $box-shadow-sm;
      margin-bottom: $spacing-md;

      .question-header {
        margin-bottom: $spacing-md;
        font-size: 16px;

        .question-number {
          font-weight: 600;
          margin-right: $spacing-sm;
        }

        .question-type {
          color: $primary-color;
          font-size: 14px;
          margin-right: $spacing-sm;
        }

        .question-score {
          color: $text-color-secondary;
          font-size: 14px;
        }
      }

      .question-content {
        font-size: 15px;
        line-height: 1.8;
        margin-bottom: $spacing-md;
      }

      .question-options {
        .option-item {
          padding: $spacing-sm 0;
        }
      }
    }
  }

  .submit-bar {
    position: fixed;
    bottom: 0;
    left: 240px;
    right: 0;
    background: $bg-color-white;
    padding: $spacing-md;
    border-top: 1px solid $border-color;
    display: flex;
    justify-content: center;
    z-index: 100;
  }
}
</style>
