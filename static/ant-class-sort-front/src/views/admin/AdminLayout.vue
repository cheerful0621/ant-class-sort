<template>
  <el-container class="h-screen">
    <el-aside width="220px" class="border-r bg-white">
      <div class="h-16 flex items-center px-4 border-b font-bold text-lg text-gray-800">
        蚁睿课排
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="border-0"
        background-color="#ffffff"
        text-color="#4b5563"
        active-text-color="#f97316"
      >
        <el-menu-item index="/admin">
          <el-icon><Menu /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/admin/classroom">
          <el-icon><OfficeBuilding /></el-icon>
          <span>教室管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/college">
          <el-icon><School /></el-icon>
          <span>学院管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/major">
          <el-icon><Collection /></el-icon>
          <span>专业管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/teacher">
          <el-icon><User /></el-icon>
          <span>教师管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/course/schedule">
          <el-icon><Calendar /></el-icon>
          <span>课程与排课管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/employee">
          <el-icon><UserFilled /></el-icon>
          <span>可操作人员管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="border-b bg-white flex items-center justify-between px-6">
        <div class="flex flex-col">
          <span class="text-xl font-bold text-gray-900">蚁睿课排（ant-class-sort）</span>
          <span class="text-xs text-gray-500 mt-1">智能排课系统 · 管理端</span>
        </div>
        <div class="flex items-center gap-4">
          <el-dropdown @command="handleCommand">
            <span class="flex items-center cursor-pointer select-none">
              <el-icon class="mr-1 text-gray-600">
                <User />
              </el-icon>
              <span class="text-gray-800 mr-1">{{ adminStore.name }}</span>
              <el-icon class="text-gray-500">
                <ArrowDown />
              </el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>{{ adminStore.role }}</el-dropdown-item>
                <el-dropdown-item command="changePassword">
                  <el-icon class="mr-1">
                    <Lock />
                  </el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon class="mr-1">
                    <SwitchButton />
                  </el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="bg-gray-50">
        <router-view />
      </el-main>
    </el-container>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="passwordLoading" @click="submitPassword">
            确认修改
          </el-button>
        </span>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAdminStore } from '../../stores/adminStore'
import {
  Menu,
  OfficeBuilding,
  School,
  Collection,
  User,
  UserFilled,
  Calendar,
  ArrowDown,
  Lock,
  SwitchButton,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

onMounted(() => {
  adminStore.loadFromStorage()
})

const activeMenu = computed(() => {
  const fullPath = route.path
  if (fullPath.startsWith('/admin/course/schedule')) return '/admin/course/schedule'
  return fullPath
})

const passwordDialogVisible = ref(false)
const passwordLoading = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const handleCommand = (command: string) => {
  if (command === 'changePassword') {
    passwordDialogVisible.value = true
  } else if (command === 'logout') {
    doLogout()
  }
}

const submitPassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请完整填写密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (!adminStore.empId) {
    ElMessage.error('未找到当前员工信息')
    return
  }

  passwordLoading.value = true
  try {
    const res = await axios.put('/api/admin/password', {
      empId: adminStore.empId,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
    })

    const { code, msg } = res.data || {}
    if (code === 0 || code === 1) {
      ElMessage.success(msg || '密码修改成功')
      passwordDialogVisible.value = false
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      ElMessage.error(msg || '密码修改失败')
    }
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.msg || error?.message || '密码修改请求失败')
  } finally {
    passwordLoading.value = false
  }
}

const doLogout = async () => {
  try {
    await axios.post('/api/admin/logout')
  } catch {
    // 后端异常也执行本地退出
  } finally {
    adminStore.clear()
    router.push('/login')
  }
}
</script>
