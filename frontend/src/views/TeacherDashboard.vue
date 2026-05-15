<template>
  <div class="teacher-dashboard modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-box logo-teacher">
            <el-icon :size="24"><School /></el-icon>
          </div>
          <span class="header-title">教师工作台</span>
        </div>
        <div class="header-right">
          <el-tag type="primary" size="large" effect="light" class="user-tag">{{ store.state.username }}</el-tag>
          <el-tag effect="dark" type="warning" class="role-tag">老师</el-tag>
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
            <el-col :span="16">
              <div class="dashboard-card table-card">
                <div class="card-header toolbar">
                  <span class="card-title">待审核技能</span>
                  <el-button type="primary" class="action-btn" :loading="loading" @click="loadPending(1)">刷新列表</el-button>
                </div>
                
                <el-table :data="skills" class="modern-table" v-loading="loading" empty-text="没有待审核的技能">
                  <el-table-column prop="skillName" label="技能名称" min-width="140">
                    <template #default="{ row }">
                      <span class="strong-text">{{ row.skillName }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="description" label="描述" show-overflow-tooltip min-width="180" />
                  <el-table-column prop="studentUsername" label="学生" width="120">
                    <template #default="{ row }">
                      <span class="strong-text">{{ row.studentUsername }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="certificateUrl" label="证书链接" width="100" align="center">
                    <template #default="{ row }">
                      <el-link v-if="row.certificateUrl" :href="row.certificateUrl" target="_blank" type="primary" :underline="false" class="cert-link">查看</el-link>
                      <span v-else class="empty-text">-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="imageUrl" label="证书图片" width="80" align="center">
                    <template #default="{ row }">
                      <el-image v-if="row.imageUrl" :src="row.imageUrl" :preview-src-list="[row.imageUrl]" style="width:40px;height:40px;border-radius:6px" fit="cover" />
                      <span v-else class="empty-text">-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="submissionDate" label="提交时间" width="170">
                    <template #default="{ row }">
                      <span class="time-text">{{ row.submissionDate }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="160" fixed="right" align="center">
                    <template #default="{ row }">
                      <el-button type="success" size="small" class="op-btn" @click="approve(row)">通过</el-button>
                      <el-button type="danger" size="small" class="op-btn" plain @click="showReject(row)">拒绝</el-button>
                    </template>
                  </el-table-column>
                </el-table>
                
                <div class="pagination-wrap" v-if="pendingTotal > 0">
                  <el-pagination
                    v-model:current-page="pendingPage"
                    :page-size="pendingSize"
                    :total="pendingTotal"
                    background
                    layout="total, prev, pager, next"
                    @current-change="loadPending"
                  />
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="dashboard-card chart-card">
                <div class="card-header">
                  <span class="card-title">审核状态分布</span>
                </div>
                <div class="chart-wrapper">
                  <v-chart v-if="reviewTotal > 0" :option="reviewPieOption" style="height:260px" autoresize />
                  <el-empty v-else description="暂无审核数据" :image-size="80" />
                </div>
              </div>
            </el-col>
          </el-row>

          <div class="dashboard-card search-card">
            <div class="card-header">
              <span class="card-title">学生技能查询</span>
            </div>
            <div class="search-toolbar">
              <el-input 
                v-model="searchUserId" 
                placeholder="输入学生用户名，留空查看全部" 
                class="modern-input search-input"
                clearable
                @keyup.enter="searchSkills" 
              >
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-button type="primary" class="action-btn search-btn" @click="searchSkills">查询</el-button>
            </div>
            
            <el-table :data="searchedSkills" class="modern-table" style="margin-top:20px" v-loading="searchLoading" empty-text="暂无数据">
              <el-table-column prop="skillName" label="技能名称" min-width="160">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.skillName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" show-overflow-tooltip min-width="200" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusType(row.status)" effect="light" round size="small" class="status-badge">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="submissionDate" label="提交时间" width="170">
                <template #default="{ row }">
                  <span class="time-text">{{ row.submissionDate }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="verifyDate" label="最终审核时间" width="170">
                <template #default="{ row }">
                  <span class="time-text">{{ row.verifyDate || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="txId" label="链上交易ID" min-width="220" show-overflow-tooltip>
                <template #default="{ row }">
                  <span class="code-text" v-if="row.txId" :title="row.txId">{{ row.txId }}</span>
                  <span class="empty-text" v-else>-</span>
                </template>
              </el-table-column>
            </el-table>
            
            <div class="pagination-wrap" v-if="searchTotal > 0">
              <el-pagination
                v-model:current-page="searchPage"
                :page-size="searchSize"
                :total="searchTotal"
                background
                layout="total, prev, pager, next"
                @current-change="loadSearchPage"
              />
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="rejectDialog" title="拒绝原因" width="400px" class="modern-dialog" destroy-on-close>
      <div class="dialog-body">
        <el-input 
          v-model="rejectReason" 
          type="textarea" 
          :rows="4" 
          placeholder="请输入拒绝原因，将反馈给学生..." 
          class="modern-textarea"
        />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectDialog = false" class="dialog-btn">取消</el-button>
          <el-button type="danger" @click="confirmReject" class="dialog-btn">确认拒绝</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { School, Clock, CircleCheck, CircleClose, Search } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { pendingSkillsPage, verifySkill, studentSkillsPage, allSkillsPage } from '../api'

use([CanvasRenderer, PieChart, TitleComponent, TooltipComponent, LegendComponent])

const store = useStore()
const router = useRouter()
const skills = ref([])
const loading = ref(false)
const rejectDialog = ref(false)
const rejectReason = ref('')
const currentSkill = ref(null)
const searchUserId = ref('')
const searchedSkills = ref([])
const searchLoading = ref(false)

const pendingPage = ref(1)
const pendingSize = ref(10)
const pendingTotal = ref(0)

const searchPage = ref(1)
const searchSize = ref(10)
const searchTotal = ref(0)

const reviewTotal = ref(0)
const reviewApproved = ref(0)
const reviewRejected = ref(0)

const statCards = computed(() => [
  { label: '待审核', value: pendingTotal.value, icon: Clock, color: '#f59e0b', bg: '#fffbeb' },
  { label: '审核通过', value: reviewApproved.value, icon: CircleCheck, color: '#10b981', bg: '#ecfdf5' },
  { label: '已拒绝', value: reviewRejected.value, icon: CircleClose, color: '#ef4444', bg: '#fef2f2' },
  { label: '本月审核', value: reviewTotal.value, icon: School, color: '#3b82f6', bg: '#eff6ff' }
])

const reviewPieOption = computed(() => {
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
        { value: reviewApproved.value, name: '已审核', itemStyle: { color: '#10b981' } },
        { value: reviewRejected.value, name: '已拒绝', itemStyle: { color: '#ef4444' } },
        { value: pendingTotal.value, name: '待审核', itemStyle: { color: '#f59e0b' } }
      ]
    }]
  }
})

const statusType = (status) => {
  const map = { '待审核': 'warning', '教师已通过': 'success', '已审核': 'success', '拒绝': 'danger', '校级拒绝': 'danger' }
  return map[status] || 'info'
}

const loadReviewStats = async () => {
  try {
    const res = await allSkillsPage(1, 1)
    reviewTotal.value = res.data.total || 0
  } catch {}
  try {
    const approved = await allSkillsPage(1, 1)
    const res = await allSkillsPage(1, 100)
    const all = res.data.records || []
    reviewApproved.value = all.filter(s => s.status === '教师已通过').length
    reviewRejected.value = all.filter(s => s.status === '拒绝').length
  } catch {}
}

const loadPending = async (page = 1) => {
  loading.value = true
  try {
    const res = await pendingSkillsPage(page, pendingSize.value)
    skills.value = res.data.records || []
    pendingTotal.value = res.data.total || 0
    pendingPage.value = page
  } finally {
    loading.value = false
  }
}

const approve = async (row) => {
  try {
    await verifySkill({ skillId: row.skillId, status: '教师已通过', rejectReason: '' })
    ElMessage.success('审核通过，已提交校级复审')
    loadPending(pendingPage.value)
    loadReviewStats()
  } catch {}
}

const showReject = (row) => {
  currentSkill.value = row
  rejectReason.value = ''
  rejectDialog.value = true
}

const confirmReject = async () => {
  try {
    await verifySkill({
      skillId: currentSkill.value.skillId,
      status: '拒绝',
      rejectReason: rejectReason.value
    })
    ElMessage.success('已拒绝')
    rejectDialog.value = false
    loadPending(pendingPage.value)
    loadReviewStats()
  } catch {}
}

const searchSkills = () => {
  searchPage.value = 1
  loadSearchPage(1)
}

const loadSearchPage = async (page = 1) => {
  searchLoading.value = true
  try {
    if (searchUserId.value) {
      const res = await studentSkillsPage(searchUserId.value, page, searchSize.value)
      searchedSkills.value = res.data.records || []
      searchTotal.value = res.data.total || 0
    } else {
      const res = await allSkillsPage(page, searchSize.value)
      searchedSkills.value = res.data.records || []
      searchTotal.value = res.data.total || 0
    }
    searchPage.value = page
  } finally {
    searchLoading.value = false
  }
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

onMounted(() => {
  loadPending()
  loadSearchPage()
  loadReviewStats()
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
.logo-teacher {
  background: linear-gradient(135deg, #f59e0b, #fbbf24);
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.3);
}
.header-title { font-size: 18px; font-weight: 700; color: #0f172a; letter-spacing: 0.5px; }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-tag, .role-tag { border-radius: 6px; font-weight: 500; border: none; }
.user-tag { background: #eff6ff; color: #1d4ed8; }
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
  background: #f59e0b; /* Teacher accent color */
  border-radius: 2px;
  margin-right: 8px;
}

/* Layout Rows */
.stat-row { margin-bottom: 24px; }
.layout-row { margin-bottom: 24px; }
.search-card { margin-top: 24px; padding-top: 24px; }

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

/* Table & Search Toolbar */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.search-toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
}
.search-input { width: 320px; }
.search-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background: #f8fafc;
}
.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #f59e0b inset;
  background: #fff;
}
.action-btn {
  border-radius: 8px;
  font-weight: 600;
  padding: 8px 20px;
}
.search-btn { height: 32px; }

/* Modern Table */
.modern-table {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}
.modern-table :deep(th.el-table__cell) {
  background-color: #f8fafc;
  color: #475569;
  font-weight: 600;
  height: 48px;
  border-bottom: 1px solid #e2e8f0;
}
.modern-table :deep(td.el-table__cell) {
  border-bottom: 1px solid #f1f5f9;
  padding: 12px 0;
}
.modern-table :deep(.el-table__row:hover td) {
  background-color: #f8fafc !important;
}

.strong-text { font-weight: 600; color: #1e293b; }
.code-text { font-family: monospace; color: #64748b; background: #f1f5f9; padding: 2px 6px; border-radius: 4px; }
.cert-link { font-weight: 600; }
.empty-text { color: #cbd5e1; }
.time-text { color: #64748b; font-size: 13px; }
.op-btn { border-radius: 6px; font-weight: 600; }
.status-badge { border: none; font-weight: 600; }

.pagination-wrap { 
  display: flex; 
  justify-content: flex-end; 
  margin-top: 24px; 
}

/* Chart Wrapper */
.chart-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 260px;
}

/* Dialog */
.modern-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}
.modern-dialog :deep(.el-dialog__header) {
  background: #f8fafc;
  margin: 0;
  padding: 20px 24px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 600;
}
.modern-dialog :deep(.el-dialog__body) {
  padding: 24px;
}
.modern-textarea :deep(.el-textarea__inner) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background: #f8fafc;
  padding: 12px;
  font-family: 'Inter', 'PingFang SC', sans-serif;
}
.modern-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #f59e0b inset;
  background: #fff;
}
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }
.dialog-btn { border-radius: 8px; font-weight: 600; padding: 8px 24px; }
</style>
