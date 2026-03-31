<template>
  <div class="ip-access-page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>考试 IP 访问控制</span>
          <el-button type="primary" @click="openDialog()">新增规则</el-button>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
        title="说明"
      >
        <template #default>
          <p><strong>白名单</strong>：只要存在任意一条启用的白名单，学生仅允许从匹配的 IP / 网段参加、继续考试（适合强制机房网段）。</p>
          <p><strong>黑名单</strong>：匹配的 IP / 网段将被拒绝（在白名单校验之后执行）。</p>
          <p><strong>会话绑定</strong>：学生首次点击「开始考试」时记录客户端 IP，之后在答题、保存、提交、拉取试卷时须为同一 IP，防止机房代开后异地续考。</p>
          <p>支持 IPv4 单地址（如 <code>10.0.0.50</code>）或 CIDR（如 <code>10.0.0.0/24</code>）。</p>
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="list" border stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">
            <el-tag :type="row.ruleType === 'WHITELIST' ? 'success' : 'danger'">
              {{ row.ruleType === 'WHITELIST' ? '白名单' : '黑名单' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cidrOrIp" label="IP / 网段" min-width="160" />
        <el-table-column prop="description" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="启用" width="90">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" @change="() => quickToggle(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑规则' : '新增规则'"
      width="520px"
      destroy-on-close
      @closed="onDialogClosed"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="类型" prop="ruleType">
          <el-select v-model="form.ruleType" placeholder="请选择" style="width: 100%">
            <el-option label="白名单" value="WHITELIST" />
            <el-option label="黑名单" value="BLACKLIST" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP / 网段" prop="cidrOrIp">
          <el-input v-model="form.cidrOrIp" placeholder="例：192.168.10.0/24 或 10.0.0.50" />
        </el-form-item>
        <el-form-item label="备注" prop="description">
          <el-input v-model="form.description" type="textarea" rows="2" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getIpAccessRules,
  createIpAccessRule,
  updateIpAccessRule,
  deleteIpAccessRule
} from '@/api/admin'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const form = reactive({
  ruleType: 'WHITELIST',
  cidrOrIp: '',
  description: '',
  sortOrder: 0,
  enabled: true
})

const rules = {
  ruleType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  cidrOrIp: [{ required: true, message: '请填写 IP 或网段', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getIpAccessRules()
    if (res.code === 200) {
      list.value = res.data || []
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  if (row) {
    editingId.value = row.id
    form.ruleType = row.ruleType
    form.cidrOrIp = row.cidrOrIp
    form.description = row.description || ''
    form.sortOrder = row.sortOrder ?? 0
    form.enabled = row.enabled !== false
  } else {
    editingId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

const resetForm = () => {
  form.ruleType = 'WHITELIST'
  form.cidrOrIp = ''
  form.description = ''
  form.sortOrder = 0
  form.enabled = true
}

const onDialogClosed = () => {
  editingId.value = null
  resetForm()
}

const submit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  saving.value = true
  try {
    if (editingId.value) {
      const res = await updateIpAccessRule(editingId.value, { ...form })
      if (res.code === 200) {
        ElMessage.success('已保存')
        dialogVisible.value = false
        load()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } else {
      const res = await createIpAccessRule({ ...form })
      if (res.code === 200) {
        ElMessage.success('已创建')
        dialogVisible.value = false
        load()
      } else {
        ElMessage.error(res.message || '创建失败')
      }
    }
  } finally {
    saving.value = false
  }
}

const quickToggle = async (row) => {
  try {
    const res = await updateIpAccessRule(row.id, { enabled: row.enabled })
    if (res.code === 200) {
      ElMessage.success('已更新')
    } else {
      row.enabled = !row.enabled
      ElMessage.error(res.message || '更新失败')
    }
  } catch {
    row.enabled = !row.enabled
    ElMessage.error('更新失败')
  }
}

const remove = (row) => {
  ElMessageBox.confirm('确定删除该规则？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await deleteIpAccessRule(row.id)
      if (res.code === 200) {
        ElMessage.success('已删除')
        load()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.ip-access-page {
  padding: 0;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
