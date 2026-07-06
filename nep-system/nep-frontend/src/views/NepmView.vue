<template>
  <RoleShell class="nepm-shell" code="NEPM" title="系统管理端" description="公众数据统筹管理，监督任务科学指派。" login-path="/nepm/login" style="--bg-image: url('/images/huanbao2.png')">
    <LoginPanel v-if="activeMenu === 'login'" title="管理员登录" icon="fa-solid fa-user-shield" account-label="登录编码" account-placeholder="例如 ADMIN001" :loading="loginLoading" @submit="handleLogin" />

    <el-container v-else class="admin-layout">
      <el-aside width="220px">
        <el-menu :default-active="activeMenu" class="admin-menu" @select="handleMenuSelect">
          <el-menu-item index="feedback"><i class="fa-solid fa-inbox"></i><span>公众监督数据管理</span></el-menu-item>
          <el-menu-item index="aqi"><i class="fa-solid fa-vial"></i><span>确认AQI数据管理</span></el-menu-item>
          <el-menu-item index="stat"><i class="fa-solid fa-chart-pie"></i><span>统计数据管理</span></el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <section v-show="activeMenu === 'feedback'">
          <el-card shadow="hover">
            <template #header><div class="list-header"><span><i class="fa-solid fa-inbox"></i> 公众监督反馈</span><el-button type="primary" @click="loadFeedback">查询</el-button></div></template>
            <div class="toolbar">
              <RegionSelector v-model:province="feedbackQuery.province" v-model:city="feedbackQuery.city" />
              <el-select v-model="feedbackQuery.status" placeholder="状态" clearable>
                <el-option label="待指派" :value="0" /><el-option label="已指派" :value="1" /><el-option label="已完成" :value="2" />
              </el-select>
              <el-button @click="resetFeedbackQuery">重置</el-button>
            </div>
            <el-table :data="feedbackPage.records" v-loading="feedbackLoading" empty-text="暂无反馈数据">
              <el-table-column prop="id" label="编号" width="50" />
              <el-table-column prop="supervisorName" label="监督员" width="80" />
              <el-table-column label="地区" width="110"><template #default="{ row }">{{ row.province }} {{ row.city }}</template></el-table-column>
              <el-table-column prop="detailAddress" label="地址" min-width="120" />
              <el-table-column label="预估等级" width="90"><template #default="{ row }"><AqiTag :value="row.estimateAqiLevel" /></template></el-table-column>
              <el-table-column label="状态" width="90"><template #default="{ row }"><AqiTag type="status" :value="row.status" /></template></el-table-column>
              <el-table-column prop="gridWorkerName" label="网格员" width="80" />
              <el-table-column label="创建时间" width="140"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
              <el-table-column label="操作" width="110">
                <template #default="{ row }">
                  <el-button link type="primary" @click="openFeedbackDetail(row.id)">详情</el-button>
                  <el-button link type="success" :disabled="row.status === 2" @click="openAssign(row)">指派</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination class="pagination" layout="total, sizes, prev, pager, next" :total="feedbackPage.total" v-model:current-page="feedbackQuery.current" v-model:page-size="feedbackQuery.size" @current-change="loadFeedback" @size-change="loadFeedback" />
          </el-card>
        </section>

        <section v-show="activeMenu === 'aqi'">
          <el-card shadow="hover">
            <template #header><div class="list-header"><span><i class="fa-solid fa-vial"></i> 实测 AQI 数据</span><el-button type="primary" @click="loadAqi">查询</el-button></div></template>
            <div class="toolbar">
              <RegionSelector v-model:province="aqiQuery.province" v-model:city="aqiQuery.city" />
              <el-select v-model="aqiQuery.isExceed" placeholder="是否超标" clearable>
                <el-option label="超标" :value="true" /><el-option label="达标" :value="false" />
              </el-select>
              <el-button @click="resetAqiQuery">重置</el-button>
            </div>
            <el-table :data="aqiPage.records" v-loading="aqiLoading" empty-text="暂无 AQI 数据">
              <el-table-column prop="id" label="编号" width="50" />
              <el-table-column label="地区" width="110"><template #default="{ row }">{{ row.province }} {{ row.city }}</template></el-table-column>
              <el-table-column prop="gridWorkerName" label="网格员" width="80" />
              <el-table-column label="SO2" width="70"><template #default="{ row }"><AqiTag :value="row.so2Level" /></template></el-table-column>
              <el-table-column label="CO" width="70"><template #default="{ row }"><AqiTag :value="row.coLevel" /></template></el-table-column>
              <el-table-column label="PM2.5" width="80"><template #default="{ row }"><AqiTag :value="row.pm25Level" /></template></el-table-column>
              <el-table-column label="综合" width="70"><template #default="{ row }"><AqiTag :value="row.aqiLevel" /></template></el-table-column>
              <el-table-column label="状态" width="70"><template #default="{ row }"><AqiTag type="exceed" :value="row.isExceed" /></template></el-table-column>
              <el-table-column label="检测时间" width="140"><template #default="{ row }">{{ formatDateTime(row.createTime) }}</template></el-table-column>
              <el-table-column label="操作" width="70"><template #default="{ row }"><el-button link type="primary" @click="openAqiDetail(row.id)">详情</el-button></template></el-table-column>
            </el-table>
            <el-pagination class="pagination" layout="total, sizes, prev, pager, next" :total="aqiPage.total" v-model:current-page="aqiQuery.current" v-model:page-size="aqiQuery.size" @current-change="loadAqi" @size-change="loadAqi" />
          </el-card>
        </section>

        <section v-show="activeMenu === 'stat'">
          <div class="stat-grid">
            <el-card class="stat-card" shadow="hover"><span>总检测数</span><strong>{{ stats.realtime.totalCount || 0 }}</strong></el-card>
            <el-card class="stat-card" shadow="hover"><span>良好数</span><strong>{{ stats.realtime.goodCount || 0 }}</strong></el-card>
            <el-card class="stat-card danger" shadow="hover"><span>超标数</span><strong>{{ stats.realtime.exceedCount || 0 }}</strong></el-card>
            <el-card class="stat-card" shadow="hover"><span>城市覆盖率</span><strong>{{ stats.coverage.cityCoverageRate || 0 }}%</strong></el-card>
          </div>
          <div class="chart-grid" v-loading="statLoading">
            <el-card shadow="hover"><template #header>省分组超标</template><div ref="provinceChartRef" class="chart-box"></div></el-card>
            <el-card shadow="hover"><template #header>AQI 分布</template><div ref="distributionChartRef" class="chart-box"></div></el-card>
            <el-card shadow="hover"><template #header>近 12 月趋势</template><div ref="trendChartRef" class="chart-box"></div></el-card>
            <el-card shadow="hover"><template #header>网格覆盖率</template><div ref="coverageChartRef" class="chart-box"></div></el-card>
          </div>
        </section>
      </el-main>
    </el-container>

    <el-dialog v-model="feedbackDetailVisible" title="反馈详情" width="720px">
      <el-descriptions v-if="feedbackDetail" :column="2" border>
        <el-descriptions-item label="编号">{{ feedbackDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="状态"><AqiTag type="status" :value="feedbackDetail.status" /></el-descriptions-item>
        <el-descriptions-item label="监督员">{{ feedbackDetail.supervisorName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ feedbackDetail.supervisorPhone }}</el-descriptions-item>
        <el-descriptions-item label="地区">{{ feedbackDetail.province }} {{ feedbackDetail.city }}</el-descriptions-item>
        <el-descriptions-item label="预估等级"><AqiTag :value="feedbackDetail.estimateAqiLevel" /></el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ feedbackDetail.detailAddress }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ feedbackDetail.airDesc }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="assignVisible" title="指派网格员" width="760px">
      <el-alert type="info" show-icon :closable="false" title="可工作网格员按本地优先、同省优先排序；列表为空时请补充网格员或调整区域。" />
      <el-table :data="workers" v-loading="workerLoading" class="assign-table" @row-click="selectedWorker = $event">
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="workCode" label="登录编码" />
        <el-table-column label="区域"><template #default="{ row }">{{ row.province }} {{ row.city }}</template></el-table-column>
        <el-table-column label="推荐"><template #default="{ row }"><el-tag :type="row.city === assignTarget?.city ? 'success' : 'warning'">{{ row.city === assignTarget?.city ? '本地优先' : '异地就近' }}</el-tag></template></el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedWorker" :loading="assignLoading" @click="handleAssign">确认指派</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="aqiDetailVisible" title="AQI 详情" width="680px">
      <el-descriptions v-if="aqiDetail" :column="2" border>
        <el-descriptions-item label="编号">{{ aqiDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="反馈编号">{{ aqiDetail.feedbackId }}</el-descriptions-item>
        <el-descriptions-item label="网格员">{{ aqiDetail.gridWorkerName }}</el-descriptions-item>
        <el-descriptions-item label="状态"><AqiTag type="exceed" :value="aqiDetail.isExceed" /></el-descriptions-item>
        <el-descriptions-item label="SO2"><AqiTag :value="aqiDetail.so2Level" /></el-descriptions-item>
        <el-descriptions-item label="CO"><AqiTag :value="aqiDetail.coLevel" /></el-descriptions-item>
        <el-descriptions-item label="PM2.5"><AqiTag :value="aqiDetail.pm25Level" /></el-descriptions-item>
        <el-descriptions-item label="综合AQI"><AqiTag :value="aqiDetail.aqiLevel" /></el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ aqiDetail.province }} {{ aqiDetail.city }} {{ aqiDetail.detailAddress }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </RoleShell>
</template>

<script setup>
import { nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import AqiTag from '@/components/AqiTag.vue'
import LoginPanel from '@/components/LoginPanel.vue'
import RegionSelector from '@/components/RegionSelector.vue'
import RoleShell from '@/components/RoleShell.vue'
import { adminLogin } from '@/api/auth'
import { assignFeedback, getAqiDetail, getAqiList, getAvailableWorkers, getFeedbackDetail, getFeedbackList } from '@/api/admin'
import { getAllStats } from '@/api/stat'
import { ROLES, setSession } from '@/utils/auth'
import { formatDateTime, normalizePage } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const activeMenu = ref(menuFromRoute(route.path))
const loginLoading = ref(false)
const feedbackLoading = ref(false)
const aqiLoading = ref(false)
const statLoading = ref(false)
const feedbackDetailVisible = ref(false)
const aqiDetailVisible = ref(false)
const assignVisible = ref(false)
const workerLoading = ref(false)
const assignLoading = ref(false)
const feedbackDetail = ref(null)
const aqiDetail = ref(null)
const workers = ref([])
const selectedWorker = ref(null)
const assignTarget = ref(null)
const feedbackPage = reactive({ records: [], total: 0, current: 1, size: 10 })
const aqiPage = reactive({ records: [], total: 0, current: 1, size: 10 })
const feedbackQuery = reactive({ current: 1, size: 10, province: '', city: '', status: '' })
const aqiQuery = reactive({ current: 1, size: 10, province: '', city: '', isExceed: '' })
const stats = reactive({ provinceExceed: [], aqiDistribution: [], aqiTrend: [], realtime: {}, coverage: {} })

const provinceChartRef = ref(null)
const distributionChartRef = ref(null)
const trendChartRef = ref(null)
const coverageChartRef = ref(null)
const charts = []

watch(() => route.path, path => {
  activeMenu.value = menuFromRoute(path)
  if (activeMenu.value === 'feedback') loadFeedback()
  if (activeMenu.value === 'aqi') loadAqi()
  if (activeMenu.value === 'stat') loadStats()
}, { immediate: true })

function menuFromRoute(path) {
  if (path.includes('/feedback')) return 'feedback'
  if (path.includes('/aqi')) return 'aqi'
  if (path.includes('/stat')) return 'stat'
  return path.includes('/login') ? 'login' : 'feedback'
}

function handleMenuSelect(name) {
  const map = { feedback: '/nepm/feedback', aqi: '/nepm/aqi', stat: '/nepm/stat' }
  router.push(map[name])
}

async function handleLogin({ account, password }) {
  loginLoading.value = true
  try {
    const res = await adminLogin({ workCode: account, password })
    const user = res.data
    setSession({ token: user.token, role: ROLES.ADMIN, userId: user.id, userName: user.name })
    ElMessage.success('登录成功')
    router.push('/nepm/feedback').then(() => {
      window.location.reload()
    })
  } finally {
    loginLoading.value = false
  }
}

function applyPage(target, page) { Object.assign(target, normalizePage(page)) }
async function loadFeedback() {
  feedbackLoading.value = true
  try { const res = await getFeedbackList(cleanParams(feedbackQuery)); applyPage(feedbackPage, res.data) } finally { feedbackLoading.value = false }
}
async function loadAqi() {
  aqiLoading.value = true
  try { const res = await getAqiList(cleanParams(aqiQuery)); applyPage(aqiPage, res.data) } finally { aqiLoading.value = false }
}
function cleanParams(params) { return Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v !== null && v !== undefined)) }
function resetFeedbackQuery() { Object.assign(feedbackQuery, { current: 1, size: 10, province: '', city: '', status: '' }); loadFeedback() }
function resetAqiQuery() { Object.assign(aqiQuery, { current: 1, size: 10, province: '', city: '', isExceed: '' }); loadAqi() }

async function openFeedbackDetail(id) {
  const res = await getFeedbackDetail(id)
  feedbackDetail.value = res.data
  feedbackDetailVisible.value = true
}
async function openAqiDetail(id) {
  const res = await getAqiDetail(id)
  aqiDetail.value = res.data
  aqiDetailVisible.value = true
}
async function openAssign(row) {
  assignTarget.value = row
  selectedWorker.value = null
  assignVisible.value = true
  workerLoading.value = true
  try {
    const res = await getAvailableWorkers({ province: row.province, city: row.city })
    workers.value = res.data || []
  } finally { workerLoading.value = false }
}
async function handleAssign() {
  assignLoading.value = true
  try {
    await assignFeedback({ feedbackId: assignTarget.value.id, gridWorkerId: selectedWorker.value.id })
    ElMessage.success('指派成功')
    assignVisible.value = false
    await loadFeedback()
  } finally { assignLoading.value = false }
}

async function loadStats() {
  statLoading.value = true
  try {
    Object.assign(stats, await getAllStats())
    await nextTick()
    renderCharts()
  } finally { statLoading.value = false }
}

function chart(refEl) {
  const instance = echarts.init(refEl.value)
  charts.push(instance)
  return instance
}
function renderCharts() {
  disposeCharts()
  if (!provinceChartRef.value) return
  const provinces = stats.provinceExceed.map(item => item.province)
  chart(provinceChartRef).setOption({ tooltip: { trigger: 'axis' }, legend: {}, grid: { left: 42, right: 20, bottom: 42 }, xAxis: { type: 'category', data: provinces }, yAxis: { type: 'value' }, series: [
    { name: 'SO2', type: 'bar', data: stats.provinceExceed.map(i => i.so2ExceedCount) },
    { name: 'CO', type: 'bar', data: stats.provinceExceed.map(i => i.coExceedCount) },
    { name: 'PM2.5', type: 'bar', data: stats.provinceExceed.map(i => i.pm25ExceedCount) },
    { name: 'AQI', type: 'bar', data: stats.provinceExceed.map(i => i.aqiExceedCount) }
  ] })
  chart(distributionChartRef).setOption({ tooltip: { trigger: 'item' }, legend: { bottom: 0 }, series: [{ name: 'AQI 分布', type: 'pie', radius: ['42%', '70%'], data: stats.aqiDistribution.map(i => ({ name: `等级${i.aqiLevel}`, value: i.count })) }] })
  chart(trendChartRef).setOption({ tooltip: { trigger: 'axis' }, grid: { left: 42, right: 20, bottom: 36 }, xAxis: { type: 'category', data: stats.aqiTrend.map(i => i.month) }, yAxis: { type: 'value' }, series: [{ name: '超标数', type: 'line', smooth: true, data: stats.aqiTrend.map(i => i.exceedCount), areaStyle: {} }] })
  chart(coverageChartRef).setOption({ series: [{ type: 'gauge', min: 0, max: 100, progress: { show: true }, detail: { formatter: '{value}%' }, data: [{ value: Number(stats.coverage.cityCoverageRate || 0), name: '城市覆盖率' }] }] })
}
function disposeCharts() { while (charts.length) charts.pop().dispose() }
function resizeCharts() { charts.forEach(item => item.resize()) }

window.addEventListener('resize', resizeCharts)
onBeforeUnmount(() => { disposeCharts(); window.removeEventListener('resize', resizeCharts) })
</script>
