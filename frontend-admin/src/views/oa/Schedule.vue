<template>
  <div class="schedule-page">
    <div class="page-header">
      <h1 class="page-title">日程管理</h1>
      <p class="page-desc">管理您的日程安排和会议</p>
    </div>

    <div class="card">
      <a-calendar v-model:value="selectedDate" @select="onDateSelect">
        <template #dateCellRender="{ current }">
          <ul class="events" v-if="getDateEvents(current).length">
            <li v-for="event in getDateEvents(current)" :key="event.id" :class="event.type">
              {{ event.title }}
            </li>
          </ul>
        </template>
      </a-calendar>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { getScheduleByMonth } from '@/api/schedule'

const selectedDate = ref(dayjs())
const events = ref([])

const fetchSchedules = async (date) => {
  try {
    const data = await getScheduleByMonth(date.year(), date.month() + 1)
    events.value = (data || []).map(item => ({
      ...item,
      date: item.scheduleDate
    }))
  } catch (error) {
    console.error('获取日程失败:', error)
  }
}

const getDateEvents = (date) => {
  const dateStr = date.format('YYYY-MM-DD')
  return events.value.filter(e => e.date === dateStr)
}

const onDateSelect = (date) => {
  const dateEvents = getDateEvents(date)
  if (dateEvents.length) {
    message.info(`${date.format('MM月DD日')} 有 ${dateEvents.length} 个日程`)
  }
}

watch(selectedDate, (newDate) => {
  fetchSchedules(newDate)
}, { immediate: true })
</script>

<style lang="scss" scoped>
.schedule-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }

  .events {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      font-size: 10px;
      padding: 2px 4px;
      margin-bottom: 2px;
      border-radius: 2px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;

      &.meeting {
        background: rgba($primary-color, 0.1);
        color: $primary-color;
      }

      &.review {
        background: rgba($warning-color, 0.1);
        color: $warning-color;
      }

      &.training {
        background: rgba($success-color, 0.1);
        color: $success-color;
      }
    }
  }
}
</style>
