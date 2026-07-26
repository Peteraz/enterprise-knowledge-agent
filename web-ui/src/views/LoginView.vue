<template>
  <main class="login-page">
    <section class="login-card">
      <div class="login-brand">
        <div class="brand-mark large">AI</div>
        <div>
          <h1>AI Enterprise Knowledge Hub</h1>
          <p>Knowledge base, RAG chat, tools, and operational memory</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="Username" prop="username">
          <el-input v-model="form.username" size="large" placeholder="Enter username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="Password" prop="password">
          <el-input
            v-model="form.password"
            size="large"
            type="password"
            placeholder="Enter password"
            autocomplete="current-password"
            show-password
          />
        </el-form-item>
        <el-button class="login-button" size="large" type="primary" :loading="loading" @click="handleLogin">
          Login
        </el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus/es/components/form/index'
import { ElMessage } from 'element-plus/es/components/message/index'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [{ required: true, message: 'Enter username', trigger: 'blur' }],
  password: [{ required: true, message: 'Enter password', trigger: 'blur' }]
}

async function handleLogin() {
  if (loading.value) {
    return
  }
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('Login successful')
    router.push((route.query.redirect as string) || '/chat')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  background: #f4f6f8;
}

.login-card {
  width: min(420px, calc(100vw - 32px));
  padding: 32px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 16px 48px rgb(15 23 42 / 8%);
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}

.login-brand h1 {
  margin: 0;
  color: #111827;
  font-size: 22px;
}

.login-brand p {
  margin: 6px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.brand-mark {
  display: grid;
  flex: 0 0 auto;
  width: 36px;
  height: 36px;
  place-items: center;
  border-radius: 8px;
  background: #111827;
  color: #ffffff;
  font-weight: 700;
}

.brand-mark.large {
  width: 48px;
  height: 48px;
}

.login-button {
  width: 100%;
  margin-top: 4px;
}
</style>
