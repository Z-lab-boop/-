<template>
  <section class="screen-page" style="--bg-image: url('/images/handan.jpg')">
    <div class="screen-container">
      <header class="screen-topbar">
        <div>
          <div class="screen-kicker">NEPV COMMAND SCREEN</div>
          <h1>东软环保公众监督系统 · 可视化大屏</h1>
        </div>
        <div class="screen-meta">
          <span><i class="fa-regular fa-clock"></i> {{ nowText }}</span>
          <el-button type="primary" plain :loading="loading" @click="loadDashboard">
            <i class="fa-solid fa-arrows-rotate"></i> 刷新
          </el-button>
          <el-button type="info" plain @click="goHome">
            <i class="fa-solid fa-house"></i> 返回首页
          </el-button>
        </div>
      </header>

      <div class="screen-kpis">
        <div class="screen-kpi"><span>总检测数</span><strong>{{ stats.realtime.totalCount || 0 }}</strong></div>
        <div class="screen-kpi"><span>良好数</span><strong>{{ stats.realtime.goodCount || 0 }}</strong></div>
        <div class="screen-kpi danger"><span>超标数</span><strong>{{ stats.realtime.exceedCount || 0 }}</strong></div>
        <div class="screen-kpi"><span>城市覆盖率</span><strong>{{ stats.coverage.cityCoverageRate || 0 }}%</strong></div>
      </div>

      <main class="screen-grid" v-loading="loading" element-loading-background="rgba(7, 27, 36, 0.72)">
        <section class="screen-panel screen-panel-main">
          <div class="panel-title"><i class="fa-solid fa-map-location-dot"></i> 省份 AQI 超标排行</div>
          <div ref="rankChartRef" class="screen-chart large"></div>
        </section>
        <section class="screen-panel">
          <div class="panel-title"><i class="fa-solid fa-smog"></i> 污染物超标</div>
          <div ref="pollutantChartRef" class="screen-chart"></div>
        </section>
        <section class="screen-panel">
          <div class="panel-title"><i class="fa-solid fa-chart-pie"></i> AQI 指数分布</div>
          <div ref="distributionChartRef" class="screen-chart"></div>
        </section>
        <section class="screen-panel">
          <div class="panel-title"><i class="fa-solid fa-chart-line"></i> 近 12 月趋势</div>
          <div ref="trendChartRef" class="screen-chart"></div>
        </section>
        <section class="screen-panel">
          <div class="panel-title"><i class="fa-solid fa-border-all"></i> 全国网格覆盖率</div>
          <div ref="coverageChartRef" class="screen-chart"></div>
        </section>
      </main>
    </div>
  </section>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getAllStats } from '@/api/stat'

const router = useRouter()
const loading = ref(false)
const nowText = ref('')

function goHome() {
  router.push('/home')
}
const stats = reactive({ provinceExceed: [], aqiDistribution: [], aqiTrend: [], realtime: {}, coverage: {} })
const rankChartRef = ref(null)
const pollutantChartRef = ref(null)
const distributionChartRef = ref(null)
const trendChartRef = ref(null)
const coverageChartRef = ref(null)
const charts = []
let refreshTimer = null
let clockTimer = null

const darkText = '#c7f9ff'
const mutedText = '#75a8b5'
const cyan = '#5dd6d6'
const green = '#7ee787'
const amber = '#f0a33a'
const red = '#ff6b6b'

function updateClock() {
  nowText.value = new Date().toLocaleString('zh-CN', { hour12: false })
}

async function loadDashboard() {
  loading.value = true
  try {
    Object.assign(stats, await getAllStats())
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function initChart(refEl) {
  const instance = echarts.init(refEl.value)
  charts.push(instance)
  return instance
}

function baseGrid() {
  return { left: 42, right: 20, top: 36, bottom: 34 }
}

function renderCharts() {
  disposeCharts()
  if (!rankChartRef.value) return
  const sorted = [...stats.provinceExceed].sort((a, b) => Number(a.aqiExceedCount || 0) - Number(b.aqiExceedCount || 0))
  initChart(rankChartRef).setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 70, right: 24, top: 20, bottom: 24 },
    xAxis: { type: 'value', axisLabel: { color: mutedText }, splitLine: { lineStyle: { color: 'rgba(93,214,214,.10)' } } },
    yAxis: { type: 'category', data: sorted.map(i => i.province), axisLabel: { color: darkText } },
    series: [{
      name: 'AQI超标',
      type: 'bar',
      data: sorted.map(i => i.aqiExceedCount || 0),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: 'rgba(93, 214, 214, 0.1)' },
          { offset: 1, color: '#5dd6d6' }
        ]),
        borderRadius: [0, 8, 8, 0]
      },
      barWidth: 12
    }]
  })

  const pollutantTotals = stats.provinceExceed.reduce((acc, item) => {
    acc[0] += Number(item.so2ExceedCount || 0)
    acc[1] += Number(item.coExceedCount || 0)
    acc[2] += Number(item.pm25ExceedCount || 0)
    acc[3] += Number(item.aqiExceedCount || 0)
    return acc
  }, [0, 0, 0, 0])
  initChart(pollutantChartRef).setOption({
    tooltip: { trigger: 'axis' },
    grid: baseGrid(),
    xAxis: { type: 'category', data: ['SO2', 'CO', 'PM2.5', 'AQI'], axisLabel: { color: mutedText } },
    yAxis: { type: 'value', axisLabel: { color: mutedText }, splitLine: { lineStyle: { color: 'rgba(93,214,214,.10)' } } },
    series: [{
      name: '超标数量',
      type: 'bar',
      data: pollutantTotals,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
          { offset: 0, color: 'rgba(240, 163, 58, 0.15)' },
          { offset: 1, color: '#f0a33a' }
        ]),
        borderRadius: [6, 6, 0, 0]
      },
      barWidth: 22
    }]
  })

  initChart(distributionChartRef).setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: mutedText }, itemWidth: 12, itemHeight: 12 },
    color: [green, '#a6d96a', amber, '#fdae61', red, '#9b1c31'],
    series: [{
      name: 'AQI分布',
      type: 'pie',
      radius: ['45%', '72%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#061821', borderWidth: 2 },
      label: { show: true, color: mutedText, formatter: '{b}: {d}%' },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#e8fcff' }
      },
      data: stats.aqiDistribution.map(i => ({ name: `等级${i.aqiLevel}`, value: i.count }))
    }]
  })

  initChart(trendChartRef).setOption({
    tooltip: { trigger: 'axis' },
    grid: baseGrid(),
    xAxis: { type: 'category', data: stats.aqiTrend.map(i => i.month), axisLabel: { color: mutedText } },
    yAxis: { type: 'value', axisLabel: { color: mutedText }, splitLine: { lineStyle: { color: 'rgba(93,214,214,.10)' } } },
    series: [{
      name: '超标数量',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      showSymbol: false,
      lineStyle: { width: 3, color: '#5dd6d6', shadowColor: 'rgba(93, 214, 214, 0.3)', shadowBlur: 8 },
      itemStyle: { color: '#5dd6d6' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(93, 214, 214, 0.22)' },
          { offset: 1, color: 'rgba(93, 214, 214, 0.01)' }
        ])
      },
      data: stats.aqiTrend.map(i => i.exceedCount || 0)
    }]
  })

  initChart(coverageChartRef).setOption({
    series: [{
      type: 'gauge',
      min: 0,
      max: 100,
      radius: '90%',
      startAngle: 210,
      endAngle: -30,
      progress: { show: true, width: 10, itemStyle: { color: cyan } },
      axisLine: { lineStyle: { color: [[1, 'rgba(93, 214, 214, 0.1)']], width: 10 } },
      axisLabel: { color: mutedText, distance: 15, fontSize: 10 },
      splitLine: { show: true, length: 8, lineStyle: { color: 'rgba(93, 214, 214, 0.3)', width: 2 } },
      tickLine: { show: false },
      pointer: { show: true, length: '60%', width: 3, itemStyle: { color: cyan } },
      anchor: { show: true, showAbove: true, size: 6, itemStyle: { color: cyan } },
      detail: { formatter: '{value}%', color: '#e8fcff', fontSize: 24, offsetCenter: [0, '65%'], textShadowColor: 'rgba(93, 214, 214, 0.4)', textShadowBlur: 8 },
      title: { color: mutedText, fontSize: 12, offsetCenter: [0, '90%'] },
      data: [{ value: Number(stats.coverage.cityCoverageRate || 0), name: '网格覆盖率' }]
    }]
  })
}

function disposeCharts() {
  while (charts.length) charts.pop().dispose()
}

function resizeCharts() {
  charts.forEach(item => item.resize())
}

onMounted(() => {
  updateClock()
  loadDashboard()
  clockTimer = setInterval(updateClock, 1000)
  refreshTimer = setInterval(loadDashboard, 30000)
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  clearInterval(refreshTimer)
  clearInterval(clockTimer)
  disposeCharts()
  window.removeEventListener('resize', resizeCharts)
})
</script>
