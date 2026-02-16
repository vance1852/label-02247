<template>
  <div class="policy-page">
    <div class="page-header">
      <h1 class="page-title">政策法规</h1>
      <p class="page-desc">查阅最新政策法规文件</p>
    </div>

    <div class="card">
      <a-input-search v-model:value="searchText" placeholder="搜索政策法规" style="width: 300px; margin-bottom: 16px" />
      
      <a-list :data-source="filteredList" :loading="loading" item-layout="horizontal">
        <template #renderItem="{ item }">
          <a-list-item>
            <a-list-item-meta>
              <template #avatar>
                <a-avatar style="background: #1890ff">
                  <FileTextOutlined />
                </a-avatar>
              </template>
              <template #title>
                <a @click="viewPolicy(item)">{{ item.title }}</a>
              </template>
              <template #description>
                <span>发布单位：{{ item.department }} | 发布日期：{{ item.date }}</span>
              </template>
            </a-list-item-meta>
            <template #actions>
              <a @click="downloadPolicy(item)"><DownloadOutlined /> 下载</a>
            </template>
          </a-list-item>
        </template>
      </a-list>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { FileTextOutlined, DownloadOutlined } from '@ant-design/icons-vue'
import { getPolicyList } from '@/api/policy'

const loading = ref(false)
const searchText = ref('')
const policyList = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getPolicyList({ page: 1, size: 50 })
    policyList.value = (data.records || []).map(item => ({
      ...item,
      date: item.publishDate || ''
    }))
  } catch (error) {
    console.error('获取政策列表失败:', error)
  } finally {
    loading.value = false
  }
}

const filteredList = computed(() => {
  if (!searchText.value) return policyList.value
  return policyList.value.filter(item => item.title.includes(searchText.value))
})

const viewPolicy = (item) => {
  message.warning('该功能暂未实现')
}

const downloadPolicy = (item) => {
  message.warning('该功能暂未实现')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.policy-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }
}
</style>
