<template>
  <el-card>
    <template #header>我的报名</template>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="activityTitle" label="活动标题" min-width="180" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="activityLocation" label="地点" width="140" />
      <el-table-column label="活动时间" width="160">
        <template #default="{ row }">{{ formatTime(row.activityStartTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" type="danger" size="small" @click="handleCancel(row)">取消报名</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { mySignup, cancelSignup } from '../api/signup'

const list = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await mySignup()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm(`确认取消报名「${row.activityTitle}」？`, '提示', { type: 'warning' })
  await cancelSignup(row.id)
  ElMessage.success('已取消报名')
  fetchList()
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}
const statusText = (s) => ({ 0: '待审核', 1: '已通过', 2: '已取消', 3: '已拒绝' }[s] || s)
const statusType = (s) => ({ 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[s] || 'info')

onMounted(fetchList)
</script>
