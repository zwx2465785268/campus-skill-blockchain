<template>
  <div class="company-dashboard modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-box logo-company">
            <el-icon :size="24"><OfficeBuilding /></el-icon>
          </div>
          <span class="header-title">企业工作台</span>
        </div>
        <div class="header-right">
          <el-tag type="primary" size="large" effect="light" class="user-tag">{{ store.state.username }}</el-tag>
          <el-tag effect="dark" type="info" class="role-tag">企业</el-tag>
          <el-button type="danger" text class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="app-main">
        <div class="page-container">
          <!-- 统计卡片 -->
          <el-row :gutter="24" class="stat-row">
            <el-col :span="6" v-for="(card, i) in statCards" :key="i">
              <div class="dashboard-card stat-card">
                <div class="stat-icon-wrapper" :style="{ backgroundColor: card.bg }">
                  <el-icon :size="28" :color="card.color"><component :is="card.icon" /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ card.value }}</div>
                  <div class="stat-label">{{ card.label }}</div>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="24" class="layout-row">
            <el-col :span="8">
              <div class="dashboard-card feature-card">
                <div class="card-header">
                  <span class="card-title">查询学生信用</span>
                </div>
                <div class="search-toolbar">
                  <el-select
                    v-model="queryUserId"
                    filterable
                    remote
                    :remote-method="filterStudents"
                    :loading="studentsLoading"
                    placeholder="搜索并选择学生..."
                    class="modern-select"
                    style="flex: 1"
                    @change="queryCreditInfo"
                  >
                    <el-option
                      v-for="s in filteredStudents"
                      :key="s.userId"
                      :label="s.username"
                      :value="s.userId"
                    >
                      <span style="font-weight: 500;">{{ s.username }}</span>
                    </el-option>
                  </el-select>
                  <el-button type="primary" class="action-btn" @click="queryCreditInfo">查询</el-button>
                </div>
                
                <div v-if="creditInfo" class="credit-result">
                  <el-progress type="dashboard" :percentage="creditInfo.creditScore" :color="scoreColor(creditInfo.creditScore)" :stroke-width="12" :width="140">
                    <template #default="{ percentage }">
                      <div class="score-display">
                        <span class="score-number">{{ percentage }}</span>
                        <span class="score-unit">分</span>
                      </div>
                    </template>
                  </el-progress>
                  <div class="credit-meta">
                    <div class="meta-item">
                      <span class="meta-label">更新时间:</span>
                      <span class="meta-value">{{ creditInfo.lastUpdate || '-' }}</span>
                    </div>
                    <div class="meta-item">
                      <span class="meta-label">链上TxID:</span>
                      <span class="meta-value hash-value" :title="creditInfo.txId">{{ creditInfo.txId || '暂无' }}</span>
                    </div>
                  </div>
                </div>
                <el-empty v-else description="输入ID查询信用报告" :image-size="80" />
              </div>
            </el-col>
            <el-col :span="8">
              <div class="dashboard-card feature-card">
                <div class="card-header">
                  <span class="card-title">兼职状态分布</span>
                </div>
                <div class="chart-wrapper">
                  <v-chart v-if="jobs.length" :option="jobPieOption" style="height:220px" autoresize />
                  <el-empty v-else description="暂无兼职数据" :image-size="80" />
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="dashboard-card feature-card quick-action-card">
                <div class="card-header">
                  <span class="card-title">发布兼职</span>
                </div>
                <div class="quick-action-content">
                  <div class="quick-post-icon">
                    <el-icon :size="48" color="#3b82f6"><DocumentAdd /></el-icon>
                  </div>
                  <p class="quick-post-tip">为校园学生发布兼职与实习机会<br/>完成后可对学生的表现进行链上评价</p>
                  <el-button type="primary" size="large" class="post-btn action-btn" @click="$router.push('/company/post-job')">
                    <el-icon><Plus /></el-icon> 立即发布新兼职
                  </el-button>
                </div>
              </div>
            </el-col>
          </el-row>

          <div class="dashboard-card table-card">
            <div class="card-header toolbar">
              <span class="card-title">兼职记录管理</span>
              <div class="table-actions">
                <el-radio-group v-model="statusFilter" class="modern-radio" @change="loadJobs(1)">
                  <el-radio-button value="">全部</el-radio-button>
                  <el-radio-button value="进行中">进行中</el-radio-button>
                  <el-radio-button value="已完成">已完成</el-radio-button>
                </el-radio-group>
                <el-button type="primary" plain class="action-btn" :loading="jobsLoading" @click="loadJobs(1)">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </div>
            </div>
            
            <el-table :data="filteredJobs" class="modern-table" v-loading="jobsLoading" empty-text="暂无兼职记录">
              <el-table-column prop="jobTitle" label="兼职标题" min-width="200">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.jobTitle }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="studentUsername" label="学生" width="120">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.studentUsername }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="120" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" effect="light" round class="status-badge">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="evaluationScore" label="评分" width="100" align="center">
                <template #default="{ row }">
                  <span v-if="row.evaluationScore != null" class="score-badge">{{ row.evaluationScore }} 分</span>
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="140" fixed="right" align="center">
                <template #default="{ row }">
                  <el-button v-if="row.status === '进行中'" type="primary" size="small" class="op-btn" @click="showEvaluate(row)">评价并完结</el-button>
                  <span v-else class="empty-text">已评价</span>
                </template>
              </el-table-column>
            </el-table>
            
            <div class="pagination-wrap" v-if="jobsTotal > 0">
              <el-pagination
                v-model:current-page="jobsPage"
                :page-size="jobsSize"
                :total="jobsTotal"
                background
                layout="total, prev, pager, next"
                @current-change="loadJobs"
              />
            </div>
          </div>

          <!-- 已认证技能浏览（仅校级通过后可见） -->
          <div class="dashboard-card table-card" style="margin-top: 24px;">
            <div class="card-header toolbar">
              <span class="card-title">已认证学生技能（可招聘参考）</span>
              <el-button type="primary" class="action-btn" :loading="approvedSkillsLoading" @click="loadApprovedSkills(1)">刷新列表</el-button>
            </div>
            
            <el-table :data="approvedSkills" class="modern-table" v-loading="approvedSkillsLoading" empty-text="暂无已认证的学生技能">
              <el-table-column prop="skillName" label="技能名称" min-width="150">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.skillName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" show-overflow-tooltip min-width="200" />
              <el-table-column prop="verifyDate" label="认证通过时间" width="170">
                <template #default="{ row }">
                  <span class="time-text">{{ row.verifyDate || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="证书" width="100" align="center">
                <template #default="{ row }">
                  <el-link v-if="row.certificateUrl" :href="row.certificateUrl" target="_blank" type="primary" :underline="false">查看</el-link>
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
              <el-table-column label="证书图片" width="80" align="center">
                <template #default="{ row }">
                  <el-image v-if="row.imageUrl" :src="row.imageUrl" :preview-src-list="[row.imageUrl]" style="width:40px;height:40px;border-radius:6px" fit="cover" />
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
            </el-table>
            
            <div class="pagination-wrap" v-if="approvedSkillsTotal > 0">
              <el-pagination
                v-model:current-page="approvedSkillsPage"
                :page-size="approvedSkillsSize"
                :total="approvedSkillsTotal"
                background
                layout="total, prev, pager, next"
                @current-change="loadApprovedSkills"
              />
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="evaluateDialog" title="评价学生" width="460px" class="modern-dialog" destroy-on-close>
      <div class="dialog-body">
        <el-form :model="evaluateForm" label-position="top">
          <el-form-item label="学生表现评分 (最高10分)">
            <el-rate 
              v-model="evaluateForm.score" 
              :max="10" 
              show-score 
              text-color="#f59e0b"
              score-template="{value} 分"
              class="modern-rate"
            />
          </el-form-item>
          <el-form-item label="评价内容与反馈">
            <el-input 
              v-model="evaluateForm.comment" 
              type="textarea" 
              :rows="4" 
              placeholder="请输入对该学生的评价内容，将上链存证..."
              class="modern-textarea"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="evaluateDialog = false" class="dialog-btn">取消</el-button>
          <el-button type="primary" @click="confirmEvaluate" class="dialog-btn">提交评价上链</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { OfficeBuilding, Document, Finished, DataAnalysis, Search, DocumentAdd, Plus, Refresh } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { queryCredit, companyJobsPage, evaluateJob, listStudents } from '../api'
import { approvedSkillsPage as fetchApprovedSkillsPage } from '../api'

use([CanvasRenderer, PieChart, TitleComponent, TooltipComponent, LegendComponent])

const store = useStore()
const router = useRouter()
const queryUserId = ref('')
const creditInfo = ref(null)
const jobs = ref([])
const jobsLoading = ref(false)
const evaluateDialog = ref(false)
const currentJob = ref(null)
const evaluateForm = ref({ score: 5, comment: '' })

const approvedSkills = ref([])
const approvedSkillsLoading = ref(false)
const approvedSkillsPage = ref(1)
const approvedSkillsSize = ref(10)
const approvedSkillsTotal = ref(0)

const jobsPage = ref(1)
const jobsSize = ref(10)
const jobsTotal = ref(0)
const statusFilter = ref('')

const studentsLoading = ref(false)
const allStudents = ref([])
const filteredStudents = ref([])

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

const filterStudents = (query) => {
  if (!query) {
    filteredStudents.value = allStudents.value
    return
  }
  filteredStudents.value = allStudents.value.filter(s =>
    s.username.toLowerCase().includes(query.toLowerCase())
  )
}

const filteredJobs = computed(() => {
  if (!statusFilter.value) return jobs.value
  return jobs.value.filter(j => j.status === statusFilter.value)
})

const statCards = computed(() => {
  const list = jobs.value
  const total = list.length
  const done = list.filter(j => j.status === '已完成').length
  const active = list.filter(j => j.status === '进行中').length
  const scores = list.filter(j => j.evaluationScore != null).map(j => j.evaluationScore)
  const avg = scores.length ? (scores.reduce((a, b) => a + b, 0) / scores.length).toFixed(1) : '0'
  return [
    { label: '已发布兼职', value: total, icon: Document, color: '#3b82f6', bg: '#eff6ff' },
    { label: '已完成', value: done, icon: Finished, color: '#10b981', bg: '#ecfdf5' },
    { label: '进行中', value: active, icon: DataAnalysis, color: '#f59e0b', bg: '#fffbeb' },
    { label: '平均评分', value: avg, icon: DataAnalysis, color: '#8b5cf6', bg: '#f5f3ff' }
  ]
})

const jobPieOption = computed(() => {
  const list = jobs.value
  const done = list.filter(j => j.status === '已完成').length
  const active = list.filter(j => j.status === '进行中').length
  return {
    tooltip: { trigger: 'item', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
    legend: { bottom: 0, icon: 'circle', textStyle: { color: '#64748b' } },
    series: [{
      type: 'pie',
      radius: ['50%', '80%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      emphasis: { label: { show: true, fontWeight: 'bold' } },
      data: [
        { value: done, name: '已完成', itemStyle: { color: '#10b981' } },
        { value: active, name: '进行中', itemStyle: { color: '#f59e0b' } }
      ]
    }]
  }
})

const scoreColor = (s) => {
  if (s >= 90) return '#10b981'
  if (s >= 70) return '#3b82f6'
  if (s >= 50) return '#f59e0b'
  return '#ef4444'
}

const queryCreditInfo = async () => {
  if (!queryUserId.value) return
  try {
    const res = await queryCredit(queryUserId.value)
    creditInfo.value = res.data
  } catch {}
}

const loadJobs = async (page = 1) => {
  jobsLoading.value = true
  try {
    const res = await companyJobsPage(page, jobsSize.value)
    jobs.value = res.data.records || []
    jobsTotal.value = res.data.total || 0
    jobsPage.value = page
  } finally {
    jobsLoading.value = false
  }
}

const showEvaluate = (row) => {
  currentJob.value = row
  evaluateForm.value = { score: 5, comment: '' }
  evaluateDialog.value = true
}

const confirmEvaluate = async () => {
  try {
    await ElMessageBox.confirm(
      '评价一旦上链将永久记录且无法修改，是否确认提交？',
      '上链二次确认',
      {
        confirmButtonText: '确认上链',
        cancelButtonText: '我再想想',
        type: 'warning'
      }
    )
  } catch {
    return // 用户取消
  }

  try {
    await evaluateJob({
      jobId: currentJob.value.jobId,
      evaluationScore: evaluateForm.value.score,
      evaluationComment: evaluateForm.value.comment
    })
    ElMessage.success('评价成功，已上链存证')
    evaluateDialog.value = false
    loadJobs(jobsPage.value)
  } catch {}
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

const loadApprovedSkills = async (p = 1) => {
  approvedSkillsLoading.value = true
  try {
    const res = await fetchApprovedSkillsPage(p, approvedSkillsSize.value)
    approvedSkills.value = res.data.records || []
    approvedSkillsTotal.value = res.data.total || 0
    approvedSkillsPage.value = p
  } finally {
    approvedSkillsLoading.value = false
  }
}

onMounted(() => {
  loadJobs()
  loadStudents()
  loadApprovedSkills()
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
  justify-content: space-between;
  background: #ffffff;
  height: 64px;
  padding: 0 32px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
  position: relative;
  z-index: 10;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.logo-box {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  color: white;
}
.logo-company {
  background: linear-gradient(135deg, #64748b, #475569);
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.3);
}
.header-title { font-size: 18px; font-weight: 700; color: #0f172a; letter-spacing: 0.5px; }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-tag, .role-tag { border-radius: 6px; font-weight: 500; border: none; }
.user-tag { background: #eff6ff; color: #1d4ed8; }
.role-tag { font-weight: 600; }
.logout-btn { font-weight: 600; border-radius: 6px; transition: all 0.2s; }
.logout-btn:hover { background: #fef2f2; }

/* Main Area */
.app-main {
  padding: 32px;
  height: calc(100vh - 64px);
  overflow-y: auto;
}
.page-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* Common Card Style */
.dashboard-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.03);
  box-sizing: border-box;
}
.card-header { margin-bottom: 20px; }
.card-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  display: flex;
  align-items: center;
}
.card-title::before {
  content: '';
  display: block;
  width: 4px;
  height: 16px;
  background: #64748b; /* Company accent color */
  border-radius: 2px;
  margin-right: 8px;
}

/* Layout Rows */
.stat-row { margin-bottom: 24px; }
.layout-row { margin-bottom: 24px; display: flex; align-items: stretch; }
.feature-card { height: 100%; display: flex; flex-direction: column; }

/* Stat Cards */
.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  transition: transform 0.2s, box-shadow 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05);
}
.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-info { flex: 1; }
.stat-value { font-size: 32px; font-weight: 800; color: #0f172a; line-height: 1.1; margin-bottom: 4px; }
.stat-label { font-size: 14px; color: #64748b; font-weight: 500; }

/* Search Toolbar */
.search-toolbar { display: flex; gap: 12px; margin-bottom: 24px; }
.modern-select :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background: #f8fafc;
}
.modern-select :deep(.el-input__wrapper.is-focus),
.modern-select :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #3b82f6 inset;
  background: #fff;
}
.action-btn { border-radius: 8px; font-weight: 600; padding: 8px 20px; }

/* Credit Result */
.credit-result { 
  display: flex; 
  flex-direction: column; 
  align-items: center; 
  gap: 20px; 
  padding-top: 10px;
}
.score-display { text-align: center; line-height: 1; }
.score-number { font-size: 32px; font-weight: 800; color: #0f172a; }
.score-unit { font-size: 14px; color: #64748b; margin-left: 2px; }
.credit-meta {
  width: 100%;
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #e2e8f0;
}
.meta-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}
.meta-item:last-child { margin-bottom: 0; }
.meta-label { color: #64748b; }
.meta-value { color: #334155; font-weight: 500; }
.hash-value { max-width: 150px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-family: monospace; }

/* Chart & Action Card */
.chart-wrapper { display: flex; justify-content: center; align-items: center; height: 260px; flex: 1; }
.quick-action-card { background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%); }
.quick-action-content { 
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 20px 0;
}
.quick-post-icon {
  width: 80px;
  height: 80px;
  background: #eff6ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}
.quick-post-tip { color: #64748b; font-size: 14px; line-height: 1.6; margin-bottom: 24px; }
.post-btn { width: 80%; max-width: 200px; }

/* Table Toolbar */
.toolbar { display: flex; justify-content: space-between; align-items: center; }
.table-actions { display: flex; gap: 12px; align-items: center; }
.modern-radio :deep(.el-radio-button__inner) {
  border-color: #e2e8f0;
  background: #f8fafc;
  color: #64748b;
  font-weight: 500;
}
.modern-radio :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #3b82f6;
  border-color: #3b82f6;
  color: white;
  box-shadow: -1px 0 0 0 #3b82f6;
}

/* Modern Table */
.modern-table { border-radius: 8px; overflow: hidden; border: 1px solid #e2e8f0; margin-top: 10px; }
.modern-table :deep(th.el-table__cell) { background-color: #f8fafc; color: #475569; font-weight: 600; height: 48px; border-bottom: 1px solid #e2e8f0; }
.modern-table :deep(td.el-table__cell) { border-bottom: 1px solid #f1f5f9; padding: 12px 0; }
.modern-table :deep(.el-table__row:hover td) { background-color: #f8fafc !important; }

.strong-text { font-weight: 600; color: #1e293b; }
.code-text { font-family: monospace; color: #64748b; background: #f1f5f9; padding: 2px 6px; border-radius: 4px; }
.status-badge { border: none; font-weight: 600; }
.score-badge { background: #eff6ff; color: #3b82f6; padding: 4px 10px; border-radius: 6px; font-weight: 700; font-size: 13px; }
.empty-text { color: #cbd5e1; font-size: 13px; }
.op-btn { border-radius: 6px; font-weight: 600; }

.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 24px; }

/* Dialog */
.modern-dialog :deep(.el-dialog) { border-radius: 16px; overflow: hidden; }
.modern-dialog :deep(.el-dialog__header) { background: #f8fafc; margin: 0; padding: 20px 24px; border-bottom: 1px solid #e2e8f0; font-weight: 600; }
.modern-dialog :deep(.el-dialog__body) { padding: 24px; }
.modern-rate { display: flex; align-items: center; height: 32px; }
.modern-textarea :deep(.el-textarea__inner) {
  border-radius: 8px; box-shadow: 0 0 0 1px #e2e8f0 inset; background: #f8fafc; padding: 12px; font-family: 'Inter', 'PingFang SC', sans-serif;
}
.modern-textarea :deep(.el-textarea__inner:focus) { box-shadow: 0 0 0 1px #3b82f6 inset; background: #fff; }
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }
.dialog-btn { border-radius: 8px; font-weight: 600; padding: 8px 24px; }
</style>
