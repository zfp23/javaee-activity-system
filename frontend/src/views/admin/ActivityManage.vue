<template>
  <el-card>
    <template #header>
      <div class="header-row">
        <span>活动管理</span>
        <el-button type="primary" @click="openAdd">发布活动</el-button>
      </div>
    </template>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column prop="location" label="地点" width="140" />
      <el-table-column label="报名" width="90">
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
import { uploadCover } from '../../api/checkin'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const categories = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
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
    const res = await listActivity({ pageNum: query.pageNum, pageSize: query.pageSize })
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

const resetForm = () => {
  Object.assign(form, { id: null, title: '', categoryId: null, location: '', startTime: '', endTime: '', signupDeadline: '', capacity: 100, cover: '', description: '' })
}

const openAdd = () => {
  resetForm()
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
</style>
