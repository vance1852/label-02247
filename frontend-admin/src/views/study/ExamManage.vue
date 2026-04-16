<template>
  <div class="exam-manage-page">
    <div class="page-header">
      <h1>考试管理</h1>
    </div>

    <a-card title="选择考试" style="margin-bottom: 16px">
      <a-select
        v-model:value="selectedExamId"
        placeholder="请选择要管理的考试"
        style="width: 100%; max-width: 400px"
        @change="onExamChange"
      >
        <a-select-option v-for="exam in examList" :key="exam.id" :value="exam.id">
          {{ exam.name }}
        </a-select-option>
      </a-select>
    </a-card>

    <a-card v-if="selectedExamId" title="题目列表">
      <template #extra>
        <a-button type="primary" @click="showAddModal">
          <plus-outlined /> 添加题目
        </a-button>
      </template>

      <a-table :columns="columns" :data-source="questions" :loading="loading" row-key="id">
        <template #bodyCell="{ column, record, index }">
          <template v-if="column.key === 'index'">
            {{ index + 1 }}
          </template>
          <template v-else-if="column.key === 'type'">
            <a-tag :color="getTypeColor(record.type)">
              {{ getTypeText(record.type) }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'content'">
            <div class="content-cell">{{ record.content }}</div>
          </template>
          <template v-else-if="column.key === 'options'">
            <div v-if="record.options" class="options-cell">
              <div v-for="opt in parseOptions(record.options)" :key="opt.key" class="option-item">
                {{ opt.key }}. {{ opt.value }}
              </div>
            </div>
          </template>
          <template v-else-if="column.key === 'answer'">
            <span class="answer-text">{{ record.answer }}</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="editQuestion(record)">编辑</a-button>
              <a-popconfirm title="确定要删除这道题吗？" @confirm="deleteQuestion(record.id)">
                <a-button type="link" size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑题目' : '添加题目'"
      width="700px"
      @ok="handleSubmit"
      @cancel="resetForm"
    >
      <a-form :model="form" layout="vertical">
        <a-form-item label="题目类型" required>
          <a-select v-model:value="form.type" @change="onTypeChange">
            <a-select-option value="single">单选题</a-select-option>
            <a-select-option value="multiple">多选题</a-select-option>
            <a-select-option value="judge">判断题</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="题目内容" required>
          <a-textarea v-model:value="form.content" :rows="3" placeholder="请输入题目内容" />
        </a-form-item>

        <a-form-item v-if="form.type !== 'judge'" label="题目选项" required>
          <div class="options-editor">
            <div v-for="(opt, index) in options" :key="index" class="option-editor-row">
              <span class="option-key">{{ String.fromCharCode(65 + index) }}.</span>
              <a-input v-model:value="opt.value" placeholder="请输入选项内容" style="flex: 1" />
              <a-button v-if="options.length > 2" type="text" danger @click="removeOption(index)">
                <minus-outlined />
              </a-button>
            </div>
            <a-button v-if="options.length < 6" type="dashed" block @click="addOption">
              <plus-outlined /> 添加选项
            </a-button>
          </div>
        </a-form-item>

        <a-form-item label="正确答案" required>
          <template v-if="form.type === 'single'">
            <a-radio-group v-model:value="form.answer">
              <a-radio v-for="(opt, index) in options" :key="index" :value="String.fromCharCode(65 + index)">
                {{ String.fromCharCode(65 + index) }}
              </a-radio>
            </a-radio-group>
          </template>
          <template v-else-if="form.type === 'multiple'">
            <a-checkbox-group v-model:value="multipleAnswer">
              <a-checkbox v-for="(opt, index) in options" :key="index" :value="String.fromCharCode(65 + index)">
                {{ String.fromCharCode(65 + index) }}
              </a-checkbox>
            </a-checkbox-group>
          </template>
          <template v-else-if="form.type === 'judge'">
            <a-radio-group v-model:value="form.answer">
              <a-radio value="true">正确</a-radio>
              <a-radio value="false">错误</a-radio>
            </a-radio-group>
          </template>
        </a-form-item>

        <a-form-item label="分值" required>
          <a-input-number v-model:value="form.score" :min="1" :max="100" style="width: 120px" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined, MinusOutlined } from '@ant-design/icons-vue'
import { getExamList, getExamDetail, getAllExamQuestions, addExamQuestion, updateExamQuestion, deleteExamQuestion } from '@/api/exam'

const loading = ref(false)
const examList = ref([])
const selectedExamId = ref(null)
const questions = ref([])
const modalVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const multipleAnswer = ref([])

const form = ref({
  type: 'single',
  content: '',
  options: '',
  answer: '',
  score: 10
})

const options = ref([
  { key: 'A', value: '' },
  { key: 'B', value: '' },
  { key: 'C', value: '' },
  { key: 'D', value: '' }
])

const columns = [
  { title: '序号', key: 'index', width: 60 },
  { title: '类型', key: 'type', width: 100 },
  { title: '题目内容', key: 'content' },
  { title: '选项', key: 'options', width: 250 },
  { title: '正确答案', key: 'answer', width: 100 },
  { title: '分值', key: 'score', width: 80 },
  { title: '操作', key: 'action', width: 120, fixed: 'right' }
]

const getTypeText = (type) => {
  const map = { single: '单选题', multiple: '多选题', judge: '判断题' }
  return map[type] || type
}

const getTypeColor = (type) => {
  const map = { single: 'blue', multiple: 'purple', judge: 'green' }
  return map[type] || 'default'
}

const parseOptions = (optionsStr) => {
  try {
    return JSON.parse(optionsStr)
  } catch {
    return []
  }
}

const fetchExamList = async () => {
  try {
    const data = await getExamList()
    examList.value = data
  } catch (error) {
    message.error('获取考试列表失败')
  }
}

const onExamChange = async () => {
  if (selectedExamId.value) {
    await fetchQuestions()
  }
}

const fetchQuestions = async () => {
  loading.value = true
  try {
    const data = await getAllExamQuestions(selectedExamId.value)
    questions.value = data
  } catch (error) {
    message.error('获取题目失败')
  } finally {
    loading.value = false
  }
}

const showAddModal = () => {
  isEdit.value = false
  editingId.value = null
  resetForm()
  modalVisible.value = true
}

const editQuestion = (record) => {
  isEdit.value = true
  editingId.value = record.id
  form.value = {
    type: record.type,
    content: record.content,
    options: record.options,
    answer: record.answer,
    score: record.score
  }
  
  if (record.type !== 'judge' && record.options) {
    options.value = parseOptions(record.options)
  }
  
  if (record.type === 'multiple') {
    multipleAnswer.value = record.answer.split(',')
  }
  
  modalVisible.value = true
}

const onTypeChange = () => {
  form.value.answer = ''
  multipleAnswer.value = []
  if (form.value.type === 'judge') {
    options.value = []
  } else {
    options.value = [
      { key: 'A', value: '' },
      { key: 'B', value: '' },
      { key: 'C', value: '' },
      { key: 'D', value: '' }
    ]
  }
}

const addOption = () => {
  const nextKey = String.fromCharCode(65 + options.value.length)
  options.value.push({ key: nextKey, value: '' })
}

const removeOption = (index) => {
  options.value.splice(index, 1)
  options.value.forEach((opt, i) => {
    opt.key = String.fromCharCode(65 + i)
  })
}

const resetForm = () => {
  form.value = {
    type: 'single',
    content: '',
    options: '',
    answer: '',
    score: 10
  }
  options.value = [
    { key: 'A', value: '' },
    { key: 'B', value: '' },
    { key: 'C', value: '' },
    { key: 'D', value: '' }
  ]
  multipleAnswer.value = []
}

const handleSubmit = async () => {
  if (!form.value.content) {
    message.error('请输入题目内容')
    return
  }
  if (form.value.type !== 'judge') {
    const emptyOption = options.value.find(opt => !opt.value.trim())
    if (emptyOption) {
      message.error('请填写所有选项内容')
      return
    }
  }
  if (!form.value.answer && (form.value.type === 'single' || form.value.type === 'judge')) {
    message.error('请选择正确答案')
    return
  }
  if (form.value.type === 'multiple' && multipleAnswer.value.length === 0) {
    message.error('请选择正确答案')
    return
  }
  
  try {
    const data = {
      examId: selectedExamId.value,
      type: form.value.type,
      content: form.value.content,
      answer: form.value.type === 'multiple' ? multipleAnswer.value.join(',') : form.value.answer,
      score: form.value.score
    }
    
    if (form.value.type !== 'judge') {
      data.options = JSON.stringify(options.value)
    } else {
      data.options = JSON.stringify([
        { key: 'A', value: '正确' },
        { key: 'B', value: '错误' }
      ])
    }
    
    if (isEdit.value) {
      await updateExamQuestion(editingId.value, data)
      message.success('更新成功')
    } else {
      await addExamQuestion(data)
      message.success('添加成功')
    }
    
    modalVisible.value = false
    resetForm()
    await fetchQuestions()
  } catch (error) {
    message.error(error.message || '操作失败')
  }
}

const deleteQuestion = async (id) => {
  try {
    await deleteExamQuestion(id)
    message.success('删除成功')
    await fetchQuestions()
  } catch (error) {
    message.error('删除失败')
  }
}

onMounted(() => {
  fetchExamList()
})
</script>

<style lang="scss" scoped>
.exam-manage-page {
  padding: 24px;
  
  .page-header {
    margin-bottom: 16px;
    
    h1 {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
    }
  }
  
  .content-cell {
    max-width: 300px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .options-cell {
    font-size: 12px;
    color: $text-color-secondary;
    
    .option-item {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      line-height: 1.8;
    }
  }
  
  .answer-text {
    font-weight: 600;
    color: $primary-color;
  }
  
  .options-editor {
    .option-editor-row {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      
      .option-key {
        font-weight: 500;
        width: 24px;
      }
    }
  }
}
</style>
