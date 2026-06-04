<template>
  <div class="manage-page">
    <el-card>
      <div class="page-toolbar">
        <el-button v-access="{ permissions: ['menu:create'] }" type="primary" @click="openCreate">新增菜单</el-button>

        <div class="toolbar-filters">
          <el-select v-model="selectedAppCode" placeholder="选择应用" style="width: 260px" @change="loadMenus">
            <el-option v-for="app in appOptions" :key="app.appCode" :label="app.appName" :value="app.appCode" />
          </el-select>
        </div>
      </div>

      <div class="table-shell">
        <PageLoadingOverlay :loading="pageLoading" compact>
          <el-table :data="menus" border row-key="id" default-expand-all style="width: 100%">
            <el-table-column prop="appCode" label="所属应用" min-width="120" />
            <el-table-column prop="name" label="名称" min-width="180" />
            <el-table-column prop="path" label="路径" min-width="180" />
            <el-table-column prop="component" label="组件" min-width="160" />
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                {{ row.menuType === 'BUTTON' ? '按钮' : '菜单' }}
              </template>
            </el-table-column>
            <el-table-column prop="permissionCode" label="权限标识" min-width="180" />
            <el-table-column label="图标" width="160">
              <template #default="{ row }">
                <div class="icon-preview-cell">
                  <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
                  <span>{{ row.icon || '-' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="90" />
            <el-table-column label="隐藏" width="90">
              <template #default="{ row }">
                {{ row.hidden === 1 ? '是' : '否' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button v-access="{ permissions: ['menu:update'] }" link type="primary" @click="openEdit(row)">编辑</el-button>
                <el-button v-access="{ permissions: ['menu:delete'] }" link type="danger" @click="removeMenu(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </PageLoadingOverlay>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑菜单' : '新增菜单'"
      width="640px"
      destroy-on-close
      :close-on-click-modal="false"
      class="manage-editor-dialog"
    >
      <template #header>
        <DialogHero
          :title="editingId ? '编辑菜单配置' : '创建菜单项'"
          description="维护控制台菜单的名称、路径、排序与显隐状态。"
        />
      </template>

      <el-form :model="form" label-position="top" class="dialog-form">
        <div class="dialog-section">
          <div class="section-title">菜单信息</div>
          <div class="form-grid">
            <el-form-item label="名称">
              <el-input v-model="form.name" />
            </el-form-item>
            <el-form-item label="父级菜单">
              <el-select v-model="form.parentId" clearable style="width: 100%">
                <el-option :value="0" label="顶级菜单" />
                <el-option v-for="item in flatMenus" :key="item.id" :value="item.id" :label="item.name" />
              </el-select>
            </el-form-item>
            <el-form-item label="路径">
              <el-input v-model="form.path" />
            </el-form-item>
            <el-form-item label="组件">
              <el-input v-model="form.component" />
            </el-form-item>
            <el-form-item label="类型">
              <el-radio-group v-model="form.menuType">
                <el-radio label="MENU">菜单</el-radio>
                <el-radio label="BUTTON">按钮</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="权限标识">
              <el-input v-model="form.permissionCode" placeholder="例如：user:create" />
            </el-form-item>
            <el-form-item label="图标">
              <div class="icon-picker-inline">
                <el-button @click="iconDialogVisible = true">选择图标</el-button>
                <div class="icon-preview-cell">
                  <el-icon v-if="form.icon"><component :is="form.icon" /></el-icon>
                  <span>{{ form.icon || '未选择图标' }}</span>
                </div>
              </div>
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
            <el-form-item label="隐藏">
              <el-switch v-model="hiddenSwitch" />
            </el-form-item>
          </div>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <IconPickerDialog v-model:model-value="form.icon" v-model:visible="iconDialogVisible" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { managementApi, type ApplicationItem, type MenuItem } from '@/api/management'
import DialogHero from '@/components/DialogHero.vue'
import IconPickerDialog from '@/components/IconPickerDialog.vue'
import PageLoadingOverlay from '@/components/PageLoadingOverlay.vue'

interface MenuTreeItem extends MenuItem {
  children?: MenuTreeItem[]
}

const menus = ref<MenuTreeItem[]>([])
const pageLoading = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const iconDialogVisible = ref(false)
const appOptions = ref<ApplicationItem[]>([])
const selectedAppCode = ref('CONSOLE')
const form = reactive({
  name: '',
  parentId: 0,
  path: '',
  component: '',
  icon: '',
  menuType: 'MENU',
  permissionCode: '',
  appCode: 'CONSOLE',
  sort: 0,
  hidden: 0,
})

const hiddenSwitch = computed({
  get: () => form.hidden === 1,
  set: (value: boolean) => {
    form.hidden = value ? 1 : 0
  },
})

const flatMenus = computed(() => {
  const result: MenuItem[] = []
  const walk = (items: MenuTreeItem[]) => {
    for (const item of items) {
      result.push(item)
      if (item.children?.length) walk(item.children)
    }
  }
  walk(menus.value)
  return result
})

function buildTree(items: MenuItem[]) {
  const map = new Map<number, MenuTreeItem>()
  const roots: MenuTreeItem[] = []
  items.forEach(item => map.set(item.id, { ...item, children: [] }))
  map.forEach(item => {
    if (item.parentId && item.parentId !== 0) {
      map.get(item.parentId)?.children?.push(item)
    } else {
      roots.push(item)
    }
  })
  return roots
}

async function loadMenus() {
  pageLoading.value = true
  try {
    const res = await managementApi.menuList(selectedAppCode.value) as any
    menus.value = buildTree(res.data || [])
  } finally {
    pageLoading.value = false
  }
}

async function loadApplications() {
  const res = await managementApi.applicationList() as any
  appOptions.value = res.data || []
}

function resetForm() {
  editingId.value = null
  form.name = ''
  form.parentId = 0
  form.path = ''
  form.component = ''
  form.icon = ''
  form.menuType = 'MENU'
  form.permissionCode = ''
  form.appCode = selectedAppCode.value
  form.sort = 0
  form.hidden = 0
}

function openCreate() {
  resetForm()
  iconDialogVisible.value = false
  dialogVisible.value = true
}

function openEdit(row: MenuItem) {
  editingId.value = row.id
  form.name = row.name
  form.parentId = row.parentId || 0
  form.path = row.path || ''
  form.component = row.component || ''
  form.icon = row.icon || ''
  form.menuType = row.menuType || 'MENU'
  form.permissionCode = row.permissionCode || ''
  form.appCode = row.appCode || selectedAppCode.value
  form.sort = row.sort || 0
  form.hidden = row.hidden || 0
  iconDialogVisible.value = false
  dialogVisible.value = true
}

async function submit() {
  const payload = {
    name: form.name,
    parentId: form.parentId,
    path: form.path,
    component: form.component,
    icon: form.icon,
    menuType: form.menuType,
    permissionCode: form.permissionCode,
    appCode: form.appCode,
    sort: form.sort,
    hidden: form.hidden,
  }
  if (editingId.value) {
    await managementApi.updateMenu(editingId.value, payload)
    ElMessage.success('菜单已更新')
  } else {
    await managementApi.createMenu(payload)
    ElMessage.success('菜单已创建')
  }
  dialogVisible.value = false
  await loadMenus()
}

async function removeMenu(row: MenuItem) {
  await ElMessageBox.confirm(`确认删除菜单 ${row.name} 吗？`, '提示', { type: 'warning' })
  await managementApi.deleteMenu(row.id)
  ElMessage.success('菜单已删除')
  await loadMenus()
}

onMounted(async () => {
  await loadApplications()
  await loadMenus()
})
</script>

<style scoped>
.manage-page :deep(.el-card__body) {
  position: relative;
  display: grid;
  grid-template-rows: auto auto minmax(0, 1fr);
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
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex: 1;
}

.icon-preview-cell,
.icon-picker-inline {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
</style>
