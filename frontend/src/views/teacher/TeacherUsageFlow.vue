<template>
  <div class="usage-flow-page">
    <div class="page-intro">
      <h1 class="page-title">使用流程</h1>
      <p class="page-desc">
        按下列顺序完成从<strong>建课</strong>到<strong>阅卷提交</strong>的全流程。配图在
        <code>public/pic/</code>：<code>1.png</code>～<code>5.png</code> 对应步骤①～⑤；步骤⑥无配图与扩展说明；步骤⑦～⑩依次使用
        <code>6.png</code>～<code>9.png</code>。
      </p>
    </div>

    <el-card class="flow-card" shadow="never">
      <template #header>
        <span class="card-head-title">关键操作说明</span>
      </template>
      <div class="flow-detail-list">
        <div
          v-for="item in detailFlowItems"
          :key="item.slotId"
          class="flow-detail-block"
          :class="{ 'flow-detail-block--compact': item.compact }"
          :id="item.compact ? item.slotId : undefined"
        >
          <div class="flow-detail-head">
            <span class="flow-detail-no">{{ item.stepNo }}</span>
            <div class="flow-detail-head-text">
              <div class="flow-detail-title-row">
                <span class="flow-detail-module">{{ item.module }}</span>
                <span class="flow-detail-sep">·</span>
                <span class="flow-detail-focus">{{ item.focus }}</span>
              </div>
              <p v-if="item.purpose" class="flow-detail-purpose">{{ item.purpose }}</p>
              <el-button
                v-if="item.path"
                type="primary"
                link
                class="flow-detail-link"
                @click="goFlowStep(item.path)"
              >
                打开{{ item.linkLabel }}
                <el-icon class="flow-step-arrow"><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
          <div
            v-if="!item.compact"
            :id="item.slotId"
            :class="[
              'flow-screenshot-slot',
              item.picFile ? 'flow-screenshot-slot--filled' : 'flow-screenshot-slot--note-only'
            ]"
            :role="item.picFile ? 'img' : undefined"
            :aria-label="item.picFile ? item.focus : undefined"
          >
            <img
              v-if="item.picFile"
              class="flow-slot-img"
              :src="`/pic/${item.picFile}`"
              :alt="item.focus"
              loading="lazy"
            />
            <p v-if="item.slotCaption" class="slot-caption" :class="{ 'slot-caption--muted': !item.picFile }">
              {{ item.slotCaption }}
            </p>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ArrowRight } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const goFlowStep = (path) => {
  router.push(path)
}

const detailFlowItems = [
  {
    stepNo: '①',
    module: '课程管理',
    focus: '「新建课程」按钮',
    purpose:
      '先创建课程并关联授课班级，后续题库、组卷、考试都会按课程维度组织；没有课程则无法正常挂载试题与试卷。',
    path: '/teacher/course-management',
    linkLabel: '课程管理',
    slotId: 'teacher-usage-flow-slot-course-new',
    picFile: '1.png',
    slotCaption: '上图：课程列表中的「新建课程」或新建弹窗。'
  },
  {
    stepNo: '②',
    module: '题库管理',
    focus: '「新建题目」与「导入题库」',
    purpose:
      '在对应课程下补充试题：可逐题「新建题目」，也可批量「导入题库」（Excel 等）。题库是组卷的唯一素材来源。',
    path: '/teacher/question-bank',
    linkLabel: '题库管理',
    slotId: 'teacher-usage-flow-slot-question-create-import',
    picFile: '2.png',
    slotCaption: '上图：新建题目、导入题库等入口。'
  },
  {
    stepNo: '③',
    module: '组卷管理',
    focus: '「自动组卷」与「手动组卷」',
    purpose:
      '自动组卷按规则快速生成试卷；手动组卷可逐题挑选。二者生成的是「试卷」实体，供创建考试时选用。',
    path: '/teacher/exam-grouping',
    linkLabel: '组卷管理',
    slotId: 'teacher-usage-flow-slot-paper-auto-manual',
    picFile: '3.png',
    slotCaption: '上图：智能/自动组卷与手动组卷相关入口。'
  },
  {
    stepNo: '④',
    module: '考试管理',
    focus: '「创建考试」',
    purpose:
      '在考试管理中选择刚生成的试卷、参考班级与考试时间窗口等，保存后学生端才会出现这场考试。',
    path: '/teacher/exam-management',
    linkLabel: '考试管理',
    slotId: 'teacher-usage-flow-slot-exam-create',
    picFile: '4.png',
    slotCaption: '上图：创建考试入口或表单关键区域。'
  },
  {
    stepNo: '⑤',
    module: '考试管理',
    focus: '「开始考试」',
    purpose:
      '考试到达计划开始时间后，由教师在考试管理中点击「开始考试」，学生方可进入答题（具体以系统按钮文案为准）。',
    path: '/teacher/exam-management',
    linkLabel: '考试管理',
    slotId: 'teacher-usage-flow-slot-exam-start',
    picFile: '5.png',
    slotCaption: '上图：列表中的「开始考试」或确认操作。'
  },
  {
    stepNo: '⑥',
    module: '考试进行中',
    focus: '等待考试结束',
    compact: true,
    slotId: 'teacher-usage-flow-slot-exam-wait-end'
  },
  {
    stepNo: '⑦',
    module: '考试管理',
    focus: '「结束考试」',
    purpose:
      '到达结束条件后点击「结束考试」，统一终止本场答题窗口，避免个别学生延迟提交影响阅卷节奏。',
    path: '/teacher/exam-management',
    linkLabel: '考试管理',
    slotId: 'teacher-usage-flow-slot-exam-end',
    picFile: '6.png',
    slotCaption: '上图：「结束考试」按钮或确认对话框。'
  },
  {
    stepNo: '⑧',
    module: '批改试卷',
    focus: '进入阅卷',
    purpose:
      '在批改试卷（成绩分析）入口选择考试与学生，打开阅卷界面，查看客观题结果并处理主观题。',
    path: '/teacher/score-analysis',
    linkLabel: '批改试卷',
    slotId: 'teacher-usage-flow-slot-grading-list',
    picFile: '7.png',
    slotCaption: '上图：批改列表中选择考试/进入阅卷的入口。'
  },
  {
    stepNo: '⑨',
    module: '批改试卷',
    focus: '「AI 判卷」',
    purpose:
      '对支持的主观题可触发 AI 判卷辅助生成得分与评语，教师可在基础上微调，减轻重复劳动。',
    path: '/teacher/score-analysis',
    linkLabel: '批改试卷',
    slotId: 'teacher-usage-flow-slot-grading-ai',
    picFile: '8.png',
    slotCaption: '上图：阅卷页中的「AI 判卷」或同类按钮。'
  },
  {
    stepNo: '⑩',
    module: '批改试卷',
    focus: '「提交批改结果」',
    purpose:
      '确认各题得分与总分后提交批改结果，成绩才会对学生生效并进入统计；未提交则视为阅卷未完成。',
    path: '/teacher/score-analysis',
    linkLabel: '批改试卷',
    slotId: 'teacher-usage-flow-slot-grading-submit',
    picFile: '9.png',
    slotCaption: '上图：提交整份阅卷结果的主按钮。'
  }
]
</script>

<style scoped>
.usage-flow-page {
  padding: 18px;
  background: transparent;
  min-height: calc(100vh - 60px);
}

.page-intro {
  margin-bottom: 18px;
}

.page-title {
  margin: 0 0 10px;
  font-size: 22px;
  color: rgba(15, 23, 42, 0.92);
}

.page-desc {
  margin: 0;
  font-size: 14px;
  color: rgba(15, 23, 42, 0.72);
  line-height: 1.65;
}

.page-desc code {
  font-size: 12px;
  padding: 1px 6px;
  border-radius: 4px;
  background: rgba(37, 99, 235, 0.08);
  color: #1d4ed8;
}

.flow-card {
  border-radius: 14px;
  border: 1px solid rgba(17, 24, 39, 0.08);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(14px);
}

.card-head-title {
  font-weight: 600;
  font-size: 15px;
  color: rgba(15, 23, 42, 0.92);
}

.flow-detail-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.flow-detail-block {
  padding-bottom: 20px;
  border-bottom: 1px dashed rgba(17, 24, 39, 0.1);
}

.flow-detail-block:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.flow-detail-block--compact {
  padding-bottom: 12px;
}

.flow-detail-block--compact .flow-detail-head {
  margin-bottom: 0;
}

.flow-detail-head {
  display: flex;
  gap: 12px;
  margin-bottom: 10px;
}

.flow-detail-no {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.flow-detail-head-text {
  flex: 1;
  min-width: 0;
}

.flow-detail-title-row {
  font-size: 15px;
  font-weight: 600;
  color: rgba(15, 23, 42, 0.92);
  margin-bottom: 6px;
  line-height: 1.35;
}

.flow-detail-module {
  color: rgb(37, 99, 235);
}

.flow-detail-sep {
  margin: 0 6px;
  color: rgba(15, 23, 42, 0.35);
  font-weight: 400;
}

.flow-detail-focus {
  font-weight: 600;
}

.flow-detail-purpose {
  margin: 0 0 6px;
  font-size: 13px;
  color: rgba(15, 23, 42, 0.68);
  line-height: 1.6;
}

.flow-detail-link {
  padding: 0;
  height: auto;
}

.flow-step-arrow {
  vertical-align: middle;
  margin-left: 2px;
}

.flow-screenshot-slot {
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.flow-screenshot-slot--filled {
  padding: 12px;
  border: 1px solid rgba(17, 24, 39, 0.1);
  background: rgba(255, 255, 255, 0.96);
  max-width: min(100%, 420px);
  align-self: flex-start;
}

.flow-screenshot-slot--note-only {
  padding: 14px 14px 16px;
  border: 1px dashed rgba(15, 23, 42, 0.2);
  background: rgba(15, 23, 42, 0.03);
}

.flow-slot-img {
  display: block;
  width: auto;
  height: auto;
  max-width: 100%;
  max-height: clamp(120px, 28vh, 260px);
  object-fit: contain;
  border-radius: 8px;
  border: 1px solid rgba(17, 24, 39, 0.08);
}

.slot-caption {
  margin: 0;
  font-size: 12px;
  color: rgba(15, 23, 42, 0.55);
  line-height: 1.45;
  max-width: 520px;
}

.slot-caption--muted {
  color: rgba(15, 23, 42, 0.48);
}
</style>
