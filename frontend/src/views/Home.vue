<template>
  <div>
    <el-card>
      <h2>互感器二次压降检测仪检定信息管理系统</h2>
      <p>本系统用于互感器二次压降检测仪的检定信息管理，提供以下核心功能：</p>
      <el-row :gutter="16">
        <el-col :span="6" v-for="m in modules" :key="m.title">
          <el-card shadow="hover" class="module-card">
            <h3>{{ m.title }}</h3>
            <p>{{ m.desc }}</p>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
const modules = [
  { title: '数据输入', desc: '手动录入设备/实验信息，支持 CSV/Excel 批量导入' },
  { title: '数据管理', desc: '数据库统一存储，支持查询、修改、删除' },
  { title: '查询统计', desc: '按时间段/厂商/月份联表统计，生成统计图表' },
  { title: '报告生成', desc: '根据实验结果自动生成检测报告，支持 PDF 导出' }
]
</script>

<style scoped>
.module-card { text-align: center; margin-bottom: 16px; }
.module-card h3 { margin: 0 0 8px; }
.module-card p { color: #666; font-size: 13px; margin: 0; }
</style>
