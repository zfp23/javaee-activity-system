<template>
  <el-card>
    <template #header>我的签到</template>
    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="activityTitle" label="活动标题" min-width="180" />
      <el-table-column prop="activityLocation" label="地点" width="160" />
      <el-table-column label="签到时间" width="180">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { myCheckin } from '../api/checkin'

const list = ref([])
const loading = ref(false)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await myCheckin()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(fetchList)
</script>
