<template>
  <div class="auth-shell">
    <el-card class="auth-card">
      <template v-if="loading">
        <el-skeleton :rows="6" animated />
      </template>
      <template v-else>
        <h2 style="margin:0 0 8px">应用授权跳转</h2>
        <p class="hero-copy" style="margin-bottom:20px">
          {{ state.message || '正在处理授权请求。' }}
        </p>

        <div v-if="!state.loggedIn">
          <el-button type="primary" @click="goLogin">去登录</el-button>
        </div>
        <div v-else-if="state.authorized">
          <el-alert type="success" :closable="false" title="授权校验通过，即将跳转到目标应用" />
          <div style="margin-top:16px">
            <el-button type="primary" @click="approve">立即跳转</el-button>
          </div>
        </div>
        <div v-else>
          <el-alert type="warning" :closable="false" :title="state.message || '当前账号无权访问该应用'" />
          <div style="margin-top:16px">
            <el-button @click="router.push('/apps')">返回我的应用</el-button>
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from '@/api'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const state = ref<any>({})

function getPayload() {
  return {
    clientId: String(route.query.clientId || ''),
    redirectUri: String(route.query.redirectUri || ''),
    state: route.query.state ? String(route.query.state) : undefined,
    targetApp: route.query.targetApp ? String(route.query.targetApp) : undefined,
  }
}

async function init() {
  loading.value = true
  try {
    const res = await authApi.authorize(getPayload()) as any
    state.value = res.data || {}
    if (state.value.authorized && state.value.redirectUrl) {
      window.location.href = state.value.redirectUrl
    }
  } finally {
    loading.value = false
  }
}

function goLogin() {
  router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
}

async function approve() {
  const res = await authApi.approveAuthorize(getPayload()) as any
  window.location.href = res.data
}

onMounted(init)
</script>
