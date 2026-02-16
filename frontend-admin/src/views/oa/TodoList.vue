<template>
  <div class="todo-page">
    <div class="page-header">
      <h1 class="page-title">待办事项</h1>
      <p class="page-desc">管理您的工作任务和待办事项</p>
    </div>

    <div class="card">
      <div class="card-toolbar">
        <a-space>
          <a-input-search v-model:value="searchText" placeholder="搜索待办事项" style="width: 240px" />
          <a-select v-model:value="filterStatus" style="width: 120px" placeholder="状态筛选">
            <a-select-option value="">全部</a-select-option>
            <a-select-option value="pending">待处理</a-select-option>
            <a-select-option value="processing">进行中</a-select-option>
            <a-select-option value="done">已完成</a-select-option>
          </a-select>
        </a-space>
        <a-button type="primary" @click="showAddModal">
          <PlusOutlined /> 新建待办
        </a-button>
      </div>

      <a-table :columns="columns" :data-source="filteredList" :loading="loading" row-key="id">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'priority'">
            <a-tag :color="getPriorityColor(record.priority)">{{ record.priority }}</a-tag>
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">{{ record.statusText }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a @click="handleEdit(record)">编辑</a>
              <a-popconfirm title="确定删除此待办？" @confirm="handleDelete(record.id)">
                <a class="danger-link">删除</a>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑待办' : '新建待办'"
      @ok="handleSubmit"
      @cancel="handleCancel"
    >
      <a-form :model="formData" :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }">
        <a-form-item label="标题" required>
          <a-input v-model:value="formData.title" placeholder="请输入待办标题" />
        </a-form-item>
        <a-form-item label="内容">
          <a-textarea v-model:value="formData.content" placeholder="请输入待办内容" :rows="3" />
        </a-form-item>
        <a-form-item label="优先级">
          <a-select v-model:value="formData.priority" placeholder="请选择优先级">
            <a-select-option value="低">低</a-select-option>
            <a-select-option value="中">中</a-select-option>
            <a-select-option value="高">高</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="截止日期">
          <a-date-picker v-model:value="formData.deadline" style="width: 100%" />
        </a-form-item>
        <a-form-item v-if="isEdit" label="状态">
          <a-select v-model:value="formData.status" placeholder="请选择状态">
            <a-select-option value="pending">待处理</a-select-option>
            <a-select-option value="processing">进行中</a-select-option>
            <a-select-option value="done">已完成</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import { getTodoList, createTodo, updateTodo, deleteTodo } from '@/api/todo'

const loading = ref(false)
const searchText = ref('')
const filterStatus = ref('')
const todoList = ref([])
const modalVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formData = ref({
  title: '',
  content: '',
  priority: '中',
  deadline: null,
  status: 'pending'
})

const columns = [
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '优先级', dataIndex: 'priority', key: 'priority', width: 100 },
  { title: '截止日期', dataIndex: 'deadline', key: 'deadline', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 120 }
]

const filteredList = computed(() => {
  return todoList.value.filter(item => {
    const matchSearch = !searchText.value || item.title.includes(searchText.value)
    const matchStatus = !filterStatus.value || item.status === filterStatus.value
    return matchSearch && matchStatus
  })
})

const getPriorityColor = (priority) => {
  const colors = { '高': 'red', '中': 'orange', '低': 'green' }
  return colors[priority] || 'default'
}

const getStatusColor = (status) => {
  const colors = { pending: 'orange', processing: 'blue', done: 'green' }
  return colors[status] || 'default'
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getTodoList({ page: 1, size: 100 })
    todoList.value = (data.records || []).map(item => ({
      ...item,
      statusText: { pending: '待处理', processing: '进行中', done: '已完成' }[item.status] || '待处理'
    }))
  } catch (error) {
    console.error('获取待办列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showAddModal = () => {
  isEdit.value = false
  editingId.value = null
  formData.value = { title: '', content: '', priority: '中', deadline: null, status: 'pending' }
  modalVisible.value = true
}

const handleEdit = (record) => {
  isEdit.value = true
  editingId.value = record.id
  formData.value = {
    title: record.title,
    content: record.content || '',
    priority: record.priority,
    deadline: record.deadline ? dayjs(record.deadline) : null,
    status: record.status
  }
  modalVisible.value = true
}

const handleSubmit = async () => {
  if (!formData.value.title) {
    message.warning('请输入待办标题')
    return
  }
  try {
    const submitData = {
      title: formData.value.title,
      content: formData.value.content,
      priority: formData.value.priority,
      deadline: formData.value.deadline ? formData.value.deadline.format('YYYY-MM-DD') : null,
      status: formData.value.status
    }
    if (isEdit.value) {
      await updateTodo(editingId.value, submitData)
      message.success('更新成功')
    } else {
      await createTodo(submitData)
      message.success('创建成功')
    }
    modalVisible.value = false
    fetchData()
  } catch (error) {
    message.error(isEdit.value ? '更新失败' : '创建失败')
  }
}

const handleCancel = () => {
  modalVisible.value = false
}

const handleDelete = async (id) => {
  try {
    await deleteTodo(id)
    message.success('删除成功')
    fetchData()
  } catch (error) {
    message.error('删除失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.todo-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }
  .card-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
  }
  .danger-link {
    color: $error-color;
    &:hover { color: darken(#ff4d4f, 10%); }
  }
}
</style>
