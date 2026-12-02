<template>
  <div>
    <!-- 筛选条件 -->
    <el-form :inline="true" class="filter-form">
      <el-form-item label="设备">
        <el-select v-model="query.detectorId" placeholder="全部" clearable style="width: 180px">
          <el-option v-for="d in detectors" :key="d.id"
                     :label="`${d.id} - ${d.productName}`" :value="d.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="项目">
        <el-select v-model="query.item" placeholder="全部" clearable style="width: 110px">
          <el-option v-for="item in items" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="判定">
        <el-select v-model="query.result" placeholder="全部" clearable style="width: 110px">
          <el-option label="合格" value="合格" />
          <el-option label="不合格" value="不合格" />
        </el-select>
      </el-form-item>
      <el-form-item label="厂商">
        <el-input v-model="query.manufacturer" placeholder="制造商" clearable style="width: 130px" />
      </el-form-item>
      <el-form-item label="日期">
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD"
                        start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="编号" width="70" />
      <el-table-column prop="detectorName" label="被检设备" min-width="150" />
      <el-table-column prop="manufacturer" label="制造商" width="110" />
      <el-table-column prop="inspectorName" label="检测员" width="90" />
      <el-table-column prop="experimentDate" label="实验日期" width="160" />
      <el-table-column prop="item" label="项目" width="70" />
      <el-table-column prop="gear" label="档位" width="70" />
      <el-table-column prop="percent" label="百分比" width="80" />
      <el-table-column prop="dataLower" label="下限" width="80" />
      <el-table-column prop="dataUpper" label="上限" width="80" />
      <el-table-column prop="measured" label="实测" width="80" />
      <el-table-column label="判定" width="90">
        <template #default="{ row }">
          <el-tag :type="row.result === '合格' ? 'success' : 'danger'">{{ row.result || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" background layout="total, sizes, prev, pager, next"
                   :total="total" :current-page="query.page" :page-size="query.size"
                   :page-sizes="[15, 30, 50]"
                   @current-change="onPageChange" @size-change="onSizeChange" />

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" title="编辑检测实验" width="720px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="被检设备" required>
              <el-select v-model="form.detectorId" style="width: 100%">
                <el-option v-for="d in detectors" :key="d.id"
                           :label="`${d.id} - ${d.productName}`" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="检测员" required>
              <el-select v-model="form.inspectorId" style="width: 100%">
                <el-option v-for="i in inspectors" :key="i.id" :label="`${i.id} - ${i.name}`" :value="i.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验日期" required>
              <el-date-picker v-model="form.experimentDate" type="datetime"
                              value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验项目" required>
              <el-select v-model="form.item" style="width: 100%">
                <el-option v-for="item in items" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="档位"><el-input v-model="form.gear" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="百分比"><el-input v-model="form.percent" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据下限"><el-input v-model="form.dataLower" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据上限"><el-input v-model="form.dataUpper" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实测数据"><el-input v-model="form.measured" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="判定结果">
              <el-input :model-value="autoResult" disabled placeholder="根据实测数据与允许范围自动判定" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageExperiments, updateExperiment, deleteExperiment } from '../api/experiment'
import { listDetectors } from '../api/detector'
import { listInspectors } from '../api/inspector'

const items = ['PT1', 'PT2', 'CT1', 'CT2']
const detectors = ref([])
const inspectors = ref([])
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const dateRange = ref([])
const editId = ref(null)

const query = reactive({ detectorId: null, item: '', result: '', manufacturer: '', page: 1, size: 15 })
const form = reactive(emptyForm())

function emptyForm() {
  return {
    detectorId: null, inspectorId: null, experimentDate: '', item: '',
    gear: '', percent: '', dataLower: '', dataUpper: '', measured: '', result: ''
  }
}

function filled(value) {
  return value !== null && value !== undefined && String(value).trim() !== ''
}

// 判定结果由实测数据与允许范围决定，编辑时实时预览
const autoResult = computed(() => {
  if (!filled(form.measured) || !filled(form.dataLower) || !filled(form.dataUpper)) {
    return ''
  }
  const measured = Number(form.measured)
  const lower = Number(form.dataLower)
  const upper = Number(form.dataUpper)
  if (Number.isNaN(measured) || Number.isNaN(lower) || Number.isNaN(upper)) {
    return ''
  }
  return measured >= lower && measured <= upper ? '合格' : '不合格'
})

async function load() {
  loading.value = true
  try {
    const res = await pageExperiments({
      detectorId: query.detectorId || undefined,
      item: query.item || undefined,
      result: query.result || undefined,
      manufacturer: query.manufacturer || undefined,
      dateFrom: dateRange.value?.[0] || undefined,
      dateTo: dateRange.value?.[1] || undefined,
      page: query.page,
      size: query.size
    })
    rows.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function loadOptions() {
  detectors.value = await listDetectors()
  inspectors.value = await listInspectors()
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.detectorId = null
  query.item = ''
  query.result = ''
  query.manufacturer = ''
  dateRange.value = []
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

function openEdit(row) {
  editId.value = row.id
  Object.assign(form, {
    detectorId: row.detectorId,
    inspectorId: row.inspectorId,
    experimentDate: row.experimentDate,
    item: row.item,
    gear: row.gear,
    percent: row.percent,
    dataLower: row.dataLower,
    dataUpper: row.dataUpper,
    measured: row.measured,
    result: row.result
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.detectorId || !form.inspectorId || !form.experimentDate || !form.item) {
    ElMessage.warning('请填写被检设备、检测员、实验日期与实验项目')
    return
  }
  saving.value = true
  try {
    await updateExperiment(editId.value, form)
    ElMessage.success('修改成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除编号为 ${row.id} 的检测实验吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteExperiment(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  await loadOptions()
  await load()
})
</script>

<style scoped>
.filter-form { margin-bottom: 8px; }
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
