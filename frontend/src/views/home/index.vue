<template>
  <div class="page-container">
    <div class="welcome-card">
      <div class="welcome-text">
        <h1>你好，{{ user?.realName || user?.username }} 👋</h1>
        <p>{{ greeting }}</p>
      </div>
      <div class="mood-emoji">{{ moodEmoji }}</div>
    </div>
    <div class="quick-actions">
      <div class="action-card" v-for="a in actions" :key="a.path" @click="$router.push(a.path)">
        <span class="action-icon">{{ a.icon }}</span>
        <span class="action-title">{{ a.title }}</span>
        <span class="action-desc">{{ a.desc }}</span>
      </div>
    </div>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card header="最近测评"><div v-if="latestScale">{{ latestScale.scaleName }} | {{ latestScale.totalScore }}分 | {{ latestScale.createTime }}</div><el-empty v-else description="暂无测评记录" :image-size="60" /></el-card>
      </el-col>
      <el-col :span="12">
        <el-card header="最近心情"><div v-if="latestDiary">{{ latestDiary.title }} · <span :class="'sentiment-'+latestDiary.sentiment">{{ latestDiary.emotionType || latestDiary.sentiment }}</span></div><el-empty v-else description="暂无日记" :image-size="60" /></el-card>
      </el-col>
    </el-row>
    <el-card header="💡 心理健康小贴士" style="margin-top:20px"><p style="color:#606266;line-height:1.8">{{ tip }}</p></el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import request from '@/api/request'
const user = useUserStore().user
const latestScale = ref(null)
const latestDiary = ref(null)
const tips = ['适当运动有助于缓解焦虑，每天30分钟快走即可','保持规律作息，充足睡眠是心理健康的基础','学会表达情绪，写日记是与自己对话的好方式','与他人分享感受，不要把所有压力都扛在自己身上','每天花5分钟做深呼吸练习，帮助身心放松']
const tip = ref(tips[Math.floor(Math.random()*tips.length)])
const hours = new Date().getHours()
const greeting = computed(() => hours<12?'早上好！新的一天，从关注内心开始':hours<18?'下午好！别忘了给自己一个短暂的休息':'晚上好！今天辛苦了，好好放松一下吧')
const moodEmoji = computed(() => hours<12?'🌅':hours<18?'☀️':'🌙')
const actions = [
  { icon:'📋', title:'心理测评', desc:'SCL-90 / SDS / SAS 量表', path:'/home/scale/list' },
  { icon:'✍️', title:'写日记', desc:'用文字记录心情', path:'/home/diary/write' },
  { icon:'🎨', title:'绘画心情', desc:'用画笔表达情绪', path:'/home/diary/drawing' },
  { icon:'🎤', title:'语音日记', desc:'说出来更轻松', path:'/home/diary/voice' },
  { icon:'📷', title:'表情打卡', desc:'拍张自拍看心情', path:'/home/diary/selfie' },
  { icon:'💬', title:'心理伴侣', desc:'和AI聊聊心事', path:'/home/chat' },
  { icon:'🧘', title:'冥想引导', desc:'AI定制冥想', path:'/home/meditate' },
  { icon:'🎵', title:'音乐推荐', desc:'情绪治愈歌单', path:'/home/music' },
]
request.get('/api/scale/record/recent').then(r=>latestScale.value=r.data).catch(()=>{})
request.get('/api/diary/list?page=1&size=1').then(r=>{if(r.data?.records?.length)latestDiary.value=r.data.records[0]}).catch(()=>{})
</script>

<style scoped>
.welcome-card { background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 16px; padding: 32px; color: #fff; display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.welcome-card h1 { font-size: 26px; margin-bottom: 8px; }
.mood-emoji { font-size: 64px; }
.quick-actions { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.action-card { background: #fff; border-radius: 12px; padding: 24px 16px; text-align: center; cursor: pointer; transition: all .3s; display: flex; flex-direction: column; align-items: center; gap: 8px; }
.action-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(102,126,234,.2); }
.action-icon { font-size: 36px; }
.action-title { font-size: 15px; font-weight: 600; color: #303133; }
.action-desc { font-size: 12px; color: #909399; }
</style>
