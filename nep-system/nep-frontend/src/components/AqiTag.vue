<template>
  <el-tag :type="tagType" effect="light">{{ text }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { formatAqiLevel, formatExceed, formatFeedbackStatus } from '@/utils/format'

const props = defineProps({
  type: { type: String, default: 'aqi' },
  value: { type: [String, Number, Boolean], default: '' }
})

const info = computed(() => {
  if (props.type === 'status') return formatFeedbackStatus(props.value)
  if (props.type === 'exceed') return formatExceed(props.value)
  const aqi = formatAqiLevel(props.value)
  return { text: aqi.shortLabel, type: aqi.type }
})

const text = computed(() => info.value.text || info.value.shortLabel || info.value.label)
const tagType = computed(() => info.value.type || 'info')
</script>
