<template>
  <el-card>
    <template #header>数据管理</template>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="检测实验" name="experiment">
        <ExperimentTable v-if="activeTab === 'experiment'" />
      </el-tab-pane>
      <el-tab-pane label="检测仪表" name="detector">
        <DetectorTable v-if="activeTab === 'detector'" />
      </el-tab-pane>
      <el-tab-pane label="检测员" name="inspector">
        <InspectorTable v-if="activeTab === 'inspector'" />
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import ExperimentTable from '../components/ExperimentTable.vue'
import DetectorTable from '../components/DetectorTable.vue'
import InspectorTable from '../components/InspectorTable.vue'

const activeTab = ref('experiment')
</script>
