<template>
  <div class="auth-shell">
    <el-card class="auth-card">
      <div v-if="loading">
        <el-skeleton :rows="5" animated />
      </div>
      <div v-else>
        <h2 style="margin:0 0 8px">应用回调处理</h2>
        <p class="hero-copy" style="margin-bottom:20px">{{ message }}</p>
        <el-button type="primary" @click="router.push('/demo-app')">进入示例业务页</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const message = ref('正在交换授权码...')

async function init() {
  const code = String(route.query.code || '')
  if (!code) {
    message.value = '缺少授权码，无法完成应用登录。'
    loading.value = false
    return
  }

  try {
    const res = await authApi.exchangeCode({
      clientId: 'portal-demo-client',
      clientSecret: 'portal-demo-secret',
      code,
      redirectUri: 'http://localhost:5175/#/authorize/callback',
    }) as any
    localStorage.setItem('auth_exchange', JSON.stringify(res.data))
    message.value = '授权码校验成功，示例业务系统已拿到访问令牌。'
  } catch (error: any) {
    message.value = error?.response?.data?.message || error?.message || '授权码交换失败'
    ElMessage.error(message.value)
  } finally {
    loading.value = false
  }
}

onMounted(init)
</script>
