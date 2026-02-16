<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h1 class="page-title">工作台</h1>
      <p class="page-desc">欢迎回来，{{ userInfo.realName }}！今天是 {{ currentDate }}</p>
    </div>

    <!-- 统计卡片 -->
    <a-row :gutter="[16, 16]" class="stat-cards">
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(24, 144, 255, 0.1)">
            <CheckSquareOutlined style="color: #1890ff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todoCount }}</div>
            <div class="stat-label">待办事项</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(82, 196, 26, 0.1)">
            <NotificationOutlined style="color: #52c41a" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.noticeCount }}</div>
            <div class="stat-label">公告通知</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(250, 173, 20, 0.1)">
            <ReadOutlined style="color: #faad14" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.courseCount }}</div>
            <div class="stat-label">课程数量</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: rgba(114, 46, 209, 0.1)">
            <FormOutlined style="color: #722ed1" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.examCount }}</div>
            <div class="stat-label">考试数量</div>
          </div>
        </div>
      </a-col>
    </a-row>

    <!-- 内容区域 -->
    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :lg="16">
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">待办事项</h3>
            <a class="card-more" @click="goToTodo">查看全部</a>
          </div>
          <a-list :data-source="todoList" :loading="loading">
            <template #renderItem="{ item }">
              <a-list-item>
                <a-list-item-meta>
                  <template #avatar>
                    <a-avatar :style="{ background: getPriorityColor(item.priority) }">
                      {{ item.priority }}
                    </a-avatar>
                  </template>
                  <template #title>{{ item.title }}</template>
                  <template #description>
                    <span class="todo-time">
                      <ClockCircleOutlined /> {{ item.deadline }}
                    </span>
                  </template>
                </a-list-item-meta>
                <template #actions>
                  <a-tag :color="getStatusColor(item.status)">{{ item.statusText }}</a-tag>
                </template>
              </a-list-item>
            </template>
          </a-list>
        </div>
      </a-col>

      <a-col :xs="24" :lg="8">
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">最新公告</h3>
            <a class="card-more" @click="goToNotice">查看全部</a>
          </div>
          <a-list :data-source="noticeList" :loading="loading" size="small">
            <template #renderItem="{ item }">
              <a-list-item>
                <a-list-item-meta>
                  <template #title>
                    <a class="notice-title">{{ item.title }}</a>
                  </template>
                  <template #description>{{ item.time }}</template>
                </a-list-item-meta>
              </a-list-item>
            </template>
          </a-list>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import {
  CheckSquareOutlined,
  NotificationOutlined,
  ReadOutlined,
  FormOutlined,
  ClockCircleOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store'
import { getStats } from '@/api/dashboard'
import { getTodoList } from '@/api/todo'
import { getLatestNotices } from '@/api/notice'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const userInfo = computed(() => userStore.userInfo)
const currentDate = computed(() => dayjs().format('YYYY年MM月DD日 dddd'))

const stats = ref({
  todoCount: 0,
  noticeCount: 0,
  courseCount: 0,
  examCount: 0
})
const todoList = ref([])
const noticeList = ref([])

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

const getPriorityColor = (priority) => {
  const colors = { '高': '#ff4d4f', '中': '#faad14', '低': '#52c41a' }
  return colors[priority] || '#1890ff'
}

const getStatusColor = (status) => {
  const colors = { pending: 'orange', processing: 'blue', done: 'green' }
  return colors[status] || 'default'
}

const goToTodo = () => router.push('/oa/todo')
const goToNotice = () => router.push('/oa/notice')

const fetchData = async () => {
  loading.value = true
  try {
    const [statsData, todosData, noticesData] = await Promise.all([
      getStats(),
      getTodoList({ page: 1, size: 4 }),
      getLatestNotices(4)
    ])
    
    stats.value = statsData
    todoList.value = (todosData.records || []).map(item => ({
      ...item,
      priority: priorityMap[item.priority] || '中',
      statusText: statusMap[item.status]?.text || '待处理',
      status: statusMap[item.status]?.status || 'pending',
      deadline: item.deadline?.split('T')[0] || ''
    }))
    noticeList.value = (noticesData || []).map(item => ({
      ...item,
      time: item.createTime?.split('T')[0] || ''
    }))
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  .stat-cards {
    margin-bottom: $spacing-lg;
  }

  .stat-card {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    padding: $spacing-lg;
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    transition: transform $transition-fast, box-shadow $transition-fast;

    &:hover {
      transform: translateY(-2px);
      box-shadow: $box-shadow-lg;
    }

    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: $border-radius-md;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
    }

    .stat-info {
      .stat-value {
        font-size: 28px;
        font-weight: 600;
        color: $text-color-primary;
        line-height: 1.2;
      }

      .stat-label {
        font-size: $font-size-md;
        color: $text-color-secondary;
        margin-top: $spacing-xs;
      }
    }
  }

  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;

    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: $spacing-md;
      padding-bottom: $spacing-md;
      border-bottom: 1px solid $border-color-lighter;

      .card-title {
        font-size: $font-size-lg;
        font-weight: 600;
        color: $text-color-primary;
        margin: 0;
      }

      .card-more {
        font-size: $font-size-sm;
        color: $primary-color;
        cursor: pointer;

        &:hover {
          color: $primary-color-hover;
        }
      }
    }
  }

  .todo-time {
    font-size: $font-size-xs;
    color: $text-color-secondary;
  }

  .notice-title {
    color: $text-color-primary;
    transition: color $transition-fast;

    &:hover {
      color: $primary-color;
    }
  }
}
</style>
