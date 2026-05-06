<template>
  <div class="face-verify-page">
    <div class="face-verify-container">
      <div class="card">
        <h2 class="title">考试前身份检测</h2>
        <p class="subtitle">
          点击「开始检测」后将有 <span class="highlight">3 秒倒计时</span>，请正对摄像头。
        </p>

        <el-alert
          v-if="!tunnelUrlPresent"
          class="tunnel-alert"
          title="未检测到隧道地址 coze_tunnel_url"
          type="warning"
          show-icon
          :closable="false"
          description="请使用项目根目录 start-all.bat 启动（会自动打开写入隧道的页面），或在地址栏附带 ?tunnel_url= 访问本系统后再试。"
        />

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
              <div v-if="countdown > 0" class="video-overlay countdown-overlay">
                <span class="countdown-num">{{ countdown }}</span>
                <span class="countdown-hint">秒后拍摄</span>
              </div>
              <div v-else-if="!cameraReady && !cameraError" class="video-overlay">
                正在请求摄像头权限…
              </div>
              <div v-else-if="cameraError" class="video-overlay error">
                无法访问摄像头：{{ cameraError }}
              </div>
            </div>
            <p class="tip">
              · 如浏览器弹出权限提示，请选择「允许」<br />
              · 建议使用电脑或带前置摄像头的设备参加考试
            </p>
          </div>

          <div class="status-section">
            <el-alert
              v-if="verifyStatus === 'idle'"
              title="请点击「开始检测」：倒计时 3 秒后将截取摄像头图片并提交工作流"
              type="info"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'countdown'"
              title="请保持正对摄像头，即将拍摄…"
              type="warning"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'checking'"
              title="正在提交工作流并等待结果…"
              type="warning"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'success'"
              title="检测通过，可以进入考试"
              type="success"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else-if="verifyStatus === 'fail'"
              title="未能通过核验，请调整姿势或光线后重试"
              type="error"
              show-icon
              :closable="false"
            />

            <div class="buttons">
              <el-button
                type="primary"
                size="large"
                :loading="verifyStatus === 'checking'"
                :disabled="!cameraReady || verifyStatus === 'countdown' || verifyStatus === 'checking' || !tunnelUrlPresent"
                @click="handleStartVerify"
              >
                开始检测
              </el-button>

              <el-button
                type="success"
                size="large"
                :disabled="verifyStatus !== 'success' || enteringExam"
                :loading="enteringExam"
                @click="goToExam"
              >
                进入考试
              </el-button>

              <el-divider>或</el-divider>

              <el-button
                type="info"
                size="large"
                plain
                :loading="enteringExam"
                :disabled="enteringExam"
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
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { runStudentFaceVerifyWorkflow, startStudentExam } from '@/api/admin'

const route = useRoute()
const router = useRouter()

const COZE_TUNNEL_KEY = 'coze_tunnel_url'

const videoRef = ref(null)
const streamRef = ref(null)
const cameraReady = ref(false)
const cameraError = ref('')
/** idle | countdown | checking | success | fail */
const verifyStatus = ref('idle')
const countdown = ref(0)
/** 调用开考接口并跳转答题页进行中 */
const enteringExam = ref(false)

const tunnelUrlPresent = computed(() => {
  try {
    const v = localStorage.getItem(COZE_TUNNEL_KEY)
    return typeof v === 'string' && v.trim().length > 0
  } catch {
    return false
  }
})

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
    streamRef.value.getTracks().forEach((track) => track.stop())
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
  return canvas.toDataURL('image/jpeg', 0.92)
}

/**
 * 从后端返回的 Coze 工作流 body（字符串或已解析对象）中取出 data 内的 onePeople / samePeople。
 * 兼容 data 为嵌套 JSON 字符串的情况。
 */
function extractFaceWorkflowFlags(workflowBody) {
  let root = workflowBody
  if (typeof root === 'string') {
    const t = root.trim()
    if (!t) return null
    try {
      root = JSON.parse(t)
    } catch {
      return null
    }
  }
  if (!root || typeof root !== 'object') return null

  let inner = root.data ?? root.result ?? root.output
  if (typeof inner === 'string') {
    const s = inner.trim()
    if (!s) return null
    try {
      inner = JSON.parse(s)
    } catch {
      return null
    }
  }
  if (!inner || typeof inner !== 'object') return null

  const onePeople = inner.onePeople
  const samePeople = inner.samePeople
  return { onePeople, samePeople }
}

const runCountdownThenCaptureAndSubmit = async () => {
  const tunnelUrl = (() => {
    try {
      return localStorage.getItem(COZE_TUNNEL_KEY) || ''
    } catch {
      return ''
    }
  })().trim()

  if (!tunnelUrl) {
    ElMessage.error('缺少隧道地址，请通过系统启动流程写入 coze_tunnel_url')
    verifyStatus.value = 'idle'
    return
  }

  verifyStatus.value = 'countdown'
  countdown.value = 3
  await new Promise((resolve) => {
    const timer = setInterval(() => {
      countdown.value -= 1
      if (countdown.value <= 0) {
        clearInterval(timer)
        resolve()
      }
    }, 1000)
  })
  countdown.value = 0

  const image = captureImageDataUrl()
  if (!image) {
    verifyStatus.value = 'fail'
    ElMessage.error('无法从摄像头获取图像，请重试')
    return
  }

  verifyStatus.value = 'checking'

  const apiUrl = '/api/student/face-verify/workflow'
  const requestPayload = {
    coze_tunnel_url: tunnelUrl,
    image
  }
  console.log('[Coze face workflow] request → (后端组 work1 参数：name + face_image_url + coze_tunnel_url)', {
    url: apiUrl,
    method: 'POST',
    headers: { Authorization: 'Bearer <登录 token>' },
    body: {
      coze_tunnel_url: tunnelUrl,
      image: `[JPEG Data URL, length=${image.length}]`
    }
  })

  try {
    const res = await runStudentFaceVerifyWorkflow(requestPayload)
    const text =
      typeof res.data === 'string'
        ? res.data
        : res.data != null
          ? JSON.stringify(res.data)
          : ''
    console.log('[Coze face workflow] HTTP', 200, 'OK (经后端)')
    console.log('[Coze face workflow] body(raw)', text)
    let cozeRoot = null
    try {
      cozeRoot = JSON.parse(text)
      console.log('[Coze face workflow] body(JSON)', cozeRoot)
    } catch {
      console.log('[Coze face workflow] body 非 JSON，仅见 raw')
    }

    const resetToRetry = () => {
      verifyStatus.value = 'idle'
    }

    if (
      cozeRoot &&
      typeof cozeRoot === 'object' &&
      'code' in cozeRoot &&
      cozeRoot.code !== 0 &&
      cozeRoot.code !== 200
    ) {
      resetToRetry()
      ElMessage.error('工作流执行异常，请稍后重试')
      return
    }

    const flags = extractFaceWorkflowFlags(cozeRoot ?? text)
    if (!flags || typeof flags.onePeople === 'undefined' || typeof flags.samePeople === 'undefined') {
      resetToRetry()
      ElMessage.error('未识别到人脸检测结果，请重试或联系管理员')
      return
    }

    if (flags.onePeople !== true) {
      resetToRetry()
      ElMessage.warning('学生摄像头内只能包含考生一人')
      return
    }

    if (flags.samePeople !== true) {
      resetToRetry()
      ElMessage.warning('考生考试必须本人参与，若有问题可询问监考教师')
      return
    }

    verifyStatus.value = 'success'
    ElMessage.success('身份检测通过，可以进入考试')
  } catch (err) {
    console.error('face verify workflow error:', err)
    verifyStatus.value = 'idle'
    ElMessage.error(err?.message || '人脸认证请求失败，请确认后端已启动且 Coze 服务可用')
  }
}

const handleStartVerify = async () => {
  if (!cameraReady.value) {
    ElMessage.warning('摄像头尚未就绪')
    return
  }
  if (!tunnelUrlPresent.value) {
    ElMessage.warning('请先在本地存储中写入 coze_tunnel_url（使用 start-all 或 tunnel-bridge）')
    return
  }
  await runCountdownThenCaptureAndSubmit()
}

/** 与考试信息页「开始考试」对齐：在此刻调用后端开考，再进入答题页，剩余时间从此时起算 */
const startExamSessionAndGoPreview = async () => {
  const examId = route.params.id
  if (!examId) {
    ElMessage.error('缺少考试 ID')
    return
  }
  if (enteringExam.value) return
  enteringExam.value = true
  try {
    await startStudentExam(examId)
    await router.push({
      name: 'ExamPreview',
      params: { id: examId }
    })
  } catch (err) {
    console.error('startStudentExam error:', err)
    ElMessage.error(err?.message || '进入考试失败，请重试')
  } finally {
    enteringExam.value = false
  }
}

const goToExam = async () => {
  if (verifyStatus.value !== 'success') {
    ElMessage.warning('请先完成身份检测，或点击下方「跳过验证」')
    return
  }
  await startExamSessionAndGoPreview()
}

const skipVerify = async () => {
  await startExamSessionAndGoPreview()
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

.tunnel-alert {
  margin-bottom: 16px;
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

.countdown-overlay {
  flex-direction: column;
  gap: 8px;
  background: rgba(15, 23, 42, 0.72);
}

.countdown-num {
  font-size: 72px;
  font-weight: 800;
  line-height: 1;
  color: #fff;
  font-variant-numeric: tabular-nums;
}

.countdown-hint {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.88);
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
