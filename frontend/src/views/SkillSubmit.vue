<template>
  <div class="skill-submit-page modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-button text class="back-btn" @click="$router.push('/student')">
            <el-icon><ArrowLeft /></el-icon> 返回主页
          </el-button>
          <div class="divider"></div>
          <span class="header-title">提交技能认证</span>
        </div>
      </el-header>

      <el-main class="app-main">
        <div class="form-container">
          <!-- 顶部说明 -->
          <div class="page-tips">
            <el-icon color="#3b82f6"><InfoFilled /></el-icon>
            <span>如实填写技能信息，提交后将由老师审核。审核通过后将上链并为您增加信用分。</span>
          </div>

          <div class="form-card">
            <div class="form-section-title">
              <div class="section-dot"></div>
              技能详细信息
            </div>

            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-position="top"
              size="large"
              class="skill-form"
            >
              <el-form-item label="技能名称" prop="skillName">
                <el-input
                  v-model="form.skillName"
                  placeholder="如：Java开发、UI设计、数据分析等"
                  class="modern-input"
                >
                  <template #prefix><el-icon><MagicStick /></el-icon></template>
                </el-input>
              </el-form-item>

              <el-form-item label="技能描述与经验" prop="description">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="5"
                  placeholder="详细描述你的技能掌握程度、相关项目经验或学习经历..."
                  class="modern-textarea"
                />
              </el-form-item>

              <el-form-item label="上传证书图片（可选）" prop="imageUrl">
                <el-upload
                  class="image-uploader"
                  :auto-upload="true"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  :http-request="handleUpload"
                  accept="image/png,image/jpeg,image/gif,image/webp"
                >
                  <div v-if="imageUrl" class="upload-preview">
                    <img :src="imageUrl" class="preview-img" />
                    <div class="preview-mask">
                      <el-icon><EditPen /></el-icon>
                      <span>更换图片</span>
                    </div>
                  </div>
                  <div v-else class="upload-placeholder">
                    <el-icon :size="36" color="#94a3b8"><Plus /></el-icon>
                    <span>点击或拖拽上传证书图片</span>
                  </div>
                </el-upload>
              </el-form-item>

              <el-form-item label="证书或作品集链接（可选）" prop="certificateUrl">
                <el-input
                  v-model="form.certificateUrl"
                  placeholder="如：GitHub仓库、在线作品集或证书图片链接"
                  class="modern-input"
                >
                  <template #prefix><el-icon><Link /></el-icon></template>
                </el-input>
              </el-form-item>

              <div class="form-actions">
                <el-button size="large" class="cancel-btn" @click="$router.push('/student')">
                  取消
                </el-button>
                <el-button
                  type="primary"
                  size="large"
                  class="submit-btn"
                  :loading="loading"
                  @click="handleSubmit"
                >
                  <el-icon><Check /></el-icon>
                  提交认证
                </el-button>
              </div>
            </el-form>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, InfoFilled, MagicStick, Link, Check, Plus, EditPen } from '@element-plus/icons-vue'
import { submitSkill, uploadSkillImage } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const imageUrl = ref('')

const form = reactive({
  skillName: '',
  description: '',
  certificateUrl: '',
  imageUrl: ''
})

const rules = {
  skillName: [{ required: true, message: '请输入技能名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入技能描述', trigger: 'blur' }]
}

const beforeUpload = (file) => {
  const isValid = ['image/png', 'image/jpeg', 'image/gif', 'image/webp'].includes(file.type)
  if (!isValid) {
    ElMessage.error('仅支持 PNG/JPG/GIF/WebP 格式图片')
    return false
  }
  const maxSize = file.size / 1024 / 1024 < 5
  if (!maxSize) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleUpload = async (options) => {
  try {
    const res = await uploadSkillImage(options.file)
    if (res.code === 200) {
      form.imageUrl = res.data.url
      imageUrl.value = res.data.url
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch {
    ElMessage.error('图片上传失败')
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await submitSkill(form)
    ElMessage.success('技能提交成功，等待教师审核')
    router.push('/student')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.modern-dashboard {
  background: #f4f7fb;
  min-height: 100vh;
  font-family: 'Inter', 'PingFang SC', sans-serif;
}

/* Header */
.app-header {
  display: flex;
  align-items: center;
  background: #ffffff;
  height: 64px;
  padding: 0 32px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
  position: relative;
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 0;
}
.back-btn {
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  transition: color 0.2s;
  padding: 8px 12px;
}
.back-btn:hover { color: #3b82f6; }
.divider {
  width: 1px;
  height: 20px;
  background: #e2e8f0;
  margin: 0 16px;
}
.header-title {
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
}

/* Main */
.app-main {
  padding: 40px 32px;
}
.form-container {
  max-width: 860px;
  margin: 0 auto;
}

/* Tips Banner */
.page-tips {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(59, 130, 246, 0.06);
  border: 1px solid rgba(59, 130, 246, 0.15);
  border-radius: 10px;
  padding: 14px 20px;
  margin-bottom: 24px;
  font-size: 14px;
  color: #1e40af;
  line-height: 1.5;
}

/* Form Card */
.form-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 40px 48px;
  box-shadow: 0 4px 24px -4px rgba(0, 0, 0, 0.04);
}

.form-section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 28px;
  letter-spacing: 0.02em;
}
.section-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

/* Form Overrides */
.skill-form :deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  line-height: 2;
}

.modern-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1.5px #e2e8f0 inset;
  background: #f8fafc;
  height: 52px;
  transition: all 0.25s;
}
.modern-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1.5px #94a3b8 inset;
  background: #fff;
}
.modern-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset;
  background: #fff;
}
.modern-textarea :deep(.el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 0 0 1.5px #e2e8f0 inset;
  background: #f8fafc;
  padding: 14px 16px;
  font-family: 'Inter', 'PingFang SC', sans-serif;
  font-size: 14px;
  transition: all 0.25s;
  resize: none;
}
.modern-textarea :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1.5px #94a3b8 inset;
  background: #fff;
}
.modern-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset;
  background: #fff;
}

/* Form Actions */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 16px;
  padding-top: 28px;
  border-top: 1px solid #f1f5f9;
}
.cancel-btn {
  border-radius: 10px;
  font-weight: 600;
  padding: 12px 28px;
  color: #64748b;
  border-color: #e2e8f0;
  background: #f8fafc;
}
.cancel-btn:hover { background: #f1f5f9; }
.submit-btn {
  border-radius: 10px;
  font-weight: 600;
  padding: 12px 36px;
  font-size: 15px;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  border: none;
  box-shadow: 0 4px 14px rgba(59, 130, 246, 0.3);
  transition: all 0.25s;
}
.submit-btn:hover:not(:disabled) {
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
  transform: translateY(-1px);
}
.submit-btn:active {
  transform: translateY(0);
}

.image-uploader :deep(.el-upload) {
  border: 2px dashed #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  width: 100%;
  display: block;
}
.image-uploader :deep(.el-upload:hover) {
  border-color: #3b82f6;
}
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 32px;
  color: #94a3b8;
  font-size: 13px;
  background: #f8fafc;
  border-radius: 12px;
}
.upload-preview {
  position: relative;
  width: 100%;
  max-width: 200px;
  border-radius: 12px;
  overflow: hidden;
}
.preview-img {
  width: 100%;
  display: block;
}
.preview-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #fff;
  font-size: 13px;
  opacity: 0;
  transition: opacity 0.25s;
}
.upload-preview:hover .preview-mask {
  opacity: 1;
}
</style>
