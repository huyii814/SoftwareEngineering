<template>
  <div>
    <el-tabs v-model="activeTab" type="border-card">
      <!-- ============ 手动录入 ============ -->
      <el-tab-pane label="手动录入" name="manual">
        <el-row :gutter="16">
          <!-- 检测仪表 -->
          <el-col :span="12">
            <el-card header="检测仪表信息">
              <el-form :model="detectorForm" label-width="90px">
                <el-form-item label="产品名称" required>
                  <el-input v-model="detectorForm.productName" placeholder="如：二次压降检测仪" />
                </el-form-item>
                <el-form-item label="产品型号">
                  <el-input v-model="detectorForm.productModel" placeholder="如：YD-100" />
                </el-form-item>
                <el-form-item label="制造商" required>
                  <el-input v-model="detectorForm.manufacturer" placeholder="如：华仪电气" />
                </el-form-item>
                <el-form-item label="生产日期">
                  <el-date-picker v-model="detectorForm.productionDate" type="date"
                                  value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
                </el-form-item>
                <el-form-item label="送检日期">
                  <el-date-picker v-model="detectorForm.sendDate" type="date"
                                  value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
                </el-form-item>
                <el-form-item label="产地">
                  <el-input v-model="detectorForm.origin" placeholder="如：上海" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="submitting.detector" @click="submitDetector">保存设备</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>

          <!-- 检测员 -->
          <el-col :span="12">
            <el-card header="检测员信息">
              <el-form :model="inspectorForm" label-width="90px">
                <el-form-item label="姓名" required>
                  <el-input v-model="inspectorForm.name" placeholder="如：张伟" />
                </el-form-item>
                <el-form-item label="所属部门">
                  <el-input v-model="inspectorForm.department" placeholder="如：计量检测中心" />
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input v-model="inspectorForm.phone" placeholder="如：13800000001" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="submitting.inspector" @click="submitInspector">保存检测员</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
        </el-row>

        <!-- 检测实验 -->
        <el-card header="检测实验信息" style="margin-top: 16px">
          <el-form :model="experimentForm" label-width="90px">
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="被检设备" required>
                  <el-select v-model="experimentForm.detectorId" placeholder="选择设备" style="width: 100%">
                    <el-option v-for="d in detectors" :key="d.id"
                               :label="`${d.id} - ${d.productName} (${d.productModel || '无型号'})`" :value="d.id" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="检测员" required>
                  <el-select v-model="experimentForm.inspectorId" placeholder="选择检测员" style="width: 100%">
                    <el-option v-for="i in inspectors" :key="i.id" :label="`${i.id} - ${i.name}`" :value="i.id" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="实验日期" required>
                  <el-date-picker v-model="experimentForm.experimentDate" type="datetime"
                                  value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择时间" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="实验项目" required>
                  <el-select v-model="experimentForm.item" placeholder="选择项目" style="width: 100%">
                    <el-option v-for="item in items" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="档位">
                  <el-input v-model="experimentForm.gear" placeholder="如：100V" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="百分比">
                  <el-input v-model="experimentForm.percent" placeholder="如：20" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="数据下限">
                  <el-input v-model="experimentForm.dataLower" placeholder="如：19.6" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="数据上限">
                  <el-input v-model="experimentForm.dataUpper" placeholder="如：20.4" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="实测数据">
                  <el-input v-model="experimentForm.measured" placeholder="如：20.0" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="判定结果">
                  <el-input :model-value="autoResult" disabled placeholder="根据实测数据与允许范围自动判定" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" :loading="submitting.experiment" @click="submitExperiment">保存实验</el-button>
              <el-button @click="resetExperiment">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- ============ 批量导入 ============ -->
      <el-tab-pane label="批量导入" name="import">
        <el-alert type="info" :closable="false" show-icon
                  title="支持 .csv 与 .xlsx 文件，第一行为表头。可先下载模板按格式填写。" style="margin-bottom: 16px" />
        <el-row :gutter="16">
          <el-col :span="8" v-for="block in importBlocks" :key="block.type">
            <el-card :header="block.title">
              <el-upload drag :auto-upload="false" :limit="1" :show-file-list="true"
                         :on-change="(f) => onFileChange(block.type, f)"
                         :on-remove="() => onFileRemove(block.type)"
                         :file-list="fileLists[block.type]">
                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                <div class="el-upload__text">将文件拖到此处，或<em>点击选择</em></div>
                <template #tip>
                  <div class="el-upload__tip">{{ block.tip }}</div>
                </template>
              </el-upload>
              <div style="margin-top: 12px">
                <el-button size="small" @click="downloadTemplate(block.type)">下载模板</el-button>
                <el-button size="small" type="primary" :loading="importing[block.type]"
                           @click="doImport(block.type)">开始导入</el-button>
              </div>
              <el-alert v-if="importResults[block.type]" style="margin-top: 12px" :closable="false"
                        :type="importResults[block.type].failed > 0 ? 'warning' : 'success'"
                        :title="`共 ${importResults[block.type].total} 行，成功 ${importResults[block.type].success} 行，失败 ${importResults[block.type].failed} 行`" />
              <ul v-if="importResults[block.type] && importResults[block.type].errors.length"
                  class="error-list">
                <li v-for="(err, idx) in importResults[block.type].errors" :key="idx">{{ err }}</li>
              </ul>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createDetector, listDetectors } from '../api/detector'
import { createInspector, listInspectors } from '../api/inspector'
import { createExperiment } from '../api/experiment'
import { importFile, downloadTemplate } from '../api/importApi'

const activeTab = ref('manual')
const items = ['PT1', 'PT2', 'CT1', 'CT2']
const detectors = ref([])
const inspectors = ref([])

const submitting = reactive({ detector: false, inspector: false, experiment: false })
const importing = reactive({ detector: false, inspector: false, experiment: false })
const importResults = reactive({ detector: null, inspector: null, experiment: null })
const fileLists = reactive({ detector: [], inspector: [], experiment: [] })
const selectedFiles = reactive({ detector: null, inspector: null, experiment: null })

const importBlocks = [
  { type: 'detector', title: '导入检测仪表', tip: '列：产品名称,产品型号,制造商,生产日期,送检日期,产地' },
  { type: 'inspector', title: '导入检测员', tip: '列：姓名,所属部门,联系电话' },
  { type: 'experiment', title: '导入检测实验', tip: '列：设备编号,检测员编号,实验日期,实验项目,档位,百分比,数据下限,数据上限,实测数据,判定结果' }
]

const detectorForm = reactive(emptyDetector())
const inspectorForm = reactive(emptyInspector())
const experimentForm = reactive(emptyExperiment())

function emptyDetector() {
  return { productName: '', productModel: '', manufacturer: '', productionDate: '', sendDate: '', origin: '' }
}
function emptyInspector() {
  return { name: '', department: '', phone: '' }
}
function emptyExperiment() {
  return {
    detectorId: null, inspectorId: null, experimentDate: '', item: '',
    gear: '', percent: '', dataLower: '', dataUpper: '', measured: '', result: ''
  }
}

function filled(value) {
  return value !== null && value !== undefined && String(value).trim() !== ''
}

// 判定结果由实测数据与允许范围决定，录入时实时预览
const autoResult = computed(() => {
  if (!filled(experimentForm.measured) || !filled(experimentForm.dataLower)
      || !filled(experimentForm.dataUpper)) {
    return ''
  }
  const measured = Number(experimentForm.measured)
  const lower = Number(experimentForm.dataLower)
  const upper = Number(experimentForm.dataUpper)
  if (Number.isNaN(measured) || Number.isNaN(lower) || Number.isNaN(upper)) {
    return ''
  }
  return measured >= lower && measured <= upper ? '合格' : '不合格'
})

async function loadOptions() {
  detectors.value = await listDetectors()
  inspectors.value = await listInspectors()
}

async function submitDetector() {
  submitting.detector = true
  try {
    await createDetector(detectorForm)
    ElMessage.success('设备保存成功')
    Object.assign(detectorForm, emptyDetector())
    await loadOptions()
  } finally {
    submitting.detector = false
  }
}

async function submitInspector() {
  submitting.inspector = true
  try {
    await createInspector(inspectorForm)
    ElMessage.success('检测员保存成功')
    Object.assign(inspectorForm, emptyInspector())
    await loadOptions()
  } finally {
    submitting.inspector = false
  }
}

async function submitExperiment() {
  if (!experimentForm.detectorId || !experimentForm.inspectorId || !experimentForm.experimentDate || !experimentForm.item) {
    ElMessage.warning('请填写被检设备、检测员、实验日期与实验项目')
    return
  }
  submitting.experiment = true
  try {
    const payload = { ...experimentForm }
    // 空字符串不提交，交由后端自动判定
    if (!payload.result) delete payload.result
    await createExperiment(payload)
    ElMessage.success('实验保存成功')
    resetExperiment()
  } finally {
    submitting.experiment = false
  }
}

function resetExperiment() {
  Object.assign(experimentForm, emptyExperiment())
}

function onFileChange(type, file) {
  selectedFiles[type] = file.raw
  fileLists[type] = [file]
  importResults[type] = null
}

function onFileRemove(type) {
  selectedFiles[type] = null
  fileLists[type] = []
}

async function doImport(type) {
  if (!selectedFiles[type]) {
    ElMessage.warning('请先选择文件')
    return
  }
  importing[type] = true
  try {
    importResults[type] = await importFile(type, selectedFiles[type])
    if (importResults[type].success > 0) {
      await loadOptions()
    }
  } finally {
    importing[type] = false
  }
}

onMounted(loadOptions)
</script>

<style scoped>
.error-list {
  margin: 8px 0 0;
  padding-left: 18px;
  color: #e6a23c;
  font-size: 12px;
  max-height: 160px;
  overflow-y: auto;
}
</style>
