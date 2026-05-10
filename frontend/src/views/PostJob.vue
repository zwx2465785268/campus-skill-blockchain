<template>
  <div class="post-job">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-button text @click="$router.push('/company')">
            <el-icon><ArrowLeft /></el-icon>返回
          </el-button>
          <span class="header-title">发布兼职</span>
        </div>
      </el-header>
      <el-main>
        <el-card class="form-card">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
            <el-form-item label="学生ID" prop="userId">
              <el-input v-model="form.userId" placeholder="输入要指派的学生ID" />
            </el-form-item>
            <el-form-item label="兼职标题" prop="jobTitle">
              <el-input v-model="form.jobTitle" placeholder="如：前端开发实习生" />
            </el-form-item>
            <el-form-item label="企业名称" prop="company">
              <el-input v-model="form.company" placeholder="如：XX科技有限公司" />
            </el-form-item>
            <el-form-item label="工作描述" prop="jobInfo">
              <el-input v-model="form.jobInfo" type="textarea" :rows="4" placeholder="描述工作内容和要求" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">发布兼职</el-button>
              <el-button @click="$router.push('/company')">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addJob } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  userId: '',
  jobTitle: '',
  company: '',
  jobInfo: ''
})

const rules = {
  userId: [{ required: true, message: '请输入学生ID', trigger: 'blur' }],
  jobTitle: [{ required: true, message: '请输入兼职标题', trigger: 'blur' }],
  company: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  jobInfo: [{ required: true, message: '请输入工作描述', trigger: 'blur' }]
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await addJob(form)
    ElMessage.success('兼职发布成功')
    router.push('/company')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
}
.form-card {
  max-width: 640px;
  margin: 24px auto;
}
</style>
