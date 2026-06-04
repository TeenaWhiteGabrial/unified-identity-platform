<template>
  <div class="auth-shell">
    <el-card class="auth-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div>
            <h2 style="margin:0 0 6px">我的应用</h2>
            <div class="hero-copy">以下是当前账号已授权可访问的业务系统。</div>
          </div>
          <div style="display:flex;gap:8px">
            <el-button @click="router.push('/profile')">个人中心</el-button>
            <el-button @click="logout">退出登录</el-button>
          </div>
        </div>
      </template>
      <el-empty v-if="apps.length === 0" description="当前没有可访问的应用" />
      <div v-else style="display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:16px">
        <el-card v-for="app in apps" :key="app.appCode">
          <h3 style="margin:0 0 8px">{{ app.appName }}</h3>
          <p style="margin:0 0 16px;color:#64748b;line-height:1.6">{{ app.description || '暂无描述' }}</p>
          <el-button type="primary" @click="openApp(app)">进入应用</el-button>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const apps = ref<any[]>([])

async function loadApps() {
  const res = await authApi.myApps() as any
  apps.value = res.data || []
}

function openApp(app: any) {
  if (app.homepageUrl) {
    window.location.href = app.homepageUrl
  }
}

function logout() {
  userStore.logout()
  router.push('/login')
}

loadApps()
</script>
