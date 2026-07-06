<template>
  <el-card class="login-panel" shadow="hover">
    <template #header>
      <div class="card-header">
        <i :class="icon"></i>
        <span>{{ title }}</span>
      </div>
    </template>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
      <el-form-item :label="accountLabel" prop="account">
        <el-input v-model.trim="form.account" :placeholder="accountPlaceholder" clearable />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model.trim="form.password" type="password" placeholder="请输入密码" show-password clearable />
      </el-form-item>
      <el-form-item label-width="0" style="margin-top: 24px;">
        <el-button type="primary" :loading="loading" class="full-button" @click="submit">登录</el-button>
      </el-form-item>
      <slot name="extra" />
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref } from 'vue'

const props = defineProps({
  title: { type: String, required: true },
  icon: { type: String, default: 'fa-solid fa-right-to-bracket' },
  accountLabel: { type: String, default: '账号' },
  accountPlaceholder: { type: String, default: '请输入账号' },
  loading: { type: Boolean, default: false },
  phone: { type: Boolean, default: false }
})

const emit = defineEmits(['submit'])
const formRef = ref(null)
const form = reactive({ account: '', password: '' })

const rules = {
  account: [
    { required: true, message: `请输入${props.accountLabel}`, trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (props.phone && value && !/^1[3-9]\d{9}$/.test(value)) callback(new Error('请输入正确手机号'))
        else callback()
      },
      trigger: 'blur'
    }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  emit('submit', { account: form.account, password: form.password })
}
</script>
