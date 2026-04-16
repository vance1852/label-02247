<template>
  <div class="take-exam-page">
    <div class="exam-header">
      <div class="exam-info">
        <h2>{{ examInfo.name }}</h2>
        <div class="exam-meta">
          <span>总分：{{ examInfo.totalScore }}分</span>
          <span>及格分：{{ examInfo.passScore }}分</span>
          <span>时长：{{ examInfo.duration }}分钟</span>
        </div>
      </div>
      <div class="countdown">
        <a-statistic title="剩余时间" :value="timeLeft" format="mm:ss" :value-style="{ color: timeLeft < 300 ? '#ff4d4f' : '#3f8600' }" />
      </div>
    </div>

    <div class="exam-content" v-if="!submitted">
      <a-steps :current="currentQuestionIndex" direction="vertical" class="question-steps">
        <a-step
          v-for="(question, index) in questions"
          :key="question.id"
          :title="`第${index + 1}题（${question.score}分）`"
          :description="question.content"
        >
          <div class="question-options" v-if="index === currentQuestionIndex">
            <!-- 单选题 -->
            <a-radio-group v-if="question.type === 'single'" v-model:value="answers[question.id]">
              <a-space direction="vertical">
                <a-radio v-for="(option, optIndex) in JSON.parse(question.options)" :key="optIndex" :value="String.fromCharCode(65 + optIndex)">
                  {{ String.fromCharCode(65 + optIndex) }}. {{ option }}
                </a-radio>
              </a-space>
            </a-radio-group>

            <!-- 多选题 -->
            <a-checkbox-group v-if="question.type === 'multiple'" v-model:value="answers[question.id]">
              <a-space direction="vertical">
                <a-checkbox v-for="(option, optIndex) in JSON.parse(question.options)" :key="optIndex" :value="String.fromCharCode(65 + optIndex)">
                  {{ String.fromCharCode(65 + optIndex) }}. {{ option }}
                </a-checkbox>
              </a-space>
            </a-checkbox-group>

            <!-- 判断题 -->
            <a-radio-group v-if="question.type === 'judge'" v-model:value="answers[question.id]">
              <a-space direction="vertical">
                <a-radio value="T">正确</a-radio>
                <a-radio value="F">错误</a-radio>
              </a-space>
            </a-radio-group>
          </div>
        </a-step>
      </a-steps>

      <div class="question-nav">
        <a-button :disabled="currentQuestionIndex === 0" @click="prevQuestion">上一题</a-button>
        <a-button :disabled="currentQuestionIndex === questions.length - 1" @click="nextQuestion">下一题</a-button>
        <a-button type="primary" @click="showSubmitConfirm = true" :loading="submitLoading" style="margin-left: 20px">交卷</a-button>
      </div>
    </div>

    <!-- 提交结果 -->
    <div class="result-card" v-if="submitted">
      <a-result
        :status="record.isPassed ? 'success' : 'error'"
        :title="record.isPassed ? '考试通过' : '考试未通过'"
        :sub-title="`您的得分：${record.score}分，及格分：${examInfo.passScore}分`"
      >
        <template #extra>
          <a-space>
            <a-button type="primary" @click="$router.push('/study/exam')">返回考试列表</a-button>
            <a-button @click="$router.push('/study/record')">查看学习记录</a-button>
          </a-space>
        </template>
      </a-result>

      <div class="answer-review" style="margin-top: 32px;">
        <h3 style="margin-bottom: 16px;">答题详情</h3>
        <div v-for="(question, index) in questions" :key="question.id" class="question-item">
          <div class="question-header">
            <span class="question-index">第{{ index + 1 }}题（{{ question.score }}分）</span>
            <a-tag :color="isAnswerCorrect(question) ? 'success' : 'error'">
              {{ isAnswerCorrect(question) ? '正确' : '错误' }}
            </a-tag>
          </div>
          <div class="question-content">{{ question.content }}</div>
          
          <!-- 选项展示 -->
          <div class="question-options" style="margin: 12px 0 12px 24px;">
            <div v-if="question.type === 'single' || question.type === 'multiple'">
              <div v-for="(option, optIndex) in JSON.parse(question.options)" :key="optIndex" class="option-item">
                <span :class="getOptionClass(question, String.fromCharCode(65 + optIndex))">
                  {{ String.fromCharCode(65 + optIndex) }}. {{ option }}
                </span>
              </div>
            </div>
            <div v-if="question.type === 'judge'">
              <div class="option-item">
                <span :class="getOptionClass(question, 'T')">A. 正确</span>
              </div>
              <div class="option-item">
                <span :class="getOptionClass(question, 'F')">B. 错误</span>
              </div>
            </div>
          </div>

          <div class="answer-info">
            <span class="user-answer">你的答案：{{ userAnswers[question.id] || '未作答' }}</span>
            <span class="correct-answer">正确答案：{{ question.answer }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 提交确认弹窗 -->
    <a-modal
      v-model:open="showSubmitConfirm"
      title="确认交卷"
      ok-text="确认交卷"
      cancel-text="取消"
      @ok="handleSubmitExam"
    >
      <p>您确定要提交试卷吗？提交后将无法修改答案。</p>
      <p>已答题数：{{ answeredCount }}/{{ questions.length }}</p>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import { getExamDetail, getExamQuestions, startExam, submitExam } from '@/api/exam'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const examId = route.params.id
const isViewResult = route.query.viewResult === '1'

const examInfo = ref({})
const questions = ref([])
const answers = ref({})
const currentQuestionIndex = ref(0)
const timeLeft = ref(0)
const timer = ref(null)
const submitted = ref(false)
const record = ref({})
const showSubmitConfirm = ref(false)
const submitLoading = ref(false)
const userAnswers = ref({})

const answeredCount = computed(() => {
  return Object.keys(answers.value).length
})

const isAnswerCorrect = (question) => {
  const userAns = userAnswers.value[question.id]
  return userAns === question.answer
}

const getOptionClass = (question, option) => {
  const userAns = userAnswers.value[question.id]
  const isCorrect = option === question.answer
  const isUserSelected = userAns === option
  
  if (isCorrect) {
    return 'text-success font-weight-bold'
  }
  if (isUserSelected && !isCorrect) {
    return 'text-danger text-decoration-line-through'
  }
  return ''
}

const fetchExamInfo = async () => {
  try {
    const data = await getExamDetail(examId)
    examInfo.value = data
    timeLeft.value = data.duration * 60
  } catch (error) {
    message.error('获取考试信息失败')
  }
}

const fetchQuestions = async () => {
  try {
    const data = await getExamQuestions(examId)
    questions.value = data
  } catch (error) {
    message.error('获取题目失败')
  }
}

const startCountdown = () => {
  timer.value = setInterval(() => {
    timeLeft.value--
    if (timeLeft.value <= 0) {
      clearInterval(timer.value)
      Modal.warning({
        title: '考试时间到',
        content: '您的考试时间已用完，系统将自动提交试卷',
        okText: '确定',
        onOk: () => {
          handleSubmitExam(true)
        }
      })
    }
  }, 1000)
}

const prevQuestion = () => {
  if (currentQuestionIndex.value > 0) {
    currentQuestionIndex.value--
  }
}

const nextQuestion = () => {
  if (currentQuestionIndex.value < questions.value.length - 1) {
    currentQuestionIndex.value++
  }
}

const handleSubmitExam = async (isTimeout = false) => {
  submitLoading.value = true
  try {
    const data = await submitExam(examId, {
      answers: answers.value,
      isTimeout: isTimeout
    })
    record.value = data
    userAnswers.value = answers.value
    // 提交后重新获取题目，包含正确答案
    const questionData = await getExamQuestions(examId)
    questions.value = questionData
    submitted.value = true
    showSubmitConfirm.value = false
    message.success('试卷提交成功')
  } catch (error) {
    message.error('提交失败，请重试')
  } finally {
    submitLoading.value = false
  }
}

onMounted(async () => {
  await fetchExamInfo()
  if (isViewResult) {
    // 查看成绩模式
    const [questionData, recordData] = await Promise.all([
      getExamQuestions(examId),
      getExamRecord(examId)
    ])
    questions.value = questionData
    record.value = recordData
    if (recordData.answers) {
      userAnswers.value = JSON.parse(recordData.answers)
    }
    submitted.value = true
  } else {
    // 正常考试模式
    await fetchQuestions()
    await startExam(examId)
    startCountdown()
  }
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style lang="scss" scoped>
.take-exam-page {
  padding: $spacing-lg;

  .exam-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: $bg-color-white;
    padding: $spacing-lg;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    margin-bottom: $spacing-lg;

    .exam-info {
      h2 {
        margin: 0 0 $spacing-md 0;
      }

      .exam-meta {
        span {
          margin-right: $spacing-lg;
          color: $text-color-secondary;
        }
      }
    }

    .countdown {
      background: #f6ffed;
      border: 1px solid #b7eb8f;
      padding: $spacing-md;
      border-radius: $border-radius-md;
    }
  }

  .exam-content {
    background: $bg-color-white;
    padding: $spacing-lg;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;

    .question-steps {
      margin-bottom: $spacing-xl;

      :deep(.ant-steps-item-content) {
        width: 100%;
      }

      .question-options {
        margin-top: $spacing-md;
        padding-left: $spacing-xl;
      }
    }

    .question-nav {
      text-align: center;
    }
  }

  .result-card {
    background: $bg-color-white;
    padding: $spacing-xl;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
  }
}
</style>
