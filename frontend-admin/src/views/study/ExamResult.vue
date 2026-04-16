<template>
  <div class="exam-result-page">
    <div class="result-header" v-if="result">
      <div class="result-info">
        <h1 class="exam-title">{{ result.examName }}</h1>
        <div class="result-meta">
          <span>总分：{{ result.totalScore }}分</span>
          <span>及格分：{{ result.passScore }}分</span>
        </div>
      </div>
      <div class="score-box" :class="{ passed: result.isPassed, failed: !result.isPassed }">
        <div class="score-label">考试得分</div>
        <div class="score-value">{{ result.score }}</div>
        <div class="score-status">
          <a-tag :color="result.isPassed ? 'green' : 'red'">
            {{ result.isPassed ? '通过' : '未通过' }}
          </a-tag>
        </div>
      </div>
    </div>

    <div class="result-stats" v-if="result">
      <a-row :gutter="16">
        <a-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ result.correctCount }}/{{ result.totalCount }}</div>
            <div class="stat-label">正确题数</div>
          </div>
        </a-col>
        <a-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ result.duration }}分钟</div>
            <div class="stat-label">用时</div>
          </div>
        </a-col>
        <a-col :span="8">
          <div class="stat-item">
            <div class="stat-value">{{ formatTime(result.submitTime) }}</div>
            <div class="stat-label">提交时间</div>
          </div>
        </a-col>
      </a-row>
    </div>

    <div class="question-list" v-loading="loading">
      <div v-for="(item, index) in questions" :key="item.id" class="question-card"
           :class="{ correct: item.isCorrect, incorrect: !item.isCorrect }">
        <div class="question-header">
          <span class="question-number">第{{ index + 1 }}题</span>
          <span class="question-type">{{ getTypeText(item.type) }}</span>
          <span class="question-score">（{{ item.score }}分）</span>
          <span class="question-result">
            <CheckCircleOutlined v-if="item.isCorrect" style="color: #52c41a" />
            <CloseCircleOutlined v-else style="color: #ff4d4f" />
          </span>
        </div>
        <div class="question-content">{{ item.content }}</div>
        
        <div class="answer-section">
          <div class="answer-item">
            <span class="answer-label">您的答案：</span>
            <span class="answer-value" :class="{ wrong: !item.isCorrect }">
              {{ item.userAnswer || '未作答' }}
            </span>
          </div>
          <div class="answer-item" v-if="!item.isCorrect">
            <span class="answer-label correct">正确答案：</span>
            <span class="answer-value correct">{{ item.answer }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="action-bar">
      <a-button @click="goBack">返回考试列表</a-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons-vue'
import { getExamResult } from '@/api/exam'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const result = ref(null)
const questions = ref([])

const getTypeText = (type) => {
  const map = { single: '单选题', multiple: '多选题', judge: '判断题' }
  return map[type] || type
}

const formatTime = (time) => {
  if (!time) return ''
  return time.split('T')[0] + ' ' + time.split('T')[1]?.substring(0, 5)
}

const fetchResult = async () => {
  loading.value = true
  try {
    const data = await getExamResult(route.params.id)
    const record = data.record
    const exam = data.exam
    const questionList = data.questions || []
    
    let correctCount = 0
    questionList.forEach(q => {
      q.isCorrect = q.userAnswer === q.answer
      if (q.isCorrect) correctCount++
    })
    
    result.value = {
      examName: exam.name,
      totalScore: record.totalScore,
      passScore: record.passScore,
      score: record.score,
      isPassed: record.isPassed === 1,
      correctCount,
      totalCount: questionList.length,
      duration: Math.floor(record.duration / 60),
      submitTime: record.submitTime
    }
    questions.value = questionList
  } catch (error) {
    message.error(error.message || '获取考试结果失败')
    router.push('/study/exam')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/study/exam')
}

onMounted(() => {
  fetchResult()
})
</script>

<style lang="scss" scoped>
.exam-result-page {
  max-width: 900px;
  margin: 0 auto;
  padding-bottom: 80px;

  .result-header {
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

    .result-meta {
      color: $text-color-secondary;
      font-size: 14px;
      gap: $spacing-lg;
      display: flex;
    }

    .score-box {
      text-align: center;
      padding: $spacing-md $spacing-lg;
      border-radius: $border-radius-md;
      min-width: 140px;

      &.passed {
        background: #f6ffed;
        border: 1px solid #b7eb8f;
      }

      &.failed {
        background: #fff2f0;
        border: 1px solid #ffccc7;
      }

      .score-label {
        font-size: 12px;
        color: $text-color-secondary;
        margin-bottom: 4px;
      }

      .score-value {
        font-size: 36px;
        font-weight: 600;
        font-family: monospace;
        margin-bottom: 4px;
      }
    }
  }

  .result-stats {
    background: $bg-color-white;
    padding: $spacing-lg;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-sm;
    margin-bottom: $spacing-lg;

    .stat-item {
      text-align: center;
      padding: $spacing-md;

      .stat-value {
        font-size: 20px;
        font-weight: 600;
        color: $text-color-primary;
        margin-bottom: $spacing-xs;
      }

      .stat-label {
        font-size: 12px;
        color: $text-color-secondary;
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
      border-left: 4px solid transparent;

      &.correct {
        border-left-color: #52c41a;
      }

      &.incorrect {
        border-left-color: #ff4d4f;
      }

      .question-header {
        margin-bottom: $spacing-md;
        font-size: 16px;
        display: flex;
        align-items: center;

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
          margin-right: $spacing-sm;
        }

        .question-result {
          margin-left: auto;
        }
      }

      .question-content {
        font-size: 15px;
        line-height: 1.8;
        margin-bottom: $spacing-md;
      }

      .answer-section {
        padding-top: $spacing-md;
        border-top: 1px dashed $border-color;

        .answer-item {
          display: flex;
          align-items: center;
          margin-bottom: $spacing-sm;

          &:last-child {
            margin-bottom: 0;
          }

          .answer-label {
            font-size: 14px;
            color: $text-color-secondary;
            min-width: 80px;

            &.correct {
              color: #52c41a;
            }
          }

          .answer-value {
            font-size: 14px;
            font-weight: 500;

            &.wrong {
              color: #ff4d4f;
              text-decoration: line-through;
            }

            &.correct {
              color: #52c41a;
            }
          }
        }
      }
    }
  }

  .action-bar {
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
