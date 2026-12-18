<template>
  <el-card>
    <template #header>
      <div class="header-row">
        <span>报名管理</span>
        <div>
          <el-select v-model="activityId" placeholder="选择活动" clearable style="width: 200px" @change="fetchList">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
          <el-button type="success" style="margin-left: 8px" :disabled="!activityId" @click="handleExport">导出报名名单</el-button>
        </div>
      </div>
    </template>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityTitle" label="活动标题" min-width="160" />
      <el-table-column prop="username" label="用户名" width="110" />
      <el-table-column prop="nickname" label="昵称" width="110" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchList"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listSignup, reviewSignup } from '../../api/signup'
import { listActivity } from '../../api/activity'
import { exportSignup } from '../../api/checkin'

const loading = ref(false)
const list = ref([])
const activities = ref([])
const activityId = ref(null)
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listSignup({ pageNum: query.pageNum, pageSize: query.pageSize, activityId: activityId.value || undefined })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchActivities = async () => {
  const res = await listActivity({ pageNum: 1, pageSize: 100 })
  activities.value = res.data.list
}

const handleReject = async (row) => {
  await ElMessageBox.confirm(`确认拒绝「${row.nickname}」的报名？`, '提示', { type: 'warning' })
  await reviewSignup(row.id, 3)
  ElMessage.success('已拒绝')
  fetchList()
}

const handleExport = async () => {
  const res = await exportSignup(activityId.value)
  const blob = new Blob([res.data])
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `报名名单_${activityId.value}.xlsx`
  a.click()
  window.URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}
const statusText = (s) => ({ 0: '待审核', 1: '已通过', 2: '已取消', 3: '已拒绝' }[s] || s)
const statusType = (s) => ({ 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[s] || 'info')

onMounted(() => {
  fetchList()
  fetchActivities()
})
</script>

<style scoped>
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
