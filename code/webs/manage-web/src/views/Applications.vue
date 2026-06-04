<template>
  <div class="manage-page">
    <el-card>
      <div class="page-toolbar">
        <div class="toolbar-filters"></div>
        <el-button v-access="{ permissions: ['application:create'] }" type="primary" @click="openCreate">新增应用</el-button>
      </div>

      <div class="table-shell">
        <PageLoadingOverlay :loading="pageLoading" compact>
          <el-table :data="applications" border style="width: 100%">
            <el-table-column prop="appCode" label="应用编码" min-width="160" />
            <el-table-column prop="appName" label="应用名称" min-width="180" />
            <el-table-column prop="clientId" label="Client ID" min-width="180" />
            <el-table-column prop="homepageUrl" label="首页地址" min-width="220" />
            <el-table-column prop="redirectUris" label="回调地址" min-width="260" show-overflow-tooltip />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button v-access="{ permissions: ['application:update'] }" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button
                  v-access="{ permissions: ['application:toggle-status'] }"
                  link
                  :type="row.status === 1 ? 'warning' : 'success'"
                  @click="toggleStatus(row)"
                >
                  {{ row.status === 1 ? '停用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </PageLoadingOverlay>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑应用' : '新增应用'"
      width="720px"
      destroy-on-close
      :close-on-click-modal="false"
      class="manage-editor-dialog"
    >
      <template #header>
        <DialogHero
          :title="editingId ? '编辑应用接入配置' : '创建应用接入配置'"
          description="维护应用编码、回调地址和启用状态，客户端凭据由系统自动生成。"
        />
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="dialog-form">
        <div class="dialog-section">
          <div class="section-title">基础信息</div>
          <div class="form-grid">
            <el-form-item label="应用编码" prop="appCode">
              <el-input v-model="form.appCode" :disabled="Boolean(editingId)" placeholder="例如：PORTAL_DEMO" />
            </el-form-item>
            <el-form-item label="应用名称" prop="appName">
              <el-input v-model="form.appName" placeholder="例如：示例业务系统" />
            </el-form-item>
            <el-form-item label="Client ID">
              <el-input :model-value="form.clientId || '创建后自动生成'" disabled />
            </el-form-item>
            <el-form-item label="Client Secret">
              <el-input :model-value="form.clientSecret || '创建后自动生成'" disabled />
            </el-form-item>
            <el-form-item label="首页地址" prop="homepageUrl" class="span-2">
              <el-input v-model="form.homepageUrl" placeholder="例如：http://localhost:5175/#/apps" />
            </el-form-item>
            <el-form-item label="回调地址" prop="redirectUris" class="span-2">
              <el-input
                v-model="form.redirectUris"
                type="textarea"
                :rows="3"
                placeholder="每行一个回调地址"
              />
            </el-form-item>
            <el-form-item label="描述" prop="description" class="span-2">
              <el-input v-model="form.description" type="textarea" :rows="2" />
            </el-form-item>
            <el-form-item label="状态">
              <el-switch v-model="enabled" inline-prompt active-text="启" inactive-text="停" />
            </el-form-item>
          </div>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { managementApi, type ApplicationItem } from '@/api/management'
import DialogHero from '@/components/DialogHero.vue'
import PageLoadingOverlay from '@/components/PageLoadingOverlay.vue'

const applications = ref<ApplicationItem[]>([])
const pageLoading = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive({
  appCode: '',
  appName: '',
  clientId: '',
  clientSecret: '',
  redirectUris: '',
  homepageUrl: '',
  description: '',
  status: 1,
})

const enabled = computed({
  get: () => form.status === 1,
  set: (value: boolean) => {
    form.status = value ? 1 : 0
  },
})

const rules: FormRules = {
  appCode: [{ required: true, message: '请输入应用编码', trigger: 'blur' }],
  appName: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  redirectUris: [{ required: true, message: '请输入至少一个回调地址', trigger: 'blur' }],
}

async function loadApplications() {
  pageLoading.value = true
  try {
    const res = await managementApi.applicationList() as any
    applications.value = res.data || []
  } finally {
    pageLoading.value = false
  }
}

function resetForm() {
  editingId.value = null
  form.appCode = ''
  form.appName = ''
  form.clientId = ''
  form.clientSecret = ''
  form.redirectUris = ''
  form.homepageUrl = ''
  form.description = ''
  form.status = 1
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: ApplicationItem) {
  editingId.value = row.id
  form.appCode = row.appCode
  form.appName = row.appName
  form.clientId = row.clientId
  form.clientSecret = row.clientSecret
  form.redirectUris = row.redirectUris
  form.homepageUrl = row.homepageUrl || ''
  form.description = row.description || ''
  form.status = row.status
  dialogVisible.value = true
}

async function submit() {
  await formRef.value?.validate()
  const payload = { ...form }
  if (editingId.value) {
    await managementApi.updateApplication(editingId.value, payload)
    ElMessage.success('应用已更新')
  } else {
    await managementApi.createApplication(payload)
    ElMessage.success('应用已创建')
  }
  dialogVisible.value = false
  await loadApplications()
}

async function toggleStatus(row: ApplicationItem) {
  await managementApi.updateApplicationStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('应用状态已更新')
  await loadApplications()
}

onMounted(loadApplications)
</script>

<style scoped>
.manage-page :deep(.el-card__body) {
  position: relative;
  display: grid;
  grid-template-rows: auto minmax(0, 1fr);
  min-height: calc(100vh - 228px);
}

.page-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.toolbar-filters {
  flex: 1;
}
</style>
