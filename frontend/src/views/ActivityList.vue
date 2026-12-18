<template>
  <div>
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索活动标题" clearable style="width: 220px" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 活动列表 -->
    <div v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无活动" />
      <el-row :gutter="16">
        <el-col v-for="item in list" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6">
          <el-card class="activity-card" shadow="hover" @click="goDetail(item.id)">
            <div class="cover-wrapper">
              <img v-if="item.cover" :src="item.cover" class="cover" alt="封面" />
              <div v-else class="cover-placeholder">暂无封面</div>
            </div>
            <div class="card-body">
              <div class="activity-title">{{ item.title }}</div>
              <div class="meta">
                <el-tag size="small" type="info">{{ item.categoryName }}</el-tag>
                <el-tag size="small" :type="item.status === 1 ? 'success' : 'danger'">
                  {{ item.status === 1 ? '报名中' : '已下架' }}
                </el-tag>
              </div>
              <div class="meta-line">📍 {{ item.location }}</div>
              <div class="meta-line">🕒 {{ formatTime(item.startTime) }}</div>
              <div class="meta-line">👥 已报 {{ item.signupCount }}/{{ item.capacity }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[8, 12, 16, 20]"
        layout="total, sizes, prev, pager, next"
        @current-change="fetchList"
        @size-change="fetchList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listActivity } from '../api/activity'
import { allCategory } from '../api/category'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const categories = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 8, keyword: '', categoryId: null })

const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined
    }
    const res = await listActivity(params)
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  const res = await allCategory()
  categories.value = res.data
}

const handleSearch = () => {
  query.pageNum = 1
  fetchList()
}

const handleReset = () => {
  query.keyword = ''
  query.categoryId = null
  query.pageNum = 1
  fetchList()
}

const goDetail = (id) => {
  router.push(`/activity/${id}`)
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  fetchList()
  fetchCategories()
})
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}
.activity-card {
  margin-bottom: 16px;
  cursor: pointer;
}
.cover-wrapper {
  height: 140px;
  overflow: hidden;
  border-radius: 6px;
  background: #f0f2f5;
}
.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}
.card-body {
  margin-top: 12px;
}
.activity-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}
.meta-line {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
