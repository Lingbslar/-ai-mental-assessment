<template>
  <div class="page-container" style="max-width:600px;margin:0 auto">
    <el-card>
      <template #header><span>📷 表情心情打卡</span></template>
      <div class="selfie-area">
        <!-- 摄像头区域 -->
        <div v-if="!photo" class="camera-box">
          <video ref="videoRef" autoplay playsinline class="camera-preview" />
          <p v-if="cameraError" style="color:#f56c6c;margin:8px 0">{{ cameraError }}</p>
          <div style="display:flex;gap:12px;margin-top:12px">
            <el-button type="primary" size="large" @click="capture" :disabled="!cameraReady">
              📸 拍照打卡
            </el-button>
            <el-button size="large" @click="fileInput?.click()">
              📁 选择照片
            </el-button>
          </div>
          <input ref="fileInput" type="file" accept="image/*" @change="onFilePicked" style="display:none" />
        </div>

        <!-- 预览区域 -->
        <img v-if="photo && !analysis" :src="photo" class="preview-img" />
        <div v-if="photo && !analysis" style="display:flex;gap:12px;margin-top:12px">
          <el-button type="primary" :loading="analyzing" @click="analyze">🤖 AI 分析表情</el-button>
          <el-button @click="reset">重拍</el-button>
        </div>

        <!-- 分析结果 -->
        <div v-if="analysis" class="result-box">
          <div class="expression-big">{{ expressionEmoji }}</div>
          <h3>{{ analysis.expression }}</h3>
          <el-progress :percentage="Math.round((analysis.confidence || 0.5) * 100)" :color="(analysis.confidence || 0) > 0.7 ? '#67c23a' : '#e6a23c'" />
          <el-descriptions :column="1" border size="small" style="margin-top:12px">
            <el-descriptions-item label="眼神">{{ analysis.eyeAnalysis }}</el-descriptions-item>
            <el-descriptions-item label="整体情绪">{{ analysis.overallMood }}</el-descriptions-item>
            <el-descriptions-item label="心情指数">{{ '⭐'.repeat(Math.round((analysis.moodScore || 5) / 2)) }} {{ analysis.moodScore }}/10</el-descriptions-item>
          </el-descriptions>
          <div class="suggestion-box">💡 {{ analysis.suggestion }}</div>
          <el-button @click="reset" style="margin-top:12px">再拍一张</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import request from '@/api/request'

const videoRef = ref(null)
const fileInput = ref(null)
const photo = ref(null)
const analyzing = ref(false)
const analysis = ref(null)
const cameraReady = ref(false)
const cameraError = ref('')
let stream = null

const emojiMap = {
  '微笑': '😊', '大笑': '😄', '平静': '😐', '悲伤': '😢',
  '疲惫': '😫', '紧张': '😰', '生气': '😠', '哭泣': '😭'
}
const expressionEmoji = computed(() => emojiMap[analysis.value?.expression] || '🤔')

// 启动摄像头
onMounted(async () => {
  try {
    stream = await navigator.mediaDevices.getUserMedia({ video: { width: 640, height: 480, facingMode: 'user' } })
    if (videoRef.value) {
      videoRef.value.srcObject = stream
      cameraReady.value = true
    }
  } catch (err) {
    console.error('摄像头错误:', err)
    if (err.name === 'NotAllowedError') {
      cameraError.value = '摄像头权限被拒绝，请允许浏览器访问摄像头后刷新页面，或使用"选择照片"'
    } else if (err.name === 'NotFoundError') {
      cameraError.value = '未检测到摄像头，请使用"选择照片"'
    } else {
      cameraError.value = '摄像头启动失败: ' + err.message + '，请使用"选择照片"'
    }
  }
})

// 离开页面时关闭摄像头
onUnmounted(() => {
  if (stream) { stream.getTracks().forEach(t => t.stop()) }
})

// 拍照
const capture = () => {
  if (!videoRef.value) return
  const v = videoRef.value
  const canvas = document.createElement('canvas')
  canvas.width = v.videoWidth || 640
  canvas.height = v.videoHeight || 480
  canvas.getContext('2d').drawImage(v, 0, 0)
  photo.value = canvas.toDataURL('image/jpeg', 0.9)
}

// 选择照片
const onFilePicked = (e) => {
  const file = e.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => { photo.value = reader.result }
  reader.readAsDataURL(file)
}

// AI 分析
const analyze = async () => {
  analyzing.value = true
  try {
    const base64 = photo.value.split(',')[1]
    const r = await request.post('/api/diary', {
      title: '表情打卡',
      content: '自拍情绪打卡',
      type: 'selfie',
      useAi: true,
      mediaBase64: base64
    })
    analysis.value = r.data.aiAnalysis
  } catch (e) {
    console.error('分析失败', e)
  } finally {
    analyzing.value = false
  }
}

// 重置
const reset = () => {
  photo.value = null
  analysis.value = null
}
</script>

<style scoped>
.selfie-area { display: flex; flex-direction: column; align-items: center; }
.camera-box { display: flex; flex-direction: column; align-items: center; }
.camera-preview { width: 100%; max-width: 400px; border-radius: 8px; background: #000; transform: scaleX(-1); }
.preview-img { max-width: 400px; border-radius: 8px; }
.result-box { text-align: center; margin-top: 16px; width: 100%; }
.expression-big { font-size: 64px; }
.suggestion-box { margin-top: 12px; padding: 12px; background: #f0f5ff; border-radius: 8px; }
</style>
