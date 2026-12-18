<template>
  <el-card>
    <template #header>
      <div class="header-row">
        <span>地点管理</span>
        <el-button type="primary" @click="openAdd">新增地点</el-button>
      </div>
    </template>

    <el-table :data="list" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" width="180" />
      <el-table-column prop="building" label="楼栋" width="140" />
      <el-table-column prop="capacity" label="容纳人数" width="100" />
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑地点' : '新增地点'" width="460px">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="楼栋">
          <el-input v-model="form.building" />
        </el-form-item>
        <el-form-item label="容纳人数">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listLocation, addLocation, updateLocation, deleteLocation } from '../../api/category'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', building: '', capacity: 100, description: '' })
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listLocation({ pageNum: 1, pageSize: 100 })
    list.value = res.data.list
  } finally {
    loading.value = false
  }
}

const openAdd = () => {
  Object.assign(form, { id: null, name: '', building: '', capacity: 100, description: '' })
  dialogVisible.value = true
}
const openEdit = (row) => {
  Object.assign(form, { id: row.id, name: row.name, building: row.building, capacity: row.capacity, description: row.description })
  dialogVisible.value = true
}
const handleSave = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.id) {
      await updateLocation(form)
      ElMessage.success('更新成功')
    } else {
      await addLocation(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchList()
  })
}
const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除地点「${row.name}」？`, '提示', { type: 'warning' })
  await deleteLocation(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
