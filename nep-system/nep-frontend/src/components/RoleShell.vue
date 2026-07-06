<template>
  <section class="page role-page">
    <el-card class="role-shell" shadow="never">
      <template #header>
        <div class="role-header">
          <div>
            <div class="role-label">{{ code }}</div>
            <h1>{{ title }}</h1>
            <p>{{ description }}</p>
          </div>
          <div class="role-actions">
            <el-tag v-if="isSessionValid && session.userName" type="success" effect="light">
              <i class="fa-solid fa-user"></i>
              {{ session.userName }}
            </el-tag>
            <el-button @click="goHome">返回首页</el-button>
            <el-button v-if="isSessionValid" type="danger" plain @click="logout">退出登录</el-button>
          </div>
        </div>
      </template>
      <slot />
    </el-card>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearSession, getSession } from '@/utils/auth'

const props = defineProps({
  code: { type: String, required: true },
  title: { type: String, required: true },
  description: { type: String, default: '' },
  loginPath: { type: String, default: '/home' }
})

const router = useRouter()
const session = computed(() => getSession())

const isSessionValid = computed(() => {
  const roleMap = {
    'NEPS': 'SUPERVISOR',
    'NEPG': 'GRID',
    'NEPM': 'ADMIN'
  }
  return session.value.token && session.value.role === roleMap[props.code]
})

function goHome() {
  clearSession()
  router.push('/home').then(() => {
    window.location.reload()
  })
}

function logout() {
  clearSession()
  ElMessage.success('已退出登录')
  router.push(props.loginPath).then(() => {
    window.location.reload()
  })
}
</script>
