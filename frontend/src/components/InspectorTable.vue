<template>
  <div>
    <el-form :inline="true" class="filter-form">
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="姓名/部门" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" @click="openCreate">新增检测员</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="name" label="姓名" width="140" />
      <el-table-column prop="department" label="所属部门" min-width="180" />
      <el-table-column prop="phone" label="联系电话" width="160" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, sizes, prev, pager, next"
                   :total="total" :current-page="query.page" :page-size="query.size"
                   :page-sizes="[10, 20, 50]"
                   @current-change="onPageChange" @size-change="onSizeChange" />

    <el-dialog v-model="dialogVisible" :title="editId ? '编辑检测员' : '新增检测员'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="form.department" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageInspectors, createInspector, updateInspector, deleteInspector } from '../api/inspector'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)

const query = reactive({ keyword: '', page: 1, size: 10 })
const form = reactive({ name: '', department: '', phone: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageInspectors({
      keyword: query.keyword || undefined,
      page: query.page,
      size: query.size
    })
    rows.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.keyword = ''
  query.page = 1
  load()
}

function onPageChange(p) {
  query.page = p
  load()
}

function onSizeChange(s) {
  query.size = s
  query.page = 1
  load()
}

function openCreate() {
  editId.value = null
  Object.assign(form, { name: '', department: '', phone: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  editId.value = row.id
  Object.assign(form, { name: row.name, department: row.department, phone: row.phone })
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('姓名不能为空')
    return
  }
  saving.value = true
  try {
    if (editId.value) {
      await updateInspector(editId.value, form)
      ElMessage.success('修改成功')
    } else {
      await createInspector(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除检测员"${row.name}"吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteInspector(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.filter-form { margin-bottom: 8px; }
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
