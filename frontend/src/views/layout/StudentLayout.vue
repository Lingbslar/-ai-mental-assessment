<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo" @click="$router.push('/home')">
        <span class="logo-icon">🧠</span>
        <span>AI 心理评估</span>
      </div>
      <el-menu :default-active="route.path" router background-color="#1a1a2e" text-color="#a0aec0" active-text-color="#7c5cfc">
        <el-menu-item index="/home"><el-icon><HomeFilled /></el-icon> 首页</el-menu-item>
        <el-sub-menu index="scale">
          <template #title><el-icon><Document /></el-icon> 心理测评</template>
          <el-menu-item index="/home/scale/list">量表列表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="diary-group">
          <template #title><el-icon><Notebook /></el-icon> 心情记录</template>
          <el-menu-item index="/home/diary">日记列表</el-menu-item>
          <el-menu-item index="/home/diary/write">✍️ 写日记</el-menu-item>
                    <el-menu-item index="/home/diary/voice">🎤 语音日记</el-menu-item>
          <el-menu-item index="/home/diary/drawing">🎨 绘画心情</el-menu-item>
          <el-menu-item index="/home/diary/selfie">📷 表情打卡</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="ai-group">
          <template #title><el-icon><MagicStick /></el-icon> AI 陪伴</template>
          <el-menu-item index="/home/chat">💬 心理伴侣</el-menu-item>
          <el-menu-item index="/home/meditate">🧘 冥想引导</el-menu-item>
          <el-menu-item index="/home/music">🎵 音乐推荐</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/home/report"><el-icon><DataAnalysis /></el-icon> 综合报告</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/"><el-breadcrumb-item :to="{path:'/home'}">首页</el-breadcrumb-item><el-breadcrumb-item>{{ route.meta.title || '' }}</el-breadcrumb-item></el-breadcrumb>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">{{ user?.realName || user?.username }} <el-icon><ArrowDown /></el-icon></span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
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
const handleCommand = (cmd) => { if (cmd === 'logout') { useUserStore().logout(); router.push('/login') } if (cmd === 'profile') router.push('/home/profile') }
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #1a1a2e; overflow-y: auto; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; gap: 8px; color: #fff; font-size: 16px; font-weight: 700; cursor: pointer; border-bottom: 1px solid #2d2d44; }
.header { display: flex; align-items: center; justify-content: space-between; background: #fff; border-bottom: 1px solid #e4e7ed; padding: 0 24px; }
.main-content { background: #f5f7fa; min-height: calc(100vh - 60px); }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-info { cursor: pointer; display: flex; align-items: center; gap: 4px; }
</style>
