<template>
  <RoleShell code="NEPG" title="网格员端" description="履行环保检测职责，精准网格排查。" login-path="/nepg/login" style="--bg-image: url('/images/huanbao2.png')">
    <el-tabs v-model="activeTab" class="module-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="登录" name="login">
        <LoginPanel title="网格员登录" icon="fa-solid fa-helmet-safety" account-label="登录编码" account-placeholder="例如 GW-BJ-001" :loading="loginLoading" @submit="handleLogin" />
      </el-tab-pane>

      <el-tab-pane label="我的任务" name="tasks" :disabled="!session.token">
        <el-card shadow="hover">
          <template #header><div class="list-header"><span><i class="fa-solid fa-list-check"></i> 我的待检测任务</span><el-button type="primary" plain @click="loadTasks">刷新</el-button></div></template>
          <el-table :data="tasks" v-loading="tasksLoading" empty-text="暂无待处理任务">
            <el-table-column prop="createTime" label="反馈时间" width="150"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
            <el-table-column label="网格地址" min-width="160"><template #default="{ row }">{{ row.province }} {{ row.city }} {{ row.detailAddress }}</template></el-table-column>
            <el-table-column label="预估等级" width="90"><template #default="{ row }"><AqiTag :value="row.estimateAqiLevel" /></template></el-table-column>
            <el-table-column prop="airDesc" label="描述" min-width="140" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button link type="primary" @click="openDetail(row.id)">详情</el-button>
                <el-button link type="success" @click="openSubmit(row.id)">提交AQI</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="任务详情" name="detail" :disabled="!session.token">
        <el-card v-loading="detailLoading" shadow="hover">
          <template #header><div class="list-header"><span><i class="fa-solid fa-location-dot"></i> 任务详情</span><el-button @click="router.push('/nepg/tasks')">返回任务列表</el-button></div></template>
          <el-descriptions v-if="taskDetail" :column="2" border>
            <el-descriptions-item label="反馈编号">{{ taskDetail.id }}</el-descriptions-item>
            <el-descriptions-item label="监督员">{{ taskDetail.supervisorName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ taskDetail.supervisorPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="预估等级"><AqiTag :value="taskDetail.estimateAqiLevel" /></el-descriptions-item>
            <el-descriptions-item label="地区">{{ taskDetail.province }} {{ taskDetail.city }}</el-descriptions-item>
            <el-descriptions-item label="指派时间">{{ formatDateTime(taskDetail.assignTime) }}</el-descriptions-item>
            <el-descriptions-item label="详细地址" :span="2">{{ taskDetail.detailAddress }}</el-descriptions-item>
            <el-descriptions-item label="空气描述" :span="2">{{ taskDetail.airDesc }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="请选择任务查看详情" />
          <div class="form-actions" v-if="taskDetail"><el-button type="success" @click="openSubmit(taskDetail.id)">提交实测 AQI</el-button></div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="提交实测AQI" name="submit" :disabled="!session.token">
        <el-card class="form-card" shadow="hover">
          <template #header><div class="card-header"><i class="fa-solid fa-vial-circle-check"></i><span>提交实测 AQI</span></div></template>
          <el-form ref="aqiRef" :model="aqiForm" :rules="aqiRules" label-position="top">
            <el-form-item label="任务编号" prop="feedbackId"><el-input-number v-model="aqiForm.feedbackId" :min="1" style="width: 100%;" /></el-form-item>
            <el-form-item label="SO2 等级" prop="so2Level"><el-select v-model="aqiForm.so2Level" style="width: 100%;"><el-option v-for="item in AQI_LEVELS" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item>
            <el-form-item label="CO 等级" prop="coLevel"><el-select v-model="aqiForm.coLevel" style="width: 100%;"><el-option v-for="item in AQI_LEVELS" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item>
            <el-form-item label="PM2.5 等级" prop="pm25Level"><el-select v-model="aqiForm.pm25Level" style="width: 100%;"><el-option v-for="item in AQI_LEVELS" :key="item.value" :label="item.label" :value="item.value" /></el-select></el-form-item>
            <el-alert type="info" :closable="false" show-icon title="综合 AQI 等级由后端按 MAX(SO2, CO, PM2.5) 自动计算。" style="margin-bottom: 20px;" />
            <el-form-item label-width="0" style="margin-top: 24px; text-align: center; justify-content: center; width: 100%;">
              <el-button type="primary" :loading="submitLoading" style="width: 160px;" @click="handleSubmitAqi">提交实测数据</el-button>
              <el-button style="width: 100px; margin-left: 12px;" @click="router.push('/nepg/tasks')">返回</el-button>
            </el-form-item>
          </el-form>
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
import RoleShell from '@/components/RoleShell.vue'
import { gridLogin } from '@/api/auth'
import { getGridTaskDetail, getGridTasks, submitAqi } from '@/api/grid'
import { getSession, ROLES, setSession } from '@/utils/auth'
import { AQI_LEVELS, formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const session = computed(() => getSession())
const activeTab = ref(tabFromRoute(route.path))
const loginLoading = ref(false)
const tasksLoading = ref(false)
const detailLoading = ref(false)
const submitLoading = ref(false)
const tasks = ref([])
const taskDetail = ref(null)
const aqiRef = ref(null)
const aqiForm = reactive({ feedbackId: null, so2Level: 1, coLevel: 1, pm25Level: 1 })
const aqiRules = {
  feedbackId: [{ required: true, message: '请选择任务', trigger: 'change' }],
  so2Level: [{ required: true, message: '请选择 SO2 等级', trigger: 'change' }],
  coLevel: [{ required: true, message: '请选择 CO 等级', trigger: 'change' }],
  pm25Level: [{ required: true, message: '请选择 PM2.5 等级', trigger: 'change' }]
}

watch(() => route.fullPath, () => {
  activeTab.value = tabFromRoute(route.path)
  const id = route.params.id
  const feedbackId = route.params.feedbackId
  if (activeTab.value === 'tasks' && session.value.token) loadTasks()
  if (activeTab.value === 'detail' && id) loadDetail(id)
  if (activeTab.value === 'submit' && feedbackId) aqiForm.feedbackId = Number(feedbackId)
}, { immediate: true })

function tabFromRoute(path) {
  if (path.includes('/tasks')) return 'tasks'
  if (path.includes('/task/')) return 'detail'
  if (path.includes('/aqi-submit')) return 'submit'
  return 'login'
}

function handleTabChange(name) {
  const map = { login: '/nepg/login', tasks: '/nepg/tasks', detail: '/nepg/tasks', submit: '/nepg/aqi-submit' }
  router.push(map[name])
}

async function handleLogin({ account, password }) {
  loginLoading.value = true
  try {
    const res = await gridLogin({ workCode: account, password })
    const user = res.data
    setSession({ token: user.token, role: ROLES.GRID, userId: user.id, userName: user.name })
    ElMessage.success('登录成功')
    router.push('/nepg/tasks').then(() => {
      window.location.reload()
    })
  } finally {
    loginLoading.value = false
  }
}

async function loadTasks() {
  if (!session.value.userId) return
  tasksLoading.value = true
  try {
    const res = await getGridTasks(session.value.userId)
    tasks.value = res.data || []
  } finally {
    tasksLoading.value = false
  }
}

function openDetail(id) { router.push(`/nepg/task/${id}`) }
function openSubmit(id) { router.push(`/nepg/aqi-submit/${id}`) }

async function loadDetail(id) {
  detailLoading.value = true
  try {
    const res = await getGridTaskDetail(id)
    taskDetail.value = res.data
  } finally {
    detailLoading.value = false
  }
}

async function handleSubmitAqi() {
  await aqiRef.value.validate()
  submitLoading.value = true
  try {
    await submitAqi({ ...aqiForm, gridWorkerId: Number(session.value.userId) })
    ElMessage.success('实测 AQI 已提交')
    await loadTasks()
    router.push('/nepg/tasks')
  } finally {
    submitLoading.value = false
  }
}
</script>
