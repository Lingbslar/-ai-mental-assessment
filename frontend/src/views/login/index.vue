<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <span class="logo">🧠 AI 心理评估系统</span>
        <p>大学生心理健康智能评估平台</p>
      </div>
      <el-form @keyup.enter="doLogin">
        <el-form-item><el-input v-model="username" placeholder="用户名" size="large" clearable /></el-form-item>
        <el-form-item><el-input v-model="password" type="password" placeholder="密码" size="large" show-password clearable /></el-form-item>
        <el-form-item><el-button type="primary" size="large" :loading="loading" @click="doLogin" style="width:100%">登 录</el-button></el-form-item>
      </el-form>
      <el-alert type="info" :closable="false" style="margin-top:12px">
        <template #title>测试账号：test / 123456　|　管理员：admin / admin123</template>
      </el-alert>
      <div class="links"><span>还没有账号？</span><el-link type="primary" @click="$router.push('/register')">立即注册</el-link><el-link type="info" @click="$router.push('/admin/login')" style="margin-left:auto">管理员入口</el-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const username = ref('test')
const password = ref('123456')
const doLogin = async () => {
  if (!username.value || !password.value) { ElMessage.warning('请输入用户名和密码'); return }
  loading.value = true
  try { await store.login(username.value, password.value); ElMessage.success('登录成功'); router.push('/home') }
  catch { ElMessage.error('用户名或密码错误') }
  finally { loading.value = false }
}
</script>

<style scoped>
.login-page { height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-card { width: 420px; background: #fff; border-radius: 16px; padding: 48px 40px; box-shadow: 0 20px 60px rgba(0,0,0,.2); }
.login-header { text-align: center; margin-bottom: 36px; }
.login-header .logo { font-size: 24px; font-weight: 700; color: #303133; }
.login-header p { font-size: 14px; color: #909399; margin-top: 8px; }
.links { display: flex; align-items: center; gap: 4px; font-size: 14px; color: #909399; margin-top: 8px; }
</style>
