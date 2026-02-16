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
            <a-tag :color="getPriorityColor(record.priorityText)">{{ record.priorityText }}</a-tag>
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getTodoList, deleteTodo } from '@/api/todo'

const loading = ref(false)
const searchText = ref('')
const filterStatus = ref('')
const todoList = ref([])

const columns = [
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '优先级', dataIndex: 'priorityText', key: 'priority', width: 100 },
  { title: '截止日期', dataIndex: 'deadlineText', key: 'deadline', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 120 }
]

const statusMap = {
  0: { text: '待处理', status: 'pending' },
  1: { text: '进行中', status: 'processing' },
  2: { text: '已完成', status: 'done' }
}

const priorityMap = {
  0: '低',
  1: '中',
  2: '高'
}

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
      priorityText: priorityMap[item.priority] || '中',
      statusText: statusMap[item.status]?.text || '待处理',
      status: statusMap[item.status]?.status || 'pending',
      deadlineText: item.deadline?.split('T')[0] || ''
    }))
  } catch (error) {
    console.error('获取待办列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showAddModal = () => {
  message.warning('该功能暂未实现')
}

const handleEdit = (record) => {
  message.warning('该功能暂未实现')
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
    
    &:hover {
      color: darken(#ff4d4f, 10%);
    }
  }
}
</style>
