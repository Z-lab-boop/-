<template>
  <main class="page home-page" style="--bg-image: url('/images/huanbao.jpg')">
    <el-card class="welcome-card" shadow="never">
      <template #header>
        <div class="home-hero">
          <div>
            <div class="role-label">NEP PLATFORM</div>
            <div class="title-container">
              <i class="fa-solid fa-leaf title-icon"></i>
              <div>
                <h1 class="hero-title">东软环保公众监督系统</h1>
                <p class="home-slogan">人人都是监督员，共建共享绿水青山</p>
              </div>
            </div>
          </div>
          <el-button class="screen-link-btn" @click="router.push('/nepv')">
            <i class="fa-solid fa-chart-line"></i> 打开可视化大屏
          </el-button>
        </div>
      </template>
      <el-row :gutter="18" class="entry-row">
        <el-col :xs="24" :sm="12" :md="6" v-for="entry in entries" :key="entry.path">
          <el-card shadow="hover" class="entry-card" @click="go(entry.path)">
            <i :class="entry.icon"></i>
            <h3>{{ entry.title }}</h3>
            <p>{{ entry.description }}</p>
            <div class="trace-line"></div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </main>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { clearSession } from '@/utils/auth'

const router = useRouter()

onMounted(() => {
  clearSession()
})

const entries = [
  { path: '/neps/login', icon: 'fa-solid fa-user-plus', title: 'NEPS 公众监督员端'},
  { path: '/nepg/login', icon: 'fa-solid fa-clipboard-check', title: 'NEPG 网格员端' },
  { path: '/nepm/login', icon: 'fa-solid fa-user-gear', title: 'NEPM 系统管理端'},
  { path: '/nepv', icon: 'fa-solid fa-chart-line', title: 'NEPV 可视化大屏' }
]

function go(path) {
  router.push(path)
}
</script>
