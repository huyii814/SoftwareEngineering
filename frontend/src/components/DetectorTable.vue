<template>
  <div>
    <el-form :inline="true" class="filter-form">
      <el-form-item label="关键字">
        <el-input v-model="query.keyword" placeholder="产品名称/型号" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="制造商">
        <el-input v-model="query.manufacturer" placeholder="制造商" clearable style="width: 160px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button type="success" @click="openCreate">新增设备</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="编号" width="70" />
      <el-table-column prop="productName" label="产品名称" min-width="150" />
      <el-table-column prop="productModel" label="型号" width="110" />
      <el-table-column prop="manufacturer" label="制造商" width="120" />
      <el-table-column prop="productionDate" label="生产日期" width="120" />
      <el-table-column prop="sendDate" label="送检日期" width="120" />
      <el-table-column prop="origin" label="产地" width="100" />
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

    <el-dialog v-model="dialogVisible" :title="editId ? '编辑检测仪表' : '新增检测仪表'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="产品名称" required>
          <el-input v-model="form.productName" />
        </el-form-item>
        <el-form-item label="产品型号">
          <el-input v-model="form.productModel" />
        </el-form-item>
        <el-form-item label="制造商" required>
          <el-input v-model="form.manufacturer" />
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker v-model="form.productionDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="送检日期">
          <el-date-picker v-model="form.sendDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="产地">
          <el-input v-model="form.origin" />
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
import { pageDetectors, createDetector, updateDetector, deleteDetector } from '../api/detector'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)

const query = reactive({ keyword: '', manufacturer: '', page: 1, size: 10 })
const form = reactive(emptyForm())

function emptyForm() {
  return { productName: '', productModel: '', manufacturer: '', productionDate: '', sendDate: '', origin: '' }
}

async function load() {
  loading.value = true
  try {
    const res = await pageDetectors({
      keyword: query.keyword || undefined,
      manufacturer: query.manufacturer || undefined,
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
  query.manufacturer = ''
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
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row) {
  editId.value = row.id
  Object.assign(form, {
    productName: row.productName,
    productModel: row.productModel,
    manufacturer: row.manufacturer,
    productionDate: row.productionDate,
    sendDate: row.sendDate,
    origin: row.origin
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.productName || !form.manufacturer) {
    ElMessage.warning('产品名称与制造商为必填项')
    return
  }
  saving.value = true
  try {
    if (editId.value) {
      await updateDetector(editId.value, form)
      ElMessage.success('修改成功')
    } else {
      await createDetector(form)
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
    await ElMessageBox.confirm(`确定删除编号为 ${row.id} 的设备吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteDetector(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.filter-form { margin-bottom: 8px; }
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
