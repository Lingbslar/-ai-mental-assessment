<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">🛡️ 管理中心</div>
      <el-menu :default-active="route.path" router background-color="#0f1923" text-color="#a0aec0" active-text-color="#f39c12">
        <el-menu-item index="/admin"><el-icon><Odometer /></el-icon> 数据大屏</el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon> 用户管理</el-menu-item>
        <el-menu-item index="/admin/scales"><el-icon><Tickets /></el-icon> 量表管理</el-menu-item>
        <el-menu-item index="/admin/alerts"><el-icon><Warning /></el-icon> 预警中心</el-menu-item>
        <el-menu-item index="/admin/settings"><el-icon><Setting /></el-icon> 系统设置</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">管理员 {{ user?.realName || user?.username }}<el-button text @click="goStudent">返回学生端</el-button></el-header>
      <el-main class="main-content"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
const route = useRoute()
const router = useRouter()
const user = useUserStore().user
const goStudent = () => router.push('/home')
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #0f1923; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; color: #f39c12; font-size: 16px; font-weight: 700; border-bottom: 1px solid #1a2d3d; }
.header { display: flex; align-items: center; justify-content: space-between; background: #fff; border-bottom: 1px solid #e4e7ed; }
.main-content { background: #f5f7fa; min-height: calc(100vh - 60px); }
</style>
