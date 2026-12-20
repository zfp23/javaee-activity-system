<template>
  <el-card>
    <template #header>
      <div class="header-row">
        <span>活动管理</span>
        <el-button type="primary" @click="openAdd">发布活动</el-button>
      </div>
    </template>

    <el-table :data="list" v-loading="loading" border @sort-change="handleSortChange">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="160" sortable="custom" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="location" label="地点" width="130" />
      <el-table-column prop="startTime" label="开始时间" width="150" sortable="custom">
        <template #default="{ row }">{{ (row.startTime || '').replace('T', ' ').slice(0, 16) }}</template>
      </el-table-column>
      <el-table-column prop="signupCount" label="报名" width="100" sortable="custom">
        <template #default="{ row }">{{ row.signupCount }}/{{ row.capacity }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑活动' : '发布活动'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="报名截止" prop="signupDeadline">
          <el-date-picker v-model="form.signupDeadline" type="datetime" style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="人数上限" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="10000" />
        </el-form-item>
        <el-form-item label="封面">
          <el-upload :show-file-list="false" :before-upload="handleCoverUpload" accept="image/*">
            <el-button size="small">上传封面</el-button>
          </el-upload>
          <img v-if="form.cover" :src="form.cover" class="cover-preview" />
        </el-form-item>
        <el-form-item label="详情描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item v-if="form.id" label="活动附件">
          <div class="attach-box">
            <el-upload
              v-model:file-list="attachFiles"
              multiple
              :auto-upload="false"
            >
              <el-button size="small">选择文件（可多选）</el-button>
              <template #tip>
                <div class="el-upload__tip">可同时选择多个附件，单个文件不超过 10MB</div>
              </template>
            </el-upload>
            <el-button
              size="small"
              type="primary"
              :disabled="attachFiles.length === 0"
              :loading="attaching"
              @click="handleUploadAttachments"
            >
              上传所选（{{ attachFiles.length }}）
            </el-button>
            <div v-if="attachments.length" class="attach-list">
              <div v-for="a in attachments" :key="a.id" class="attach-item">
                <span class="attach-name">{{ a.name }}</span>
                <el-button size="small" type="danger" link @click="handleDeleteAttachment(a)">删除</el-button>
              </div>
            </div>
            <div v-else class="attach-empty">暂无附件</div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listActivity, addActivity, updateActivity, deleteActivity, changeActivityStatus } from '../../api/activity'
import { allCategory } from '../../api/category'
import { uploadCover, uploadAttachments, listAttachments, deleteAttachment } from '../../api/checkin'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const categories = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, orderBy: '', orderDir: '' })
const dialogVisible = ref(false)
const attachFiles = ref([])
const attachments = ref([])
const attaching = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', categoryId: null, location: '', startTime: '', endTime: '', signupDeadline: '', capacity: 100, cover: '', description: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  signupDeadline: [{ required: true, message: '请选择报名截止时间', trigger: 'change' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listActivity({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      orderBy: query.orderBy || undefined,
      orderDir: query.orderDir || undefined
    })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

// 表格列排序：升序/降序切换后重新请求后端排序
const handleSortChange = ({ prop, order }) => {
  if (order === 'ascending') {
    query.orderBy = prop
    query.orderDir = 'asc'
  } else if (order === 'descending') {
    query.orderBy = prop
    query.orderDir = 'desc'
  } else {
    query.orderBy = ''
    query.orderDir = ''
  }
  query.pageNum = 1
  fetchList()
}

const loadAttachments = async (activityId) => {
  if (!activityId) {
    attachments.value = []
    return
  }
  try {
    const res = await listAttachments(activityId)
    attachments.value = res.data || []
  } catch (e) {
    attachments.value = []
  }
}

const handleUploadAttachments = async () => {
  const files = attachFiles.value.map((f) => f.raw).filter(Boolean)
  if (!files.length) return
  attaching.value = true
  try {
    const res = await uploadAttachments(form.id, files)
    ElMessage.success(`成功上传 ${res.data.length} 个附件`)
    attachFiles.value = []
    await loadAttachments(form.id)
  } finally {
    attaching.value = false
  }
}

const handleDeleteAttachment = async (attachment) => {
  await ElMessageBox.confirm(`确认删除附件「${attachment.name}」？`, '提示', { type: 'warning' })
  await deleteAttachment(attachment.id)
  ElMessage.success('删除成功')
  await loadAttachments(form.id)
}

const fetchCategories = async () => {
  const res = await allCategory()
  categories.value = res.data
}

const resetForm = () => {
  Object.assign(form, { id: null, title: '', categoryId: null, location: '', startTime: '', endTime: '', signupDeadline: '', capacity: 100, cover: '', description: '' })
}

const openAdd = () => {
  resetForm()
  attachFiles.value = []
  attachments.value = []
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    title: row.title,
    categoryId: row.categoryId,
    location: row.location,
    startTime: row.startTime,
    endTime: row.endTime,
    signupDeadline: row.signupDeadline,
    capacity: row.capacity,
    cover: row.cover || '',
    description: row.description || ''
  })
  attachFiles.value = []
  loadAttachments(row.id)
  dialogVisible.value = true
}

const handleCoverUpload = async (file) => {
  const res = await uploadCover(file)
  form.cover = res.data.url
  ElMessage.success('封面上传成功')
  return false
}

const handleSave = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (form.id) {
        await updateActivity(form)
        ElMessage.success('更新成功')
      } else {
        await addActivity(form)
        ElMessage.success('发布成功')
      }
      dialogVisible.value = false
      fetchList()
    } finally {
      saving.value = false
    }
  })
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await changeActivityStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  fetchList()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除活动「${row.title}」？`, '提示', { type: 'warning' })
  await deleteActivity(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(() => {
  fetchList()
  fetchCategories()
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
.cover-preview {
  margin-top: 8px;
  max-width: 200px;
  max-height: 120px;
  border-radius: 6px;
}
.attach-box {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.attach-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  max-height: 120px;
  overflow-y: auto;
}
.attach-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2px 8px;
  background: #f8fafc;
  border-radius: 4px;
  font-size: 13px;
}
.attach-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.attach-empty {
  color: #909399;
  font-size: 12px;
}
</style>
