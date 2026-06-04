<template>
  <div class="auth-shell">
    <el-card class="auth-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div>
            <h2 style="margin:0 0 6px">示例业务系统</h2>
            <div class="hero-copy">这个页面模拟第三方业务应用，点击下方按钮会跳转统一身份平台完成登录与回跳。</div>
          </div>
          <el-button @click="router.push('/apps')">返回我的应用</el-button>
        </div>
      </template>

      <div style="display:grid;gap:16px">
        <el-alert
          v-if="exchangeInfo"
          type="success"
          :closable="false"
          title="已完成统一登录"
          :description="`当前用户：${exchangeInfo.realName || exchangeInfo.username}，应用：${exchangeInfo.appCode}`"
        />
        <el-alert
          v-else
          type="info"
          :closable="false"
          title="当前尚未完成应用侧登录"
          description="点击“通过统一身份平台登录”后，会走一遍授权码回跳流程。"
        />

        <div style="display:flex;gap:12px;flex-wrap:wrap">
          <el-button type="primary" @click="startAuthorize">通过统一身份平台登录</el-button>
          <el-button @click="clearExchange">清空应用会话</el-button>
        </div>

        <el-descriptions v-if="exchangeInfo" :column="1" border>
          <el-descriptions-item label="用户名">{{ exchangeInfo.username }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ exchangeInfo.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="应用编码">{{ exchangeInfo.appCode }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ (exchangeInfo.roles || []).join(', ') || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Access Token">
            <span style="word-break:break-all">{{ exchangeInfo.accessToken }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const exchangeInfo = computed(() => {
  const raw = localStorage.getItem('auth_exchange')
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
})

function startAuthorize() {
  const query = new URLSearchParams({
    clientId: 'portal-demo-client',
    redirectUri: 'http://localhost:5175/#/authorize/callback',
    state: 'portal-demo-state',
    targetApp: 'PORTAL_DEMO',
  })
  router.push(`/authorize?${query.toString()}`)
}

function clearExchange() {
  localStorage.removeItem('auth_exchange')
  router.replace('/demo-app')
}
</script>
