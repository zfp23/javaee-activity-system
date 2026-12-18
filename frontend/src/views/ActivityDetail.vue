<template>
  <div v-loading="loading">
    <el-card v-if="activity">
      <div v-if="activity.cover" class="detail-cover">
        <img :src="activity.cover" alt="活动封面" class="cover-img" />
      </div>
      <div class="detail-header">
        <h2>{{ activity.title }}</h2>
        <div class="tags">
          <el-tag type="info">{{ activity.categoryName }}</el-tag>
          <el-tag :type="activity.status === 1 ? 'success' : 'danger'">
            {{ activity.status === 1 ? '报名中' : '已下架' }}
          </el-tag>
        </div>
      </div>

      <el-descriptions :column="2" border class="detail-desc">
        <el-descriptions-item label="活动地点">{{ activity.location }}</el-descriptions-item>
        <el-descriptions-item label="发布人">{{ activity.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatTime(activity.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatTime(activity.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="报名截止">{{ formatTime(activity.signupDeadline) }}</el-descriptions-item>
        <el-descriptions-item label="报名人数">{{ activity.signupCount }}/{{ activity.capacity }}</el-descriptions-item>
      </el-descriptions>

      <div class="section">
        <h3>活动详情</h3>
        <p class="desc">{{ activity.description || '暂无描述' }}</p>
      </div>

      <div class="section">
        <h3>活动附件</h3>
        <el-empty v-if="attachments.length === 0" description="暂无附件" :image-size="60" />
        <div v-else class="attachment-list">
          <div v-for="a in attachments" :key="a.id" class="attachment-item">
            <span>{{ a.name }}</span>
            <el-button size="small" type="primary" link @click="downloadAttachment(a)">下载</el-button>
          </div>
        </div>
      </div>

      <!-- 操作区 -->
      <div class="actions">
        <template v-if="!userStore.isAdmin">
          <el-button v-if="!mySignupRecord" type="primary" size="large" :disabled="activity.status !== 1" @click="handleSignup">
            立即报名
          </el-button>
          <el-button v-else-if="mySignupRecord.status === 1" type="warning" size="large" @click="handleCancelSignup">
            取消报名
          </el-button>
          <el-tag v-else type="info" size="large">报名状态：{{ statusText(mySignupRecord.status) }}</el-tag>

          <!-- 签到 -->
          <template v-if="mySignupRecord && mySignupRecord.status === 1">
            <el-input v-model="checkinCode" placeholder="输入签到码" style="width: 160px; margin-left: 12px" />
            <el-button type="success" size="large" @click="handleCheckin">签到</el-button>
          </template>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActivity } from '../api/activity'
import { signup, cancelSignup, mySignup } from '../api/signup'
import { checkin } from '../api/checkin'
import { listAttachments } from '../api/checkin'
import { useUserStore } from '../store/user'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const activity = ref(null)
const attachments = ref([])
const mySignupRecord = ref(null)
const checkinCode = ref('')

const activityId = route.params.id

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getActivity(activityId)
    activity.value = res.data
  } finally {
    loading.value = false
  }
}

const fetchAttachments = async () => {
  const res = await listAttachments(activityId)
  attachments.value = res.data
}

const fetchMySignup = async () => {
  if (userStore.isAdmin) return
  const res = await mySignup()
  const list = res.data || []
  mySignupRecord.value = list.find((s) => s.activityId === Number(activityId)) || null
}

const handleSignup = async () => {
  await signup(activityId)
  ElMessage.success('报名成功')
  await Promise.all([fetchDetail(), fetchMySignup()])
}

const handleCancelSignup = async () => {
  await cancelSignup(mySignupRecord.value.id)
  ElMessage.success('已取消报名')
  await Promise.all([fetchDetail(), fetchMySignup()])
}

const handleCheckin = async () => {
  if (!checkinCode.value) {
    ElMessage.warning('请输入签到码')
    return
  }
  await checkin(activityId, checkinCode.value)
  ElMessage.success('签到成功')
  checkinCode.value = ''
}

const downloadAttachment = (a) => {
  window.open(a.url, '_blank')
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const statusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已取消', 3: '已拒绝' }
  return map[status] || status
}

onMounted(() => {
  fetchDetail()
  fetchAttachments()
  fetchMySignup()
})
</script>

<style scoped>
.detail-cover {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}
.cover-img {
  width: 100%;
  max-height: 320px;
  object-fit: cover;
  display: block;
}
.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.tags {
  display: flex;
  gap: 6px;
}
.detail-desc {
  margin-bottom: 16px;
}
.section {
  margin: 20px 0;
}
.section h3 {
  margin-bottom: 12px;
  color: #303133;
}
.desc {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.attachment-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}
.actions {
  margin-top: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
