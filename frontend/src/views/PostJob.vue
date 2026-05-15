<template>
  <div class="post-job-page modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-button text class="back-btn" @click="$router.push('/company')">
            <el-icon><ArrowLeft /></el-icon> 返回工作台
          </el-button>
          <div class="divider"></div>
          <span class="header-title">发布兼职</span>
        </div>
      </el-header>

      <el-main class="app-main">
        <div class="form-container">
          <!-- 顶部说明 -->
          <div class="page-tips">
            <el-icon color="#3b82f6"><InfoFilled /></el-icon>
            <span>请选择要指派的学生，填写兼职信息后发布。学生可在"兼职记录"中查看。</span>
          </div>

          <div class="form-card">
            <div class="form-section-title">
              <div class="section-dot"></div>
              指派学生
            </div>

            <!-- 学生搜索选择器 -->
            <div class="student-selector">
              <el-select
                v-model="selectedStudent"
                filterable
                remote
                :remote-method="filterStudents"
                :loading="studentsLoading"
                placeholder="搜索并选择学生用户名..."
                size="large"
                class="student-select"
                value-key="userId"
                @change="onStudentChange"
              >
                <el-option
                  v-for="s in filteredStudents"
                  :key="s.userId"
                  :label="s.username"
                  :value="s"
                >
                  <div class="student-option">
                    <div class="student-avatar">{{ s.username.charAt(0).toUpperCase() }}</div>
                    <div class="student-info">
                      <span class="student-name">{{ s.username }}</span>
                      <span class="student-id">ID: {{ s.userId }}</span>
                    </div>
                  </div>
                </el-option>
                <template #empty>
                  <div class="select-empty">
                    <el-icon><UserFilled /></el-icon>
                    <span>{{ studentsLoading ? '加载中...' : '未找到匹配的学生' }}</span>
                  </div>
                </template>
              </el-select>

              <!-- 已选学生信息卡片 -->
              <div class="selected-student-card" v-if="selectedStudent">
                <div class="selected-avatar">{{ selectedStudent.username.charAt(0).toUpperCase() }}</div>
                <div class="selected-info">
                  <div class="selected-name">{{ selectedStudent.username }}</div>
                  <div class="selected-id">用户ID: {{ selectedStudent.userId }}</div>
                </div>
                <el-tag type="success" effect="light" class="selected-badge">已选定</el-tag>
              </div>
            </div>

            <div class="form-section-title" style="margin-top: 32px;">
              <div class="section-dot"></div>
              兼职信息
            </div>

            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-position="top"
              size="large"
              class="job-form"
            >
              <el-row :gutter="24">
                <el-col :span="12">
                  <el-form-item label="兼职标题" prop="jobTitle">
                    <el-input
                      v-model="form.jobTitle"
                      placeholder="如：前端开发实习生、数据标注助手..."
                      class="modern-input"
                    >
                      <template #prefix><el-icon><Briefcase /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="企业名称" prop="company">
                    <el-input
                      v-model="form.company"
                      placeholder="如：XX科技有限公司"
                      class="modern-input"
                    >
                      <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="工作描述与要求" prop="jobInfo">
                <el-input
                  v-model="form.jobInfo"
                  type="textarea"
                  :rows="5"
                  placeholder="详细描述工作内容、技能要求、工作时间、薪酬待遇等..."
                  class="modern-textarea"
                />
              </el-form-item>

              <div class="form-actions">
                <el-button size="large" class="cancel-btn" @click="$router.push('/company')">
                  取消
                </el-button>
                <el-button
                  type="primary"
                  size="large"
                  class="submit-btn"
                  :loading="loading"
                  :disabled="!selectedStudent"
                  @click="handleSubmit"
                >
                  <el-icon><Promotion /></el-icon>
                  发布兼职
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, InfoFilled, UserFilled, OfficeBuilding, Promotion } from '@element-plus/icons-vue'
import { addJob, listStudents } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const studentsLoading = ref(false)

// 学生列表（全量从后端拉取，前端过滤）
const allStudents = ref([])
const filteredStudents = ref([])
const selectedStudent = ref(null)

const form = reactive({
  jobTitle: '',
  company: '',
  jobInfo: ''
})

const rules = {
  jobTitle: [{ required: true, message: '请输入兼职标题', trigger: 'blur' }],
  company: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  jobInfo: [{ required: true, message: '请输入工作描述', trigger: 'blur' }]
}

// 加载所有学生列表
const loadStudents = async () => {
  studentsLoading.value = true
  try {
    const res = await listStudents()
    allStudents.value = res.data || []
    filteredStudents.value = allStudents.value
  } catch (e) {
    ElMessage.error('加载学生列表失败')
  } finally {
    studentsLoading.value = false
  }
}

// 搜索过滤
const filterStudents = (query) => {
  if (!query) {
    filteredStudents.value = allStudents.value
    return
  }
  filteredStudents.value = allStudents.value.filter(s =>
    s.username.toLowerCase().includes(query.toLowerCase())
  )
}

const onStudentChange = (val) => {
  selectedStudent.value = val
}

const handleSubmit = async () => {
  if (!selectedStudent.value) {
    ElMessage.warning('请先选择要指派的学生')
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await addJob({
      studentUsername: selectedStudent.value.username,
      jobTitle: form.jobTitle,
      company: form.company,
      jobInfo: form.jobInfo
    })
    ElMessage.success('兼职发布成功！')
    router.push('/company')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStudents()
})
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
  margin-bottom: 20px;
  letter-spacing: 0.02em;
}
.section-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

/* Student Selector */
.student-selector { display: flex; flex-direction: column; gap: 16px; }

.student-select { width: 100%; }
.student-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1.5px #e2e8f0 inset;
  background: #f8fafc;
  height: 52px;
  transition: all 0.25s;
}
.student-select :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1.5px #94a3b8 inset;
  background: #fff;
}
.student-select :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset;
  background: #fff;
}

/* Student Option in Dropdown */
.student-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
}
.student-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1, #3b82f6);
  color: white;
  font-weight: 700;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.student-info { display: flex; flex-direction: column; gap: 2px; }
.student-name { font-size: 14px; font-weight: 600; color: #1e293b; }
.student-id { font-size: 12px; color: #94a3b8; font-family: monospace; }

/* Empty state in dropdown */
.select-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  color: #94a3b8;
  font-size: 13px;
}

/* Selected Student Info Card */
.selected-student-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, #eff6ff 0%, #f5f3ff 100%);
  border: 1.5px solid #c7d2fe;
  border-radius: 12px;
  padding: 16px 20px;
  animation: fadeIn 0.3s ease;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}
.selected-avatar {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: linear-gradient(135deg, #6366f1, #3b82f6);
  color: white;
  font-weight: 800;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}
.selected-info { flex: 1; }
.selected-name { font-size: 16px; font-weight: 700; color: #1e1b4b; margin-bottom: 2px; }
.selected-id { font-size: 12px; color: #6366f1; font-family: monospace; background: rgba(99, 102, 241, 0.08); padding: 2px 8px; border-radius: 4px; display: inline-block; }
.selected-badge { border: none; font-weight: 600; }

/* Job Form */
.job-form { margin-top: 8px; }
.job-form :deep(.el-form-item__label) {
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
  margin-top: 8px;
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
.submit-btn:disabled {
  opacity: 0.5;
  background: linear-gradient(135deg, #94a3b8, #94a3b8);
  box-shadow: none;
}
</style>
