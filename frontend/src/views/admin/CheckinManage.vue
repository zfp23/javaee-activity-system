<template>
  <el-card>
    <template #header>
      <div class="header-row">
        <span>签到管理</span>
        <div>
          <el-select v-model="activityId" placeholder="选择活动" clearable style="width: 200px" @change="fetchList">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
          <el-button style="margin-left: 8px" :disabled="!activityId" @click="handleRefresh">刷新签到码</el-button>
          <el-button type="success" style="margin-left: 8px" :disabled="!activityId" @click="handleExport">导出签到记录</el-button>
        </div>
      </div>
    </template>

    <el-alert v-if="signupCode" :title="`当前签到码：${signupCode}`" type="info" :closable="false" style="margin-bottom: 16px" />

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="activityTitle" label="活动标题" min-width="160" />
      <el-table-column prop="username" label="用户名" width="110" />
      <el-table-column prop="nickname" label="昵称" width="110" />
      <el-table-column label="签到时间" width="180">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listActivityCheckin, refreshCode, exportCheckin } from '../../api/checkin'
import { listActivity } from '../../api/activity'

const loading = ref(false)
const list = ref([])
const activities = ref([])
const activityId = ref(null)
const signupCode = ref('')

const fetchList = async () => {
  if (!activityId.value) {
    list.value = []
    return
  }
  loading.value = true
  try {
    const res = await listActivityCheckin(activityId.value)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

const fetchActivities = async () => {
  const res = await listActivity({ pageNum: 1, pageSize: 100 })
  activities.value = res.data.list
}

const handleRefresh = async () => {
  const res = await refreshCode(activityId.value)
  signupCode.value = res.data.signupCode
  ElMessage.success('签到码已刷新')
}

const handleExport = async () => {
  const res = await exportCheckin(activityId.value)
  const blob = new Blob([res.data])
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `签到记录_${activityId.value}.xlsx`
  a.click()
  window.URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(fetchActivities)
</script>

<style scoped>
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
