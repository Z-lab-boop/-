<template>
  <div class="region-selector">
    <el-select
      v-model="provinceValue"
      placeholder="请选择省份"
      filterable
      clearable
      :loading="provinceLoading"
      no-data-text="暂无省份数据"
      @change="handleProvinceChange"
    >
      <el-option v-for="item in provinces" :key="item" :label="item" :value="item" />
    </el-select>
    <el-select
      v-model="cityValue"
      placeholder="请选择城市"
      filterable
      clearable
      :disabled="!provinceValue"
      :loading="cityLoading"
      no-data-text="当前省份暂无城市数据"
      @change="emitChange"
    >
      <el-option v-for="item in cities" :key="item" :label="item" :value="item" />
    </el-select>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { getCities, getProvinces } from '@/api/region'

const props = defineProps({
  province: { type: String, default: '' },
  city: { type: String, default: '' }
})
const emit = defineEmits(['update:province', 'update:city', 'change'])

const provinces = ref([])
const cities = ref([])
const provinceValue = ref(props.province)
const cityValue = ref(props.city)
const provinceLoading = ref(false)
const cityLoading = ref(false)

watch(() => props.province, async value => {
  const nextProvince = value || ''
  if (provinceValue.value === nextProvince) return
  provinceValue.value = nextProvince
  cityValue.value = ''
  if (nextProvince) {
    await loadCities(nextProvince)
  } else {
    cities.value = []
  }
})

watch(() => props.city, value => {
  cityValue.value = value || ''
})

async function loadProvinces() {
  provinceLoading.value = true
  try {
    const res = await getProvinces()
    provinces.value = res.data || []
  } finally {
    provinceLoading.value = false
  }
}

async function loadCities(province) {
  if (!province) {
    cities.value = []
    return
  }
  cityLoading.value = true
  try {
    const res = await getCities(province)
    cities.value = res.data || []
    if (cityValue.value && !cities.value.includes(cityValue.value)) {
      cityValue.value = ''
      emit('update:city', '')
    }
  } finally {
    cityLoading.value = false
  }
}

async function handleProvinceChange(value) {
  cityValue.value = ''
  emit('update:province', value || '')
  emit('update:city', '')
  await loadCities(value)
  emitChange()
}

function emitChange() {
  emit('update:province', provinceValue.value || '')
  emit('update:city', cityValue.value || '')
  emit('change', { province: provinceValue.value || '', city: cityValue.value || '' })
}

onMounted(async () => {
  await loadProvinces()
  if (provinceValue.value) await loadCities(provinceValue.value)
})
</script>
