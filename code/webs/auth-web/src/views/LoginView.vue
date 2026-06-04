<template>
  <div class="auth-shell">
    <el-row :gutter="24" align="middle" style="min-height: calc(100vh - 64px)">
      <el-col :md="13" :xs="24">
        <h1 class="hero-title">统一身份平台</h1>
        <p class="hero-copy">一个账号访问多个业务系统。登录后可以直接进入目标应用，或者从我的应用中选择已授权系统。</p>
      </el-col>
      <el-col :md="11" :xs="24">
        <el-card class="auth-card">
          <el-form :model="form" label-position="top">
            <el-form-item label="账号">
              <el-input v-model="form.username" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="验证码">
              <div style="display:grid;grid-template-columns:minmax(0,1fr) 132px;gap:12px;width:100%">
                <el-input v-model="form.captchaCode" />
                <button type="button" style="border:1px solid #dbe2ea;border-radius:12px;background:#fff;overflow:hidden" @click="loadCaptcha">
                  <img v-if="captchaImage" :src="captchaImage" alt="captcha" style="width:100%;height:40px;object-fit:cover">
                </button>
              </div>
            </el-form-item>
            <el-button type="primary" style="width:100%" :loading="loading" @click="submit">登录</el-button>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaKey = ref('')
const captchaImage = ref('')
const form = reactive({
  username: 'admin',
  password: 'admin123',
  captchaCode: '',
})

async function loadCaptcha() {
  const res = await authApi.getCaptcha() as any
  captchaKey.value = res.data.captchaKey
  captchaImage.value = res.data.captchaImage
  form.captchaCode = ''
}

async function submit() {
  loading.value = true
  try {
    await userStore.login(form.username, form.password, form.captchaCode, captchaKey.value)
    const redirect = typeof route.query.redirect === 'string' ? decodeURIComponent(route.query.redirect) : '/apps'
    router.push(redirect)
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.message || error?.message || '登录失败')
    await loadCaptcha()
  } finally {
    loading.value = false
  }
}

loadCaptcha()
</script>
