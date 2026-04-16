<template>
  <div class="take-exam-page">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">{{ examName }}</h1>
      </div>
      <div class="header-right">
        <div class="timer" :class="{ warning: remainingTime < 300 }">
          <ClockCircleOutlined />
          <span>{{ formatTime(remainingTime) }}</span>
        </div>
        <a-button type="primary" @click="submitExam" :loading="submitting">
          提交试卷
        </a-button>
      </div>
    </div>

    <div class="questions-container">
      <div v-for="(question, index) in questions" :key="question.id" class="question-card">
        <div class="question-header">
          <span class="question-number">第 {{ index + 1 }} 题</span>
          <a-tag color="blue">{{ getTypeText(question.type) }}</a-tag>
          <span class="question-score">（{{ question.score }}分）</span>
        </div>
        <div class="question-content">{{ question.content }}</div>
        <div class="question-options">
          <template v-if="question.type === 'single'">
            <a-radio-group v-model:value="answers[question.id]" @change="onAnswerChange">
              <a-radio v-for="(option, optKey) in parseOptions(question.options)" :key="optKey" :value="optKey">
                <span class="option-label">{{ getOptionLabel(optKey) }}.</span>
                {{ option }}
              </a-radio>
            </a-radio-group>
          </template>

          <template v-else-if="question.type === 'multiple'">
            <a-checkbox-group v-model:value="multipleAnswers[question.id]" @change="onMultipleChange(question.id)">
              <a-checkbox v-for="(option, optKey) in parseOptions(question.options)" :key="optKey" :value="optKey">
                <span class="option-label">{{ getOptionLabel(optKey) }}.</span>
                {{ option }}
              </a-checkbox>
            </a-checkbox-group>
          </template>

          <template v-else-if="question.type === 'judge'">
            <a-radio-group v-model:value="answers[question.id]" @change="onAnswerChange">
              <a-radio value="true">正确</a-radio>
              <a-radio value="false">错误</a-radio>
            </a-radio-group>
          </template>
        </div>
      </div>
    </div>

    <div class="submit-footer">
      <a-button type="primary" size="large" @click="submitExam" :loading="submitting">
        提交试卷
      </a-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { ClockCircleOutlined } from '@ant-design/icons-vue'
import { getExamDetail, getExamQuestions, submitExam as submitExamApi } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const examId = route.params.id

const examName = ref('')
const questions = ref([])
const answers = ref({})
const multipleAnswers = ref({})
const remainingTime = ref(0)
const submitting = ref(false)
let timer = null

const getTypeText = (type) => {
  const map = { single: '单选题', multiple: '多选题', judge: '判断题' }
  return map[type] || type
}

const getOptionLabel = (index) => {
  return String.fromCharCode(65 + parseInt(index))
}

const parseOptions = (optionsStr) => {
  try {
    return JSON.parse(optionsStr)
  } catch (e) {
    return {}
  }
}

const formatTime = (seconds) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const onAnswerChange = () => {
}

const onMultipleChange = (questionId) => {
  const selected = multipleAnswers.value[questionId] || []
  answers.value[questionId] = selected.sort().join(',')
}

const fetchData = async () => {
  try {
    const exam = await getExamDetail(examId)
    examName.value = exam.name
    remainingTime.value = (exam.duration || 60) * 60

    const qs = await getExamQuestions(examId)
    questions.value = qs || []

    questions.value.forEach(q => {
      answers.value[q.id] = q.type === 'multiple' ? '' : null
      if (q.type === 'multiple') {
        multipleAnswers.value[q.id] = []
      }
    })

    startTimer()
  } catch (error) {
    message.error('加载题目失败')
    router.back()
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
    content: '考试时间已到，系统将自动提交您的答案',
    okText: '确定',
    onOk: () => {
      doSubmit()
    }
  })
}

const submitExam = () => {
  const unanswered = questions.value.filter(q => !answers.value[q.id])
  if (unanswered.length > 0) {
    Modal.confirm({
      title: '确认提交',
      content: `还有 ${unanswered.length} 道题未作答，确定要提交吗？`,
      okText: '确定提交',
      cancelText: '继续答题',
      onOk: () => {
        doSubmit()
      }
    })
  } else {
    Modal.confirm({
      title: '确认提交',
      content: '确定要提交试卷吗？',
      okText: '确定提交',
      cancelText: '继续答题',
      onOk: () => {
        doSubmit()
      }
    })
  }
}

const doSubmit = async () => {
  if (submitting.value) return
  submitting.value = true
  try {
    const result = await submitExam(examId, answers.value)
    message.success('提交成功')
    clearInterval(timer)
    router.push(`/study/exam/result/${examId}`)
  } catch (error) {
    message.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchData()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style lang="scss" scoped>
.take-exam-page {
  padding-bottom: 100px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
    padding: $spacing-lg;
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-sm;

    .header-left {
      .page-title {
        margin: 0;
        font-size: 20px;
        font-weight: 600;
      }
    }

    .header-right {
      display: flex;
      align-items: center;
      gap: $spacing-md;

      .timer {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 16px;
        background: $bg-color-gray;
        border-radius: $border-radius-sm;
        font-size: 18px;
        font-weight: 600;
        color: $text-color-primary;

        &.warning {
          background: #fff2e8;
          color: #fa541c;
        }
      }
    }
  }

  .questions-container {
    display: flex;
    flex-direction: column;
    gap: $spacing-md;
  }

  .question-card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-sm;
    padding: $spacing-lg;

    .question-header {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      margin-bottom: $spacing-md;

      .question-number {
        font-size: 16px;
        font-weight: 600;
      }

      .question-score {
        margin-left: auto;
        color: $text-color-secondary;
      }
    }

    .question-content {
      font-size: 15px;
      line-height: 1.6;
      margin-bottom: $spacing-lg;
      color: $text-color-primary;
    }

    .question-options {
      :deep(.ant-radio-group),
      :deep(.ant-checkbox-group) {
        display: flex;
        flex-direction: column;
        gap: $spacing-md;
      }

      :deep(.ant-radio-wrapper),
      :deep(.ant-checkbox-wrapper) {
        display: flex;
        align-items: flex-start;
        gap: 8px;
      }

      .option-label {
        font-weight: 500;
        margin-right: 4px;
      }
    }
  }

  .submit-footer {
    position: fixed;
    bottom: 0;
    left: 256px;
    right: 0;
    padding: $spacing-md;
    background: $bg-color-white;
    border-top: 1px solid $border-color;
    display: flex;
    justify-content: center;
    z-index: 100;
  }
}
</style>
