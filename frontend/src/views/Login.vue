<template>
  <div class="auth-page">
    <div class="auth-left">
      <div class="brand-inner">
        <div class="brand-icon">
          <el-icon :size="52"><School /></el-icon>
        </div>
        <h1 class="brand-title">校园技能认证平台</h1>
        <p class="brand-desc">基于区块链的可信技能认证系统</p>
        <ul class="brand-features">
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>区块链可信存证</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>技能认证与管理</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>校企精准对接</span>
          </li>
        </ul>
      </div>
      <div class="brand-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
    </div>

    <div class="auth-right">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的账号以继续</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="submit-btn"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>

          <div class="form-footer">
            <span>还没有账号？</span>
            <el-link type="primary" :underline="false" @click="$router.push('/register')">
              立即注册
            </el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { User, Lock, School, CircleCheck } from '@element-plus/icons-vue'
import { login } from '../api'

const router = useRouter()
const store = useStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const roleRedirect = {
  '学生': '/student',
  '老师': '/teacher',
  '企业': '/company',
  '管理员': '/admin'
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(form)
    store.commit('setLoginInfo', {
      token: res.data.token,
      userId: res.data.userId,
      username: res.data.username,
      role: res.data.role
    })
    router.push(roleRedirect[res.data.role] || '/student')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: flex;
  min-height: 100vh;
  font-family: 'Open Sans', 'PingFang SC', sans-serif;
}

/* ====== Left Brand Panel ====== */
.auth-left {
  flex: 0 0 42%;
  background: #1e40af;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 60px 48px;
}

.brand-inner {
  position: relative;
  z-index: 2;
  max-width: 400px;
  text-align: center;
}

.brand-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 96px;
  height: 96px;
  background: rgba(255, 255, 255, 0.12);
  border: 2px solid rgba(255, 255, 255, 0.25);
  border-radius: 24px;
  margin-bottom: 28px;
  color: #ffffff;
}

.brand-title {
  font-family: 'Poppins', 'PingFang SC', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 12px;
  letter-spacing: -0.5px;
}

.brand-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.75);
  margin: 0 0 36px;
  line-height: 1.6;
}

.brand-features {
  list-style: none;
  padding: 0;
  margin: 0;
  text-align: left;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 15px;
  padding: 10px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.brand-features li:last-child {
  border-bottom: none;
}

.brand-features .el-icon {
  color: #60a5fa;
  flex-shrink: 0;
}

/* Decorative shapes */
.brand-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  border: 2px solid rgba(255, 255, 255, 0.08);
  border-radius: 32px;
}

.shape-1 {
  width: 280px;
  height: 280px;
  top: -60px;
  right: -60px;
}

.shape-2 {
  width: 180px;
  height: 180px;
  bottom: -40px;
  left: -40px;
}

.shape-3 {
  width: 120px;
  height: 120px;
  top: 50%;
  right: 20px;
  transform: translateY(-50%);
}

/* ====== Right Form Panel ====== */
.auth-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
  background: #ffffff;
}

.form-wrapper {
  width: 100%;
  max-width: 400px;
}

.form-header {
  margin-bottom: 36px;
}

.form-header h2 {
  font-family: 'Poppins', 'PingFang SC', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: #1e3a8a;
  margin: 0 0 8px;
}

.form-header p {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

/* ====== Form Overrides ====== */
.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  border: 1.5px solid #e2e8f0;
  box-shadow: none;
  background: #f8fafc;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: #94a3b8;
  background: #ffffff;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6;
  background: #ffffff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.login-form :deep(.el-input__inner) {
  font-size: 15px;
  color: #1e293b;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}

/* ====== Submit Button ====== */
.submit-btn {
  width: 100%;
  height: 48px;
  font-family: 'Poppins', 'PingFang SC', sans-serif;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 8px;
  border: none;
  background: #3b82f6;
  transition: background 0.2s ease, transform 0.15s ease;
}

.submit-btn:hover {
  background: #2563eb;
}

.submit-btn:active {
  transform: scale(0.98);
}

.submit-btn :deep(.el-icon) {
  margin-right: 0;
}

/* ====== Footer ====== */
.form-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  margin-top: 28px;
  font-size: 14px;
  color: #64748b;
}

.form-footer :deep(.el-link) {
  font-size: 14px;
  font-weight: 600;
  color: #3b82f6;
}

.form-footer :deep(.el-link:hover) {
  color: #2563eb;
}

/* ====== Responsive ====== */
@media (max-width: 768px) {
  .auth-page {
    flex-direction: column;
  }

  .auth-left {
    flex: 0 0 auto;
    padding: 40px 28px;
  }

  .brand-title {
    font-size: 22px;
  }

  .brand-desc {
    font-size: 14px;
    margin-bottom: 24px;
  }

  .brand-icon {
    width: 72px;
    height: 72px;
    margin-bottom: 20px;
  }

  .brand-features li {
    font-size: 14px;
    padding: 8px 0;
  }

  .brand-shapes {
    display: none;
  }

  .auth-right {
    padding: 36px 24px;
  }

  .form-header h2 {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .auth-left {
    padding: 32px 20px;
  }

  .brand-title {
    font-size: 20px;
  }

  .auth-right {
    padding: 28px 20px;
  }
}
</style>
