<template>
  <RoleShell code="NEPS" title="公众监督员端" description="公众参与监督，共筑清朗环境。" login-path="/neps/login" style="--bg-image: url('/images/huanbao2.png')">
    <el-tabs v-model="activeTab" class="module-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="登录" name="login">
        <LoginPanel title="监督员登录" icon="fa-solid fa-user" account-label="手机号" account-placeholder="请输入手机号" phone :loading="loginLoading" @submit="handleLogin">
          <template #extra>
            <el-form-item>
              <el-button link type="primary" @click="router.push('/neps/register')">还没有账号？去注册</el-button>
            </el-form-item>
          </template>
        </LoginPanel>
      </el-tab-pane>

      <el-tab-pane label="注册" name="register">
        <el-card class="form-card" shadow="hover">
          <template #header><div class="card-header"><i class="fa-solid fa-id-card"></i><span>监督员注册</span></div></template>
          <el-form ref="registerRef" :model="registerForm" :rules="registerRules" label-position="top" class="compact-form">
            <el-form-item label="手机号" prop="phone"><el-input v-model.trim="registerForm.phone" /></el-form-item>
            <el-form-item label="密码" prop="password"><el-input v-model.trim="registerForm.password" type="password" show-password /></el-form-item>
            <el-form-item label="真实姓名" prop="realName"><el-input v-model.trim="registerForm.realName" /></el-form-item>
            <el-form-item label="年龄" prop="age"><el-input-number v-model="registerForm.age" :min="1" :max="120" /></el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="registerForm.gender"><el-radio-button label="男" /><el-radio-button label="女" /></el-radio-group>
            </el-form-item>
            <el-form-item label-width="0" style="margin-top: 14px; margin-bottom: 0 !important;">
              <el-button type="primary" :loading="registerLoading" style="width: 180px; margin: 0 auto;" @click="handleRegister">注册</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="提交监督信息" name="feedback" :disabled="!session.token">
        <el-card class="form-card" shadow="hover">
          <template #header><div class="card-header"><i class="fa-solid fa-cloud-sun-rain"></i><span>提交监督信息</span></div></template>
          <el-form ref="feedbackRef" :model="feedbackForm" :rules="feedbackRules" label-position="top">
            <el-form-item label="省市" required>
              <RegionSelector v-model:province="feedbackForm.province" v-model:city="feedbackForm.city" />
            </el-form-item>
            <el-form-item label="具体地址" prop="detailAddress"><el-input v-model.trim="feedbackForm.detailAddress" /></el-form-item>
            <el-form-item label="预估AQI等级" prop="estimateAqiLevel">
              <el-select v-model="feedbackForm.estimateAqiLevel" placeholder="请选择等级" style="width: 100%;">
                <el-option v-for="item in AQI_LEVELS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="空气质量描述" prop="airDesc"><el-input v-model.trim="feedbackForm.airDesc" type="textarea" :rows="4" /></el-form-item>
            <el-form-item label-width="0" style="margin-top: 24px;">
              <el-button type="primary" :loading="feedbackLoading" style="width: 180px; margin: 0 auto;" @click="handleSubmitFeedback">提交反馈</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的历史反馈" name="history" :disabled="!session.token">
        <el-card shadow="hover">
          <template #header><div class="list-header"><span><i class="fa-solid fa-clock-rotate-left"></i> 我的历史反馈</span><el-button type="primary" plain @click="loadHistory">刷新</el-button></div></template>
          <el-table :data="history" v-loading="historyLoading" empty-text="暂无反馈记录">
            <el-table-column prop="createTime" label="时间" width="150"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
            <el-table-column label="地区" width="120"><template #default="{ row }">{{ row.province }} {{ row.city }}</template></el-table-column>
            <el-table-column prop="detailAddress" label="具体地址" min-width="130" />
            <el-table-column label="预估等级" width="90"><template #default="{ row }"><AqiTag :value="row.estimateAqiLevel" /></template></el-table-column>
            <el-table-column label="状态" width="90"><template #default="{ row }"><AqiTag type="status" :value="row.status" /></template></el-table-column>
            <el-table-column prop="airDesc" label="描述" min-width="150" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </RoleShell>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AqiTag from '@/components/AqiTag.vue'
import LoginPanel from '@/components/LoginPanel.vue'
import RegionSelector from '@/components/RegionSelector.vue'
import RoleShell from '@/components/RoleShell.vue'
import { supervisorLogin, supervisorRegister } from '@/api/auth'
import { getMyFeedback, submitFeedback } from '@/api/supervisor'
import { getSession, ROLES, setSession } from '@/utils/auth'
import { AQI_LEVELS, formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const session = computed(() => getSession())
const activeTab = ref(tabFromRoute(route.path))
const loginLoading = ref(false)
const registerLoading = ref(false)
const feedbackLoading = ref(false)
const historyLoading = ref(false)
const history = ref([])
const registerRef = ref(null)
const feedbackRef = ref(null)

const registerForm = reactive({ phone: '', password: '', realName: '', age: 18, gender: '男' })
const feedbackForm = reactive({ province: '', city: '', detailAddress: '', estimateAqiLevel: 2, airDesc: '' })

const phoneRule = { pattern: /^1[3-9]\d{9}$/, message: '请输入正确手机号', trigger: 'blur' }
const registerRules = {
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, phoneRule],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}
const feedbackRules = {
  detailAddress: [{ required: true, message: '请输入具体地址', trigger: 'blur' }],
  estimateAqiLevel: [{ required: true, message: '请选择预估等级', trigger: 'change' }],
  airDesc: [{ required: true, message: '请输入空气质量描述', trigger: 'blur' }]
}

watch(() => route.path, path => {
  activeTab.value = tabFromRoute(path)
  if (activeTab.value === 'history' && session.value.token) loadHistory()
}, { immediate: true })

function tabFromRoute(path) {
  if (path.includes('/register')) return 'register'
  if (path.includes('/feedback')) return 'feedback'
  if (path.includes('/history')) return 'history'
  return 'login'
}

function handleTabChange(name) {
  const pathMap = { login: '/neps/login', register: '/neps/register', feedback: '/neps/feedback', history: '/neps/history' }
  router.push(pathMap[name])
}

async function handleLogin({ account, password }) {
  loginLoading.value = true
  try {
    const res = await supervisorLogin({ phone: account, password })
    const user = res.data
    setSession({ token: user.token, role: ROLES.SUPERVISOR, userId: user.id, userName: user.name })
    ElMessage.success('登录成功')
    router.push('/neps/feedback').then(() => {
      window.location.reload()
    })
  } finally {
    loginLoading.value = false
  }
}

async function handleRegister() {
  await registerRef.value.validate()
  registerLoading.value = true
  try {
    await supervisorRegister(registerForm)
    ElMessage.success('注册成功，请登录')
    // 清空注册表单数据与校验状态
    Object.assign(registerForm, { phone: '', password: '', realName: '', age: 18, gender: '男' })
    if (registerRef.value) {
      registerRef.value.resetFields()
    }
    // 跳转至登录页面
    router.push('/neps/login')
  } finally {
    registerLoading.value = false
  }
}

async function handleSubmitFeedback() {
  if (!feedbackForm.province || !feedbackForm.city) {
    ElMessage.warning('请选择省市')
    return
  }
  await feedbackRef.value.validate()
  feedbackLoading.value = true
  try {
    await submitFeedback({ ...feedbackForm, supervisorId: Number(session.value.userId) })
    ElMessage.success('反馈已提交')
    feedbackForm.detailAddress = ''
    feedbackForm.airDesc = ''
    await loadHistory()
    router.push('/neps/history')
  } finally {
    feedbackLoading.value = false
  }
}

async function loadHistory() {
  if (!session.value.userId) return
  historyLoading.value = true
  try {
    const res = await getMyFeedback(session.value.userId)
    history.value = res.data || []
  } finally {
    historyLoading.value = false
  }
}
</script>
