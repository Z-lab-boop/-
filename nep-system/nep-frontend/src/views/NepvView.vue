<template>
  <section class="screen-page">
    <div class="screen-header">
      <h1>NEPV 可视化大屏</h1>
      <p>待实现：全国 AQI 统计与 ECharts 可视化。</p>
    </div>
    <div ref="chartRef" class="chart-placeholder"></div>
  </section>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref(null)
let chartInstance = null

onMounted(() => {
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    tooltip: {},
    xAxis: { type: 'category', data: ['SO2', 'CO', 'PM2.5'] },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [0, 0, 0], name: 'AQI' }]
  })
})

onBeforeUnmount(() => {
  chartInstance?.dispose()
})
</script>
