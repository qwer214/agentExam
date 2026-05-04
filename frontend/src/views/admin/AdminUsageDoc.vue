<template>
  <div class="admin-usage-doc">
    <div class="doc-intro">
      <h1 class="doc-title">流程说明</h1>
      <p class="doc-lead">
        本文说明从<strong>零搭建</strong>到<strong>班级挂上课程</strong>的管理员侧流程，以及后续<strong>教师端考试与阅卷</strong>的衔接顺序。请按阶段依次完成，避免班级、课程、考试数据脱节。
      </p>
    </div>

    <el-card class="doc-card" shadow="never">
      <template #header>
        <span class="card-head">第一阶段：管理员初始化数据</span>
      </template>
      <ol class="doc-steps">
        <li>
          <strong>管理员登录</strong>：使用超级管理员账号进入管理后台。
        </li>
        <li>
          <strong>用户管理</strong>：在「用户管理」中<strong>添加用户</strong>，或通过系统支持的<strong>导入方式</strong>批量导入用户。需提前准备好教师（含班主任）、学生等账号信息，并为其分配正确角色（如教师、学生）。
        </li>
        <li>
          <strong>专业管理</strong>：在「专业管理」中<strong>添加专业</strong>。班级必须归属某一专业，请先完成专业数据。
        </li>
        <li>
          <strong>班级管理</strong>：在「班级管理」中<strong>按专业创建班级</strong>，并在创建或编辑班级时<strong>指定班主任</strong>（班主任一般为教师角色账号，用于后续在教师端创建课程）。
        </li>
      </ol>
    </el-card>

    <el-card class="doc-card" shadow="never">
      <template #header>
        <span class="card-head">第二阶段：班主任创建课程</span>
      </template>
      <ol class="doc-steps" start="5">
        <li>
          <strong>退出管理员，使用班主任账号登录</strong>：班主任使用已分配的教师端账号登录（通常为「教师」角色），进入<strong>教师端</strong>。
        </li>
        <li>
          <strong>课程管理 → 新建课程</strong>：在教师端「课程管理」中创建课程，填写课程代码、名称等信息并保存。后续题库、组卷、考试均会按<strong>课程</strong>维度组织，因此必须先有课程。
        </li>
      </ol>
      <el-alert type="info" :closable="false" show-icon class="doc-tip">
        若班主任与任课教师不是同一人，也可由其他有权限的教师在「课程管理」中创建课程；管理员在下一阶段只需将<strong>已存在的课程</strong>挂到班级即可。
      </el-alert>
    </el-card>

    <el-card class="doc-card" shadow="never">
      <template #header>
        <span class="card-head">第三阶段：管理员将课程加入班级</span>
      </template>
      <ol class="doc-steps" start="7">
        <li>
          <strong>管理员再次登录</strong>：回到管理后台。
        </li>
        <li>
          <strong>班级管理 → 课程管理</strong>：打开「班级管理」，在班级列表中找到目标班级，点击该班级对应的<strong>「课程管理」</strong>入口。
        </li>
        <li>
          在弹出的课程管理界面中，选择<strong>「添加课程」</strong>，从列表中勾选班主任（或其他教师）刚创建的课程，填写学期、学年等要求的信息后保存，完成<strong>班级与课程的关联</strong>。学生端将按班级与课程关系看到对应考试与资源。
        </li>
      </ol>
    </el-card>

    <el-card class="doc-card" shadow="never">
      <template #header>
        <span class="card-head">第四阶段：教师端考试全流程（衔接说明）</span>
      </template>
      <p class="doc-para">
        完成上述三阶段后，<strong>任课教师</strong>（含班主任或命题教师）在教师端按考试业务继续操作即可。教师端侧边栏提供<strong>「使用流程」</strong>页面，内含分步说明与配图（<code>public/pic/</code>），建议教师直接在该页按顺序操作。
      </p>
      <p class="doc-para doc-para--strong">简要顺序如下（与教师端「使用流程」一致）：</p>
      <ol class="doc-steps doc-steps--compact">
        <li>课程管理：新建课程（若尚未创建）。</li>
        <li>题库管理：新建题目或导入题库。</li>
        <li>组卷管理：自动组卷或手动组卷生成试卷。</li>
        <li>考试管理：创建考试并关联试卷、班级与时间窗口。</li>
        <li>考试管理：到达开考条件后点击「开始考试」。</li>
        <li>考试进行中：等待学生提交或到达截止时间（无需频繁操作）。</li>
        <li>考试管理：结束后点击「结束考试」。</li>
        <li>批改试卷：进入阅卷、必要时使用「AI 判卷」辅助。</li>
        <li>批改试卷：确认得分后「提交批改结果」，成绩对学生生效。</li>
      </ol>
      <el-alert type="warning" :closable="false" show-icon class="doc-tip">
        删除课程、修改考试时间等高风险操作前，请确认无进行中的考试或已通知师生，避免影响正在进行的考试。
      </el-alert>
    </el-card>
  </div>
</template>

<style scoped>
.admin-usage-doc {
  padding: 18px 20px 32px;
  max-width: 920px;
}

.doc-intro {
  margin-bottom: 20px;
}

.doc-title {
  margin: 0 0 10px;
  font-size: 22px;
  font-weight: 700;
  color: rgba(15, 23, 42, 0.92);
}

.doc-lead {
  margin: 0;
  font-size: 14px;
  line-height: 1.65;
  color: rgba(15, 23, 42, 0.72);
}

.doc-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: 1px solid rgba(17, 24, 39, 0.08);
}

.doc-card :deep(.el-card__header) {
  padding: 14px 18px;
  border-bottom: 1px solid rgba(17, 24, 39, 0.06);
}

.doc-card :deep(.el-card__body) {
  padding: 18px 20px 20px;
}

.card-head {
  font-weight: 600;
  font-size: 15px;
  color: rgba(15, 23, 42, 0.92);
}

.doc-steps {
  margin: 0;
  padding-left: 22px;
  color: rgba(15, 23, 42, 0.78);
  font-size: 14px;
  line-height: 1.75;
}

.doc-steps li {
  margin-bottom: 10px;
}

.doc-steps li:last-child {
  margin-bottom: 0;
}

.doc-steps--compact li {
  margin-bottom: 6px;
}

.doc-para {
  margin: 0 0 12px;
  font-size: 14px;
  line-height: 1.7;
  color: rgba(15, 23, 42, 0.76);
}

.doc-para--strong {
  font-weight: 600;
  color: rgba(15, 23, 42, 0.88);
}

.doc-para code {
  font-size: 12px;
  padding: 1px 6px;
  border-radius: 4px;
  background: rgba(37, 99, 235, 0.08);
  color: #1d4ed8;
}

.doc-tip {
  margin-top: 14px;
}

.doc-tip :deep(.el-alert__description) {
  font-size: 13px;
  line-height: 1.55;
}
</style>
