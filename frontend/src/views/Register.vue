<template>
  <div class="auth-page">
    <!-- 环境光晕背景 -->
    <div class="ambient-bg">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
      <div class="orb orb-4"></div>
    </div>

    <!-- 左侧品牌区 -->
    <div class="auth-left">
      <div class="brand-inner">
        <div class="brand-icon">
          <el-icon :size="48"><UserFilled /></el-icon>
        </div>
        <h1 class="brand-title">加入我们</h1>
        <p class="brand-desc">创建您的账号，开启技能认证之旅</p>
        <ul class="brand-features">
          <li>
            <span class="feature-dot"></span>
            <span>提交技能认证</span>
          </li>
          <li>
            <span class="feature-dot"></span>
            <span>积累信用评分</span>
          </li>
          <li>
            <span class="feature-dot"></span>
            <span>发现优质兼职机会</span>
          </li>
        </ul>
      </div>
      <!-- 左侧装饰线条 -->
      <div class="left-deco">
        <svg viewBox="0 0 400 600" fill="none" xmlns="http://www.w3.org/2000/svg" preserveAspectRatio="xMidYMid slice">
          <circle cx="320" cy="80" r="180" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
          <circle cx="320" cy="80" r="120" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
          <circle cx="80" cy="520" r="140" stroke="rgba(255,255,255,0.06)" stroke-width="1"/>
          <line x1="0" y1="300" x2="400" y2="300" stroke="rgba(255,255,255,0.04)" stroke-width="1"/>
          <line x1="200" y1="0" x2="200" y2="600" stroke="rgba(255,255,255,0.04)" stroke-width="1"/>
        </svg>
      </div>
    </div>

    <!-- 右侧表单区 -->
    <div class="auth-right">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>创建账号</h2>
          <p>填写信息以注册新账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          class="login-form"
          @keyup.enter="handleRegister"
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

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="role">
            <el-select
              v-model="form.role"
              placeholder="选择角色"
              class="role-select"
            >
              <el-option label="学生" value="学生" />
              <el-option label="老师" value="老师" />
              <el-option label="校级审核员" value="校级审核员" />
              <el-option label="企业" value="企业" />
            </el-select>
          </el-form-item>

          <el-form-item v-if="form.role === '学生'" prop="teacherId" label="选择指导教师">
            <el-select v-model="form.teacherId" placeholder="选择指导教师" class="role-select" filterable>
              <el-option v-for="t in teacherList" :key="t.userId" :label="t.username" :value="t.userId" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="submit-btn"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form-item>

          <div class="form-footer">
            <span>已有账号？</span>
            <el-link type="primary" :underline="false" @click="$router.push('/login')">
              返回登录
            </el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, UserFilled, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register, listTeachers } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const teacherList = ref([])

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  role: '学生',
  teacherId: ''
})

watch(() => form.role, async (role) => {
  if (role === '学生') {
    try {
      const res = await listTeachers()
      teacherList.value = res.data || []
    } catch { teacherList.value = [] }
  }
}, { immediate: true })

const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleRegister = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register({
      username: form.username,
      password: form.password,
      role: form.role,
      teacherId: form.role === '学生' ? form.teacherId || null : null
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Noto+Serif+SC:wght@400;600&display=swap');

/* ====== 全局容器 ====== */
.auth-page {
  display: flex;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  font-family: 'Inter', 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ====== 环境光晕背景 ====== */
.ambient-bg {
  position: fixed;
  inset: 0;
  background: linear-gradient(135deg, #f0f2ff 0%, #f8f0ff 40%, #fff0f6 70%, #f0f8ff 100%);
  z-index: 0;
  pointer-events: none;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(72px);
  opacity: 0.55;
}

.orb-1 {
  width: 480px;
  height: 480px;
  top: -120px;
  left: -80px;
  background: radial-gradient(circle, #c7d2fe 0%, #a5b4fc 60%, transparent 100%);
  animation: floatOrb 12s ease-in-out infinite;
}

.orb-2 {
  width: 360px;
  height: 360px;
  bottom: -80px;
  right: 30%;
  background: radial-gradient(circle, #fbcfe8 0%, #f9a8d4 60%, transparent 100%);
  animation: floatOrb 16s ease-in-out infinite reverse;
}

.orb-3 {
  width: 280px;
  height: 280px;
  top: 40%;
  right: 80px;
  background: radial-gradient(circle, #bfdbfe 0%, #93c5fd 60%, transparent 100%);
  animation: floatOrb 10s ease-in-out infinite 2s;
}

.orb-4 {
  width: 200px;
  height: 200px;
  bottom: 20%;
  left: 38%;
  background: radial-gradient(circle, #ddd6fe 0%, #c4b5fd 60%, transparent 100%);
  animation: floatOrb 14s ease-in-out infinite 4s;
}

@keyframes floatOrb {
  0%, 100% { transform: translateY(0) scale(1); }
  33%       { transform: translateY(-24px) scale(1.04); }
  66%       { transform: translateY(16px) scale(0.97); }
}

/* ====== 左侧品牌面板 ====== */
.auth-left {
  flex: 0 0 44%;
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 52px;
  /* 深色磨砂玻璃 */
  background: rgba(15, 18, 38, 0.82);
  backdrop-filter: blur(32px) saturate(1.4);
  -webkit-backdrop-filter: blur(32px) saturate(1.4);
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  overflow: hidden;
}

.left-deco {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.left-deco svg {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-inner {
  position: relative;
  z-index: 2;
  max-width: 360px;
  animation: slideInLeft 0.7s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes slideInLeft {
  from { opacity: 0; transform: translateX(-32px); }
  to   { opacity: 1; transform: translateX(0); }
}

/* 品牌图标 */
.brand-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 84px;
  height: 84px;
  margin-bottom: 32px;
  border-radius: 20px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.3) 0%, rgba(99, 102, 241, 0.25) 100%);
  border: 1px solid rgba(139, 92, 246, 0.4);
  box-shadow:
    0 0 0 6px rgba(139, 92, 246, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.12);
  color: #c4b5fd;
  transition: transform 0.3s ease;
}

.brand-icon:hover {
  transform: rotate(-4deg) scale(1.05);
}

.brand-title {
  font-family: 'Noto Serif SC', 'PingFang SC', serif;
  font-size: 26px;
  font-weight: 600;
  color: #f1f5f9;
  margin: 0 0 10px;
  letter-spacing: 0.02em;
  line-height: 1.3;
}

.brand-desc {
  font-size: 14px;
  color: rgba(148, 163, 184, 0.85);
  margin: 0 0 40px;
  line-height: 1.7;
  letter-spacing: 0.02em;
}

/* Feature list */
.brand-features {
  list-style: none;
  padding: 0;
  margin: 0;
}

.brand-features li {
  display: flex;
  align-items: center;
  gap: 14px;
  color: rgba(203, 213, 225, 0.8);
  font-size: 14px;
  padding: 13px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  letter-spacing: 0.03em;
  transition: color 0.2s;
}

.brand-features li:last-child {
  border-bottom: none;
}

.brand-features li:hover {
  color: rgba(226, 232, 240, 0.95);
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: linear-gradient(135deg, #a78bfa, #818cf8);
  box-shadow: 0 0 8px rgba(167, 139, 250, 0.6);
  flex-shrink: 0;
}

/* ====== 右侧表单区 ====== */
.auth-right {
  flex: 1;
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
}

/* 磨砂玻璃卡片 */
.form-wrapper {
  width: 100%;
  max-width: 400px;
  background: rgba(255, 255, 255, 0.62);
  backdrop-filter: blur(24px) saturate(1.6);
  -webkit-backdrop-filter: blur(24px) saturate(1.6);
  border: 1px solid rgba(255, 255, 255, 0.85);
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow:
    0 2px 0 rgba(255, 255, 255, 0.9) inset,
    0 24px 64px rgba(99, 102, 241, 0.08),
    0 8px 24px rgba(0, 0, 0, 0.06);
  animation: slideInUp 0.65s cubic-bezier(0.22, 1, 0.36, 1) both 0.1s;
}

@keyframes slideInUp {
  from { opacity: 0; transform: translateY(28px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* 表单头部 */
.form-header {
  margin-bottom: 36px;
}

.form-header h2 {
  font-family: 'Noto Serif SC', 'PingFang SC', serif;
  font-size: 26px;
  font-weight: 600;
  color: #1e1b4b;
  margin: 0 0 6px;
  letter-spacing: 0.01em;
}

.form-header p {
  font-size: 14px;
  color: #94a3b8;
  margin: 0;
  letter-spacing: 0.02em;
}

/* ====== 表单输入框覆盖 ====== */
.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper),
.login-form :deep(.el-select .el-input__wrapper) {
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(199, 210, 254, 0.6);
  box-shadow: none;
  height: 48px;
  transition: all 0.25s ease;
}

.login-form :deep(.el-input__wrapper:hover),
.login-form :deep(.el-select .el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.88);
  border-color: rgba(139, 92, 246, 0.4);
}

.login-form :deep(.el-input__wrapper.is-focus),
.login-form :deep(.el-select .el-input.is-focus .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border-color: #8b5cf6;
  box-shadow: 0 0 0 3px rgba(139, 92, 246, 0.12);
}

.login-form :deep(.el-input__inner) {
  font-size: 14.5px;
  color: #1e1b4b;
  font-family: 'Inter', 'PingFang SC', sans-serif;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #b0b8cc;
}

.login-form :deep(.el-input__prefix-icon) {
  color: #a78bfa;
}

.login-form :deep(.el-form-item__error) {
  font-size: 12px;
  color: #f472b6;
}

/* Select Extra */
.role-select {
  width: 100%;
}

/* ====== 提交按钮 ====== */
.login-form :deep(.el-form-item:last-of-type) {
  margin-bottom: 0;
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-family: 'Inter', 'PingFang SC', sans-serif;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.05em;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #7c3aed 0%, #6366f1 50%, #818cf8 100%);
  background-size: 200% 200%;
  background-position: 0% 50%;
  box-shadow:
    0 4px 16px rgba(99, 102, 241, 0.35),
    0 1px 0 rgba(255, 255, 255, 0.15) inset;
  color: #ffffff;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255,255,255,0.12) 0%, transparent 60%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.submit-btn:hover {
  background-position: 100% 50%;
  box-shadow:
    0 6px 24px rgba(99, 102, 241, 0.45),
    0 1px 0 rgba(255, 255, 255, 0.2) inset;
  transform: translateY(-1px);
}

.submit-btn:hover::before {
  opacity: 1;
}

.submit-btn:active {
  transform: translateY(0) scale(0.985);
  box-shadow: 0 2px 10px rgba(99, 102, 241, 0.3);
}

/* ====== 注册链接 ====== */
.form-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  margin-top: 24px;
  font-size: 13.5px;
  color: #94a3b8;
}

.form-footer :deep(.el-link) {
  font-size: 13.5px;
  font-weight: 600;
  color: #7c3aed;
}

.form-footer :deep(.el-link:hover) {
  color: #6366f1;
}

/* ====== 响应式 ====== */
@media (max-width: 768px) {
  .auth-page {
    flex-direction: column;
  }

  .auth-left {
    flex: 0 0 auto;
    padding: 40px 28px;
    border-right: none;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  }

  .brand-title {
    font-size: 22px;
  }

  .brand-desc {
    font-size: 13px;
    margin-bottom: 24px;
  }

  .brand-icon {
    width: 68px;
    height: 68px;
    margin-bottom: 20px;
  }

  .brand-features li {
    font-size: 13px;
    padding: 10px 0;
  }

  .auth-right {
    padding: 36px 24px;
  }

  .form-wrapper {
    padding: 36px 28px;
  }

  .form-header h2 {
    font-size: 22px;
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
    padding: 28px 16px;
  }

  .form-wrapper {
    padding: 32px 20px;
    border-radius: 18px;
  }
}
</style>
