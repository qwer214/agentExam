<template>
  <div class="face-verify-page">
    <div class="face-verify-container">
      <div class="card">
        <h2 class="title">考试前身份检测</h2>
        <p class="subtitle">
          系统将通过摄像头截取一张照片，用于判断当前电脑前是否有人。请确保
          <span class="highlight">正对摄像头</span>，
          光线充足，保持面部清晰可见。
        </p>

        <div class="content-grid">
          <div class="video-section">
            <div class="video-wrapper">
              <video
                ref="videoRef"
                autoplay
                playsinline
                muted
                class="video"
              ></video>
              <div v-if="!cameraReady && !cameraError" class="video-overlay">
                正在请求摄像头权限…
              </div>
              <div v-if="cameraError" class="video-overlay error">
                无法访问摄像头：{{ cameraError }}
              </div>
            </div>
            <p class="tip">
              · 如浏览器弹出权限提示，请选择“允许”<br />
              · 建议使用电脑或带前置摄像头的设备参加考试
            </p>
          </div>

          <div class="status-section">
            <el-alert
              v-if="verifyStatus === 'idle'"
              title="请点击“开始检测”按钮完成身份检测"
              type="info"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'checking'"
              title="正在检测中，请保持正对摄像头…"
              type="warning"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'success'"
              title="检测通过，已识别到屏幕前有人"
              type="success"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'fail'"
              title="未能确认有人，请调整姿势或光线后重试"
              type="error"
              show-icon
              :closable="false"
            />

            <div class="buttons">
              <el-button
                type="primary"
                size="large"
                :loading="verifyStatus === 'checking'"
                :disabled="!cameraReady"
                @click="handleVerify"
              >
                开始检测
              </el-button>

              <el-button
                type="success"
                size="large"
                :disabled="verifyStatus !== 'success'"
                @click="goToExam"
              >
                进入考试
              </el-button>

              <el-divider>或</el-divider>

              <el-button
                type="info"
                size="large"
                plain
                @click="skipVerify"
              >
                跳过验证，直接进入考试（临时调试）
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const videoRef = ref(null)
const streamRef = ref(null)
const cameraReady = ref(false)
const cameraError = ref('')
const verifyStatus = ref('idle') // idle | checking | success | fail

const startCamera = async () => {
  try {
    cameraError.value = ''
    verifyStatus.value = 'idle'
    const stream = await navigator.mediaDevices.getUserMedia({
      video: { width: 640, height: 480 },
      audio: false
    })
    streamRef.value = stream
    if (videoRef.value) {
      videoRef.value.srcObject = stream
      cameraReady.value = true
    }
  } catch (err) {
    console.error('getUserMedia error:', err)
    cameraError.value = '请检查设备是否有摄像头，或浏览器权限是否已开启'
    cameraReady.value = false
  }
}

const stopCamera = () => {
  if (streamRef.value) {
    streamRef.value.getTracks().forEach(track => track.stop())
    streamRef.value = null
  }
}

const captureImageDataUrl = () => {
  const video = videoRef.value
  if (!video) return null

  const canvas = document.createElement('canvas')
  canvas.width = video.videoWidth || 640
  canvas.height = video.videoHeight || 480
  const ctx = canvas.getContext('2d')
  ctx.drawImage(video, 0, 0, canvas.width, canvas.height)
  return canvas.toDataURL('image/jpeg')
}

const handleVerify = async () => {
  if (!cameraReady.value) {
    ElMessage.warning('摄像头尚未就绪')
    return
  }

  const dataUrl = captureImageDataUrl()
  if (!dataUrl) {
    ElMessage.error('无法从摄像头获取图像，请重试')
    return
  }

  verifyStatus.value = 'checking'

  try {
    // 将 base64 图片发送到本地 Python 服务，由其调用本机 Ollama 模型判断
    // 示例后端见：backend/ollama_face_verify.py
    const res = await fetch('http://localhost:11434/api/generate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        module: "moondream",
        prompt: "请判断图片中是否有人脸，并且只有一张人脸",
        stream: false,
        examId: route.params.id,
        image: dataUrl
      })
    }).then(response => response.json())
      .then(data => data.result)

    if (!res.ok) {
      throw new Error('请求失败')
    }

    const result = await res.json()
    // 约定：后端返回 result 为 "Yes" / "No"
    const answer = result?.result
    if (typeof answer === 'string' && answer.trim().toLowerCase() === 'yes') {
      verifyStatus.value = 'success'
      ElMessage.success('身份检测通过，可以开始考试')
    } else {
      verifyStatus.value = 'fail'
      ElMessage.error('未能确认有人，请调整后重试')
    }
  } catch (err) {
    console.error('face verify error:', err)
    verifyStatus.value = 'fail'
    ElMessage.error('身份检测接口异常，请稍后重试')
  }
}

const goToExam = () => {
  if (verifyStatus.value !== 'success') {
    ElMessage.warning('请先完成身份检测，或点击下方“跳过验证”按钮')
    return
  }
  const examId = route.params.id
  router.push({
    name: 'ExamPreview',
    params: { id: examId }
  })
}

const skipVerify = () => {
  const examId = route.params.id
  router.push({
    name: 'ExamPreview',
    params: { id: examId }
  })
}

onMounted(() => {
  startCamera()
})

onBeforeUnmount(() => {
  stopCamera()
})
</script>

<style scoped>
.face-verify-page {
  min-height: calc(100vh - 60px);
  background: transparent;
  padding: 18px;
}

.face-verify-container {
  max-width: 960px;
  margin: 0 auto;
}

.card {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(14px);
  border-radius: 14px;
  padding: 28px 28px 24px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
  border: 1px solid rgba(17, 24, 39, 0.08);
}

.title {
  font-size: 22px;
  font-weight: 600;
  color: rgba(15, 23, 42, 0.92);
  margin-bottom: 6px;
}

.subtitle {
  font-size: 14px;
  color: rgba(15, 23, 42, 0.72);
  margin-bottom: 20px;
}

.highlight {
  color: #2563eb;
  font-weight: 500;
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(0, 1fr);
  gap: 20px;
  align-items: flex-start;
}

.video-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.video-wrapper {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(17, 24, 39, 0.08);
  background: #000;
  min-height: 260px;
}

.video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.video-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(249, 250, 251, 0.9);
  background: rgba(15, 23, 42, 0.45);
  font-size: 14px;
}

.video-overlay.error {
  background: rgba(185, 28, 28, 0.72);
}

.tip {
  font-size: 13px;
  color: rgba(55, 65, 81, 0.9);
  line-height: 1.6;
}

.status-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.buttons .el-button {
  width: 100%;
}

@media (max-width: 768px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>

