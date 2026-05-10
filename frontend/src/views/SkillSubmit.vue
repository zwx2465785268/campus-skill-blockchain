<template>
  <div class="skill-submit">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-button text @click="$router.push('/student')">
            <el-icon><ArrowLeft /></el-icon>返回
          </el-button>
          <span class="header-title">提交技能认证</span>
        </div>
      </el-header>
      <el-main>
        <el-card class="form-card">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large">
            <el-form-item label="技能名称" prop="skillName">
              <el-input v-model="form.skillName" placeholder="如：Java开发、UI设计、数据分析" />
            </el-form-item>
            <el-form-item label="技能描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="4"
                placeholder="描述你的技能水平、相关经历或项目经验" />
            </el-form-item>
            <el-form-item label="证书链接" prop="certificateUrl">
              <el-input v-model="form.certificateUrl" placeholder="可选，技能证书或作品链接" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="handleSubmit">提交认证</el-button>
              <el-button @click="$router.push('/student')">取消</el-button>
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
import { submitSkill } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  skillName: '',
  description: '',
  certificateUrl: ''
})

const rules = {
  skillName: [{ required: true, message: '请输入技能名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入技能描述', trigger: 'blur' }]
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
