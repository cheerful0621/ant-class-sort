<template>
  <div class="login-page">
    <!-- Background animated elements -->
    <div class="bg-orbit bg-orbit-1"></div>
    <div class="bg-orbit bg-orbit-2"></div>
    <div class="bg-orbit bg-orbit-3"></div>

    <div class="login-container">
      <!-- Left brand panel -->
      <div class="brand-panel">
        <div class="brand-content">
          <div class="brand-icon">
            <svg viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="50" cy="50" r="48" fill="rgba(255,255,255,0.1)" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
              <path d="M50 20 C35 20 25 35 25 50 C25 65 35 80 50 80" stroke="white" stroke-width="4" stroke-linecap="round" fill="none"/>
              <path d="M50 20 C65 20 75 35 75 50 C75 65 65 80 50 80" stroke="white" stroke-width="4" stroke-linecap="round" fill="none"/>
              <circle cx="50" cy="50" r="12" fill="rgba(255,255,255,0.9)"/>
              <circle cx="50" cy="50" r="6" fill="#1a1a2e"/>
              <path d="M50 38 L50 20" stroke="rgba(255,255,255,0.5)" stroke-width="3" stroke-linecap="round"/>
              <path d="M50 62 L50 80" stroke="rgba(255,255,255,0.5)" stroke-width="3" stroke-linecap="round"/>
              <path d="M62 50 L80 50" stroke="rgba(255,255,255,0.5)" stroke-width="3" stroke-linecap="round"/>
              <path d="M38 50 L20 50" stroke="rgba(255,255,255,0.5)" stroke-width="3" stroke-linecap="round"/>
            </svg>
          </div>
          <h1 class="brand-title">蚁睿课排</h1>
          <p class="brand-subtitle">智能排课系统</p>
          <div class="brand-divider"></div>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>蚁群优化算法驱动的高效排课</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>多维度约束条件自动满足</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>灵活的课表管理体验</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Right login form panel -->
      <div class="form-panel">
        <div class="form-wrapper">
          <div class="form-header">
            <h2>管理端登录</h2>
            <p>欢迎回来，请输入账号信息登录系统</p>
          </div>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.prevent="handleLogin"
          >
            <el-form-item prop="username">
              <label class="input-label">用户名</label>
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                size="large"
                :prefix-icon="UserIcon"
                clearable
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item prop="password">
              <label class="input-label">密码</label>
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                :prefix-icon="LockIcon"
                show-password
                clearable
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <span class="footer-text">蚁睿课排 v1.0</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { User as UserIcon, Lock as LockIcon } from '@element-plus/icons-vue'
import { useAdminStore } from '../stores/adminStore'
import axios from 'axios'

const router = useRouter()
const adminStore = useAdminStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
  ],
}

const handleLogin = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await axios.post('/api/admin/login', {
      username: form.username,
      password: form.password,
    })

    const { code, msg, data } = res.data || {}

    if (code === 1 && data) {
      adminStore.setAuth({
        empId: data.empId,
        name: data.realName,
        role: data.roleName,
        token: data.token,
      })
      ElMessage.success(`欢迎回来，${data.realName}！`)
      router.push('/admin')
    } else {
      ElMessage.error(msg || '登录失败，请检查账号密码')
    }
  } catch (error: any) {
    const msg = error?.response?.data?.msg
    ElMessage.error(msg || '网络异常，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f0c29 0%, #1a1a2e 40%, #24243e 100%);
  position: relative;
  overflow: hidden;
}

/* Animated background orbits */
.bg-orbit {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(245, 158, 11, 0.15);
  pointer-events: none;
}

.bg-orbit-1 {
  width: 600px;
  height: 600px;
  top: -200px;
  right: -200px;
  animation: orbitPulse 8s ease-in-out infinite;
}

.bg-orbit-2 {
  width: 400px;
  height: 400px;
  bottom: -150px;
  left: -100px;
  animation: orbitPulse 6s ease-in-out infinite reverse;
}

.bg-orbit-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 10%;
  animation: orbitPulse 10s ease-in-out infinite;
  border-color: rgba(59, 130, 246, 0.15);
}

@keyframes orbitPulse {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.05); }
}

/* Container */
.login-container {
  display: flex;
  width: 900px;
  height: 560px;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.5);
  position: relative;
  z-index: 1;
}

/* Brand panel (left) */
.brand-panel {
  width: 380px;
  background: linear-gradient(160deg, #f59e0b 0%, #d97706 50%, #92400e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.brand-panel::before {
  content: '';
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 40px;
}

.brand-icon svg {
  width: 90px;
  height: 90px;
  margin-bottom: 20px;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.2));
  animation: antFloat 3s ease-in-out infinite;
}

@keyframes antFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.brand-title {
  font-size: 36px;
  font-weight: 800;
  color: white;
  margin: 0 0 6px;
  letter-spacing: 4px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.brand-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 28px;
  letter-spacing: 8px;
}

.brand-divider {
  width: 50px;
  height: 3px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 2px;
  margin: 0 auto 28px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  text-align: left;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.feature-dot {
  width: 6px;
  height: 6px;
  background: white;
  border-radius: 50%;
  flex-shrink: 0;
}

/* Form panel (right) */
.form-panel {
  flex: 1;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-wrapper {
  width: 340px;
}

.form-header {
  margin-bottom: 32px;
}

.form-header h2 {
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 8px;
}

.form-header p {
  font-size: 14px;
  color: #9ca3af;
  margin: 0;
}

/* Form overrides */
.login-form :deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-form :deep(.el-form-item__error) {
  font-size: 12px;
  padding-top: 3px;
}

.input-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e5e7eb inset;
  padding: 4px 14px;
  transition: all 0.2s;
}

.login-form :deep(.el-input__wrapper:hover),
.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #f59e0b inset;
}

.login-form :deep(.el-input__prefix) {
  color: #9ca3af;
}

.login-btn {
  width: 100%;
  height: 46px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #f59e0b, #d97706);
  border: none;
  transition: all 0.3s;
  box-shadow: 0 4px 14px rgba(245, 158, 11, 0.35);
}

.login-btn:hover {
  background: linear-gradient(135deg, #d97706, #92400e);
  box-shadow: 0 6px 20px rgba(245, 158, 11, 0.45);
  transform: translateY(-1px);
}

.login-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.3);
}

.form-footer {
  text-align: center;
  margin-top: 24px;
}

.footer-text {
  font-size: 12px;
  color: #d1d5db;
}

/* Responsive */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    width: 95%;
    height: auto;
  }

  .brand-panel {
    width: 100%;
    height: 200px;
    padding: 30px 20px;
  }

  .brand-content {
    padding: 0;
  }

  .brand-icon svg {
    width: 60px;
    height: 60px;
  }

  .brand-title {
    font-size: 26px;
  }

  .brand-features {
    display: none;
  }

  .form-panel {
    padding: 30px 20px;
  }
}
</style>
