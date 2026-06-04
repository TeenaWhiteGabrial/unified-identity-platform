<template>
  <div class="auth-shell">
    <el-card class="auth-card">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div>
            <h2 style="margin:0 0 6px">个人中心</h2>
            <div class="hero-copy">维护个人资料并更新登录密码。</div>
          </div>
          <el-button @click="router.push('/apps')">返回我的应用</el-button>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :md="12" :xs="24">
          <el-form :model="profile" label-position="top">
            <el-form-item label="姓名">
              <el-input v-model="profile.realName" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profile.email" />
            </el-form-item>
            <el-button type="primary" @click="saveProfile">保存资料</el-button>
          </el-form>
        </el-col>
        <el-col :md="12" :xs="24">
          <el-form :model="passwordForm" label-position="top">
            <el-form-item label="旧密码">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="passwordForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-button type="primary" plain @click="changePassword">修改密码</el-button>
          </el-form>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const profile = reactive({
  realName: '',
  email: '',
})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
})

async function init() {
  const user = await userStore.refresh()
  profile.realName = user?.realName || ''
  profile.email = user?.email || ''
}

async function saveProfile() {
  await authApi.updateProfile(profile)
  await userStore.refresh()
  ElMessage.success('资料已保存')
}

async function changePassword() {
  await authApi.changePassword(passwordForm)
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  ElMessage.success('密码已更新')
}

init()
</script>
