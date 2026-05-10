<template>
  <div class="auth-page">
    <div class="auth-left">
      <div class="brand-inner">
        <div class="brand-icon">
          <el-icon :size="52"><UserFilled /></el-icon>
        </div>
        <h1 class="brand-title">加入我们</h1>
        <p class="brand-desc">创建您的账号，开启技能认证之旅</p>
        <ul class="brand-features">
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>提交技能认证</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>积累信用评分</span>
          </li>
          <li>
            <el-icon><CircleCheck /></el-icon>
            <span>发现优质兼职机会</span>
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
          <h2>创建账号</h2>
          <p>填写信息以注册新账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          class="register-form"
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
              <el-option label="企业" value="企业" />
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, UserFilled, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  role: '学生'
})

const validateConfirmPassword = (_rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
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
      role: form.role
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
.register-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  border: 1.5px solid #e2e8f0;
  box-shadow: none;
  background: #f8fafc;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.register-form :deep(.el-input__wrapper:hover) {
  border-color: #94a3b8;
  background: #ffffff;
}

.register-form :deep(.el-input__wrapper.is-focus) {
  border-color: #3b82f6;
  background: #ffffff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.register-form :deep(.el-input__inner) {
  font-size: 15px;
  color: #1e293b;
}

.register-form :deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}

/* Select Overrides */
.role-select {
  width: 100%;
}

.register-form :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
  border: 1.5px solid #e2e8f0;
  box-shadow: none;
  background: #f8fafc;
}

.register-form :deep(.el-select .el-input__wrapper:hover) {
  border-color: #94a3b8;
  background: #ffffff;
}

.register-form :deep(.el-select .el-input.is-focus .el-input__wrapper) {
  border-color: #3b82f6;
  background: #ffffff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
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
