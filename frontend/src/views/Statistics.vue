<template>
  <div>
    <!-- 概览卡片 -->
    <el-row :gutter="16" class="summary-row">
      <el-col :span="6" v-for="card in summaryCards" :key="card.label">
        <el-card shadow="hover">
          <div class="summary-label">{{ card.label }}</div>
          <div class="summary-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选 -->
    <el-card>
      <el-form :inline="true">
        <el-form-item label="统计时间段">
          <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD"
                          start-placeholder="开始日期" end-placeholder="结束日期" style="width: 260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadAll">查询统计</el-button>
          <el-button @click="resetRange">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 图表 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card header="按时间段统计检测数量">
          <div ref="dailyRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="按月统计检测工作量">
          <div ref="monthlyRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card header="按厂商统计合格率">
          <div ref="manufacturerRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="厂商统计明细">
          <el-table :data="manufacturerData" border stripe size="small" max-height="330">
            <el-table-column prop="manufacturer" label="厂商" />
            <el-table-column prop="total" label="检测总数" width="100" />
            <el-table-column prop="passCount" label="合格数" width="90" />
            <el-table-column label="合格率" width="100">
              <template #default="{ row }">
                <el-tag :type="row.passRate >= 80 ? 'success' : row.passRate >= 50 ? 'warning' : 'danger'">
                  {{ row.passRate }}%
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getDaily, getManufacturerRate, getMonthly, getSummary } from '../api/statistics'

const dailyRef = ref(null)
const monthlyRef = ref(null)
const manufacturerRef = ref(null)
const dateRange = ref([])
const summary = ref({ detectorCount: 0, inspectorCount: 0, experimentCount: 0, passRate: 0, last30DaysCount: 0, currentMonthCount: 0 })
const manufacturerData = ref([])

let dailyChart = null
let monthlyChart = null
let manufacturerChart = null

const summaryCards = computed(() => [
  { label: '检测设备总数', value: summary.value.detectorCount },
  { label: '检测实验总数', value: summary.value.experimentCount },
  { label: '总体合格率', value: summary.value.passRate + '%' },
  { label: '近30天检测量', value: summary.value.last30DaysCount }
])

function params() {
  return {
    dateFrom: dateRange.value?.[0] || undefined,
    dateTo: dateRange.value?.[1] || undefined
  }
}

async function loadSummary() {
  summary.value = await getSummary()
}

async function loadDaily() {
  const points = await getDaily(params())
  dailyChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: points.map((p) => p.label), axisLabel: { rotate: 45 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '检测数量',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.15 },
      data: points.map((p) => p.value)
    }]
  }, true)
}

async function loadMonthly() {
  const points = await getMonthly(params())
  monthlyChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: points.map((p) => p.label) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '检测工作量',
      type: 'bar',
      barWidth: '45%',
      itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] },
      data: points.map((p) => p.value)
    }]
  }, true)
}

async function loadManufacturer() {
  manufacturerData.value = await getManufacturerRate(params())
  const names = manufacturerData.value.map((x) => x.manufacturer)
  manufacturerChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['检测总数', '合格率'] },
    grid: { left: 45, right: 55, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: names },
    yAxis: [
      { type: 'value', name: '数量', minInterval: 1 },
      { type: 'value', name: '合格率(%)', min: 0, max: 100 }
    ],
    series: [
      {
        name: '检测总数',
        type: 'bar',
        barWidth: '35%',
        itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] },
        data: manufacturerData.value.map((x) => x.total)
      },
      {
        name: '合格率',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        itemStyle: { color: '#f56c6c' },
        data: manufacturerData.value.map((x) => x.passRate)
      }
    ]
  }, true)
}

async function loadAll() {
  await Promise.all([loadSummary(), loadDaily(), loadMonthly(), loadManufacturer()])
}

function resetRange() {
  dateRange.value = []
  loadAll()
}

function handleResize() {
  dailyChart?.resize()
  monthlyChart?.resize()
  manufacturerChart?.resize()
}

onMounted(async () => {
  dailyChart = echarts.init(dailyRef.value)
  monthlyChart = echarts.init(monthlyRef.value)
  manufacturerChart = echarts.init(manufacturerRef.value)
  window.addEventListener('resize', handleResize)
  await loadAll()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  dailyChart?.dispose()
  monthlyChart?.dispose()
  manufacturerChart?.dispose()
})
</script>

<style scoped>
.summary-row { margin-bottom: 16px; }
.summary-label { color: #909399; font-size: 13px; }
.summary-value { font-size: 26px; font-weight: 600; color: #303133; margin-top: 6px; }
.chart { height: 320px; }
</style>
