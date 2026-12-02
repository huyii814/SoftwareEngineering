<template>
  <div>
    <el-card>
      <template #header>报告生成</template>
      <el-form :inline="true">
        <el-form-item label="选择检测实验">
          <el-select v-model="experimentId" filterable placeholder="请选择实验" style="width: 420px"
                     @change="loadPreview">
            <el-option v-for="e in experiments" :key="e.id"
                       :label="`#${e.id} ${e.detectorName} | ${e.item} | ${e.experimentDate} | ${e.result}`"
                       :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :disabled="!experimentId" @click="loadPreview">生成报告</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="report" class="print-area" style="margin-top: 16px">
      <template #header>
        <div class="report-header">
          <span>检测报告预览</span>
          <div>
            <el-tag :type="report.result === '合格' ? 'success' : 'danger'" style="margin-right: 12px">
              {{ report.result }}
            </el-tag>
            <el-button type="success" :loading="downloading" @click="download">导出 PDF</el-button>
            <el-button @click="printPreview">打印预览</el-button>
          </div>
        </div>
      </template>

      <h2 class="report-title">互感器二次压降检测仪检定报告</h2>
      <p class="report-meta">
        报告编号：R{{ String(report.reportId).padStart(6, '0') }}
        &nbsp;&nbsp;&nbsp;&nbsp;
        报告日期：{{ report.reportDate }}
      </p>

      <h3>一、被检设备信息</h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="产品编号">{{ report.detectorId }}</el-descriptions-item>
        <el-descriptions-item label="产品名称">{{ report.productName }}</el-descriptions-item>
        <el-descriptions-item label="产品型号">{{ report.productModel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="制造商">{{ report.manufacturer }}</el-descriptions-item>
        <el-descriptions-item label="生产日期">{{ report.productionDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="送检日期">{{ report.sendDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="产地">{{ report.origin || '-' }}</el-descriptions-item>
      </el-descriptions>

      <h3>二、检测实验信息</h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="实验编号">{{ report.experimentId }}</el-descriptions-item>
        <el-descriptions-item label="检测员">{{ report.inspectorName }}</el-descriptions-item>
        <el-descriptions-item label="实验日期">{{ report.experimentDate }}</el-descriptions-item>
        <el-descriptions-item label="实验项目">{{ report.item }}</el-descriptions-item>
        <el-descriptions-item label="档位">{{ report.gear || '-' }}</el-descriptions-item>
        <el-descriptions-item label="百分比">{{ report.percent }}%</el-descriptions-item>
        <el-descriptions-item label="数据下限">{{ report.dataLower }}</el-descriptions-item>
        <el-descriptions-item label="数据上限">{{ report.dataUpper }}</el-descriptions-item>
        <el-descriptions-item label="实测数据">{{ report.measured }}</el-descriptions-item>
        <el-descriptions-item label="判定结果">{{ report.result }}</el-descriptions-item>
      </el-descriptions>

      <h3>三、检测结论</h3>
      <p class="conclusion">{{ report.conclusion }}</p>

      <p class="sign">检测员：____________　　　审核：____________　　　日期：____________</p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pageExperiments } from '../api/experiment'
import { getReportPreview, reportPdfUrl } from '../api/report'

const experiments = ref([])
const experimentId = ref(null)
const report = ref(null)
const downloading = ref(false)

async function loadExperiments() {
  const res = await pageExperiments({ page: 1, size: 100 })
  experiments.value = res.list
  if (res.list.length && !experimentId.value) {
    experimentId.value = res.list[0].id
    await loadPreview()
  }
}

async function loadPreview() {
  if (!experimentId.value) {
    ElMessage.warning('请先选择检测实验')
    return
  }
  report.value = await getReportPreview(experimentId.value)
}

// 下载：先把 PDF 取成 Blob，再触发本地下载，避免浏览器中断直链下载
async function download() {
  if (!experimentId.value) {
    ElMessage.warning('请先选择检测实验')
    return
  }
  downloading.value = true
  try {
    const response = await fetch(reportPdfUrl(experimentId.value))
    if (!response.ok) {
      throw new Error('HTTP ' + response.status)
    }
    const blob = await response.blob()
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `report-${experimentId.value}.pdf`
    document.body.appendChild(link)
    link.click()
    setTimeout(() => {
      URL.revokeObjectURL(url)
      link.remove()
    }, 1000)
    ElMessage.success('报告已下载')
  } catch (e) {
    ElMessage.error('导出失败：' + (e.message || '未知错误'))
  } finally {
    downloading.value = false
  }
}

// 打印预览：直接调起浏览器打印面板，只打印报告区域（样式见文件底部 @media print）
function printPreview() {
  if (!report.value) {
    ElMessage.warning('请先生成报告')
    return
  }
  window.print()
}

onMounted(loadExperiments)
</script>

<style scoped>
.report-header { display: flex; justify-content: space-between; align-items: center; }
.report-title { text-align: center; font-size: 20px; margin: 8px 0 4px; }
.report-meta { text-align: right; color: #606266; font-size: 13px; margin: 0 0 16px; }
h3 { font-size: 14px; margin: 18px 0 8px; color: #303133; }
.conclusion { line-height: 1.9; text-indent: 2em; color: #303133; }
.sign { margin-top: 36px; color: #303133; }
</style>

<style>
@media print {
  body * {
    visibility: hidden;
  }
  .print-area,
  .print-area * {
    visibility: visible;
  }
  .print-area {
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    margin: 0 !important;
    border: none;
    box-shadow: none;
  }
  .print-area > .el-card__header {
    display: none;
  }
}
</style>
