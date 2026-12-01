<template>
  <el-container class="app-layout">
    <el-aside width="220px" class="app-aside">
      <div class="logo">二次压降检测仪<br />检定信息管理系统</div>
      <el-menu router :default-active="$route.path" class="app-menu">
        <el-menu-item index="/"><el-icon><HomeFilled /></el-icon>首页</el-menu-item>
        <el-menu-item index="/input"><el-icon><EditPen /></el-icon>数据输入</el-menu-item>
        <el-menu-item index="/manage"><el-icon><Grid /></el-icon>数据管理</el-menu-item>
        <el-menu-item index="/statistics"><el-icon><DataAnalysis /></el-icon>查询统计</el-menu-item>
        <el-menu-item index="/report"><el-icon><Document /></el-icon>报告生成</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
// 主布局：左侧导航 + 右侧内容区
</script>

<style>
html, body, #app { height: 100%; margin: 0; }
.app-layout { height: 100%; }
.app-aside { background: #001529; }
.logo { color: #fff; text-align: center; padding: 20px 8px; font-size: 15px; line-height: 1.5; }
.app-menu { border-right: none; background: #001529; }
.app-menu .el-menu-item { color: #ccc; }
.app-menu .el-menu-item.is-active { background: #1890ff; color: #fff; }
.app-main { background: #f0f2f5; padding: 20px; }
</style>
