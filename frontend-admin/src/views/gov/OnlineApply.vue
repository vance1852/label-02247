<template>
  <div class="apply-page">
    <div class="page-header">
      <h1 class="page-title">在线申报</h1>
      <p class="page-desc">提交和查询各类申报事项</p>
    </div>

    <a-tabs v-model:activeKey="activeTab">
      <a-tab-pane key="new" tab="新建申报">
        <div class="card">
          <a-form :model="formState" :label-col="{ span: 4 }" :wrapper-col="{ span: 16 }">
            <a-form-item label="申报类型" required>
              <a-select v-model:value="formState.type" placeholder="请选择申报类型">
                <a-select-option value="leave">请假申请</a-select-option>
                <a-select-option value="expense">费用报销</a-select-option>
                <a-select-option value="purchase">采购申请</a-select-option>
                <a-select-option value="travel">出差申请</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="申报标题" required>
              <a-input v-model:value="formState.title" placeholder="请输入申报标题" />
            </a-form-item>
            <a-form-item label="申报说明">
              <a-textarea v-model:value="formState.description" :rows="4" placeholder="请输入详细说明" />
            </a-form-item>
            <a-form-item label="附件">
              <a-upload :file-list="fileList" :before-upload="beforeUpload">
                <a-button><UploadOutlined /> 上传附件</a-button>
              </a-upload>
            </a-form-item>
            <a-form-item :wrapper-col="{ offset: 4 }">
              <a-space>
                <a-button type="primary" :loading="submitting" @click="handleSubmit">提交申报</a-button>
                <a-button @click="handleReset">重置</a-button>
              </a-space>
            </a-form-item>
          </a-form>
        </div>
      </a-tab-pane>

      <a-tab-pane key="list" tab="我的申报">
        <div class="card">
          <a-table :columns="columns" :data-source="applyList" :loading="loading" row-key="id">
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'status'">
                <a-tag :color="getStatusColor(record.status)">{{ record.statusText }}</a-tag>
              </template>
              <template v-if="column.key === 'action'">
                <a @click="viewDetail(record)">查看详情</a>
              </template>
            </template>
          </a-table>
        </div>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import { getApplicationList, createApplication } from '@/api/application'

const activeTab = ref('new')
const loading = ref(false)
const submitting = ref(false)
const fileList = ref([])

const formState = reactive({
  type: undefined,
  title: '',
  description: ''
})

const columns = [
  { title: '申报编号', dataIndex: 'code', key: 'code', width: 140 },
  { title: '申报类型', dataIndex: 'typeName', key: 'typeName', width: 100 },
  { title: '申报标题', dataIndex: 'title', key: 'title' },
  { title: '提交时间', dataIndex: 'submitTime', key: 'submitTime', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 100 }
]

const applyList = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getApplicationList({ page: 1, size: 50 })
    applyList.value = (data.records || []).map(item => ({
      ...item,
      submitTime: item.createTime?.split('T')[0] || ''
    }))
  } catch (error) {
    console.error('获取申报列表失败:', error)
  } finally {
    loading.value = false
  }
}

const getStatusColor = (status) => {
  const colors = { approved: 'green', pending: 'blue', rejected: 'red' }
  return colors[status] || 'default'
}

const beforeUpload = (file) => {
  fileList.value = [...fileList.value, file]
  return false
}

const handleSubmit = async () => {
  if (!formState.type || !formState.title) {
    message.warning('请填写必填项')
    return
  }
  submitting.value = true
  try {
    await createApplication({
      type: formState.type,
      title: formState.title,
      description: formState.description
    })
    message.success('申报提交成功')
    handleReset()
    fetchData()
  } catch (error) {
    message.error('提交失败')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formState.type = undefined
  formState.title = ''
  formState.description = ''
  fileList.value = []
}

const viewDetail = (record) => {
  message.warning('该功能暂未实现')
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.apply-page {
  .card {
    background: $bg-color-white;
    border-radius: $border-radius-md;
    box-shadow: $box-shadow-md;
    padding: $spacing-lg;
  }
}
</style>
