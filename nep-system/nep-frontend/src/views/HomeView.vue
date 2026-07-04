<template>
  <main class="page home-page">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <i class="fa-solid fa-leaf"></i>
          <span>东软环保公众监督系统（NEP）</span>
        </div>
      </template>
      <p>前后端工程骨架已搭建，后续按模块补充业务页面与接口。</p>
      <el-row :gutter="16" class="entry-row">
        <el-col :xs="24" :sm="12" :md="6" v-for="entry in entries" :key="entry.path">
          <el-card shadow="hover" class="entry-card" @click="go(entry.path)">
            <i :class="entry.icon"></i>
            <h3>{{ entry.title }}</h3>
            <p>{{ entry.description }}</p>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </main>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const entries = [
  { path: '/neps', icon: 'fa-solid fa-user-plus', title: 'NEPS', description: '公众监督员端' },
  { path: '/nepg', icon: 'fa-solid fa-clipboard-check', title: 'NEPG', description: 'AQI检测网格员端' },
  { path: '/nepm', icon: 'fa-solid fa-user-gear', title: 'NEPM', description: '系统管理端' },
  { path: '/nepv', icon: 'fa-solid fa-chart-line', title: 'NEPV', description: '可视化大屏端' }
]

function go(path) {
  router.push(path)
}
</script>
