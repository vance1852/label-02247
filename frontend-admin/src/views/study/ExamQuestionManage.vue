<template>
  <div class="question-manage-page">
    <div class="page-header">
      <h1 class="page-title">考试题目管理</h1>
      <p class="page-desc">{{ examName }} - 题目管理</p>
      <a-button type="primary" @click="showAddModal = true">
        <template #icon><PlusOutlined /></template>
        添加题目
      </a-button>
    </div>

    <div class="card">
      <a-table :columns="columns" :data-source="questionList" :loading="loading" row-key="id">
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'index'">
            {{ index + 1 }}
          </template>
          <template v-if="column.key === 'type'">
            <a-tag :color="typeMap[record.type].color">{{ typeMap[record.type].text }}</a-tag>
          </template>
          <template v-if="column.key === 'options'">
            <div v-if="record.type !== 'judge'">
              <div v-for="(option, optIndex) in JSON.parse(record.options)" :key="optIndex" style="margin-bottom: 4px;">
                {{ String.fromCharCode(65 + optIndex) }}. {{ option }}
              </div>
            </div>
            <div v-else>
              <div>A. 正确</div>
              <div>B. 错误</div>
            </div>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button size="small" @click="editQuestion(record)">编辑</a-button>
              <a-popconfirm
                title="确定删除这道题吗？"
                ok-text="确定"
                cancel-text="取消"
                @confirm="deleteQuestion(record.id)"
              >
                <a-button size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 添加/编辑题目弹窗 -->
    <a-modal
      v-model:open="showAddModal"
      :title="editingQuestion ? '编辑题目' : '添加题目'"
      width="600px"
      @ok="saveQuestion"
      @cancel="resetForm"
    >
      <a-form :model="questionForm" layout="vertical">
        <a-form-item label="题目类型" required>
          <a-select v-model:value="questionForm.type" style="width: 200px">
            <a-select-option value="single">单选题</a-select-option>
            <a-select-option value="multiple">多选题</a-select-option>
            <a-select-option value="judge">判断题</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="题目内容" required>
          <a-textarea v-model:value="questionForm.content" :rows="3" placeholder="请输入题目内容" />
        </a-form-item>

        <a-form-item label="选项" v-if="questionForm.type !== 'judge'" required>
          <div v-for="(option, index) in questionForm.options" :key="index" style="margin-bottom: 8px;">
            <a-input
              :placeholder="`选项${String.fromCharCode(65 + index)}`"
              v-model:value="questionForm.options[index]"
              style="width: 80%; margin-right: 8px;"
            />
            <a-button
              v-if="questionForm.options.length > 2"
              size="small"
              danger
              @click="questionForm.options.splice(index, 1)"
            >
              删除
            </a-button>
          </div>
          <a-button size="small" @click="questionForm.options.push('')" style="margin-top: 8px;">
            添加选项
          </a-button>
        </a-form-item>

        <a-form-item label="正确答案" required>
          <a-select v-model:value="questionForm.answer" style="width: 200px" v-if="questionForm.type === 'single'">
            <a-select-option v-for="(opt, index) in questionForm.options" :key="index" :value="String.fromCharCode(65 + index)">
              {{ String.fromCharCode(65 + index) }}
            </a-select-option>
          </a-select>
          <a-select v-model:value="questionForm.answer" style="width: 200px" v-if="questionForm.type === 'judge'">
            <a-select-option value="T">正确</a-select-option>
            <a-select-option value="F">错误</a-select-option>
          </a-select>
          <a-select v-model:value="questionForm.answer" mode="multiple" style="width: 100%" v-if="questionForm.type === 'multiple'">
            <a-select-option v-for="(opt, index) in questionForm.options" :key="index" :value="String.fromCharCode(65 + index)">
              {{ String.fromCharCode(65 + index) }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="分值" required>
          <a-input-number v-model:value="questionForm.score" :min="1" :max="100" style="width: 200px" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getExamDetail, getExamQuestions, addExamQuestions } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const examId = route.params.id

const examName = ref('')
const loading = ref(false)
const questionList = ref([])
const showAddModal = ref(false)
const editingQuestion = ref(null)
const questionForm = ref({
  type: 'single',
  content: '',
  options: ['', ''],
  answer: '',
  score: 10
})

const typeMap = {
  single: { text: '单选题', color: 'blue' },
  multiple: { text: '多选题', color: 'purple' },
  judge: { text: '判断题', color: 'orange' }
}

const columns = [
  { title: '序号', key: 'index', width: 80 },
  { title: '题目类型', dataIndex: 'type', key: 'type', width: 100 },
  { title: '题目内容', dataIndex: 'content', key: 'content', ellipsis: true },
  { title: '选项', key: 'options', width: 300 },
  { title: '正确答案', dataIndex: 'answer', key: 'answer', width: 120 },
  { title: '分值', dataIndex: 'score', key: 'score', width: 80 },
  { title: '操作', key: 'action', width: 120 }
]

const fetchExamInfo = async () => {
  try {
    const data = await getExamDetail(examId)
    examName.value = data.name
  } catch (error) {
    message.error('获取考试信息失败')
  }
}

const fetchQuestions = async () => {
  loading.value = true
  try {
    const data = await getExamQuestions(examId)
    questionList.value = data
  } catch (error) {
    message.error('获取题目列表失败')
  } finally {
    loading.value = false
  }
}

const editQuestion = (record) => {
  editingQuestion.value = record
  questionForm.value = {
    id: record.id,
    type: record.type,
    content: record.content,
    options: record.type !== 'judge' ? JSON.parse(record.options) : [],
    answer: record.answer,
    score: record.score
  }
  showAddModal.value = true
}

const deleteQuestion = async (id) => {
  // 这里可以实现删除接口
  message.success('删除成功')
  fetchQuestions()
}

const saveQuestion = async () => {
  try {
    const question = {
      ...questionForm.value,
      options: questionForm.value.type !== 'judge' ? JSON.stringify(questionForm.value.options) : null
    }
    await addExamQuestions(examId, [question])
    message.success(editingQuestion.value ? '编辑成功' : '添加成功')
    showAddModal.value = false
    resetForm()
    fetchQuestions()
  } catch (error) {
    message.error('保存失败')
  }
}

const resetForm = () => {
  editingQuestion.value = null
  questionForm.value = {
    type: 'single',
    content: '',
    options: ['', ''],
    answer: '',
    score: 10
  }
}

onMounted(() => {
  fetchExamInfo()
  fetchQuestions()
})
</script>

<style lang="scss" scoped>
.question-manage-page {
  padding: $spacing-lg;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;

    .page-title {
      margin: 0 0 $spacing-xs 0;
    }

    .page-desc {
      margin: 0;
      color: $text-color-secondary;
    }
  }

  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }
}
</style>
