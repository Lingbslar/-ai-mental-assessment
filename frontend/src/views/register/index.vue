<template>
  <div class="page"><div class="card">
    <h2>注册新账号</h2>
    <el-form ref="f" :model="form" :rules="rules">
      <el-row :gutter="16">
        <el-col :span="12"><el-form-item prop="username"><el-input v-model="form.username" placeholder="用户名" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item prop="studentNo"><el-input v-model="form.studentNo" placeholder="学号" /></el-form-item></el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12"><el-form-item prop="password"><el-input v-model="form.password" type="password" placeholder="密码" show-password /></el-form-item></el-col>
        <el-col :span="12"><el-form-item prop="confirmPwd"><el-input v-model="form.confirmPwd" type="password" placeholder="确认密码" show-password /></el-form-item></el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12"><el-form-item prop="realName"><el-input v-model="form.realName" placeholder="真实姓名" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item prop="gender"><el-radio-group v-model="form.gender"><el-radio :value="1">男</el-radio><el-radio :value="0">女</el-radio></el-radio-group></el-form-item></el-col>
      </el-row>
      <el-row :gutter="16">
        <el-col :span="12"><el-form-item prop="college"><el-select v-model="form.college" placeholder="学院" style="width:100%"><el-option v-for="c in colleges" :key="c" :label="c" :value="c" /></el-select></el-form-item></el-col>
        <el-col :span="12"><el-form-item prop="grade"><el-select v-model="form.grade" placeholder="年级" style="width:100%"><el-option v-for="g in grades" :key="g" :label="g" :value="g" /></el-select></el-form-item></el-col>
      </el-row>
      <el-form-item><el-button type="primary" :loading="loading" @click="doRegister" style="width:100%">注 册</el-button></el-form-item>
      <div class="links"><el-link type="primary" @click="$router.push('/login')">已有账号？去登录</el-link></div>
    </el-form>
  </div></div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'
import { ElMessage } from 'element-plus'
const router = useRouter()
const loading = ref(false)
const colleges = ['计算机与人工智能学院','数理学院','生命与环境科学学院','教育学院','商学院','法学院','文学与传媒学院']
const grades = ['大一','大二','大三','大四','研一','研二','研三']
const form = reactive({ username:'', password:'', confirmPwd:'', studentNo:'', realName:'', gender:1, college:'', grade:'' })
const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, min: 6, message: '密码至少6位' }],
  confirmPwd: [{ required: true, validator: (_, v, cb) => v === form.password ? cb() : cb(new Error('两次密码不一致')) }],
  realName: [{ required: true, message: '请输入姓名' }],
}
const doRegister = async () => {
  loading.value = true
  try { await request.post('/api/user/register', form); ElMessage.success('注册成功'); router.push('/login') }
  catch { ElMessage.error('注册失败') }
  finally { loading.value = false }
}
</script>

<style scoped>
.page { height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea, #764ba2); }
.card { width: 560px; background: #fff; border-radius: 16px; padding: 40px; }
.card h2 { text-align: center; margin-bottom: 32px; }
.links { text-align: center; margin-top: 8px; }
</style>
