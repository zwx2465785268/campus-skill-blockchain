<template>
  <div class="student-home modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-box">
            <el-icon :size="24"><School /></el-icon>
          </div>
          <span class="header-title">校园技能认证平台</span>
        </div>
        <div class="header-right">
          <el-tag type="primary" size="large" effect="light" class="user-tag">{{ store.state.username }}</el-tag>
          <el-tag effect="plain" class="role-tag">{{ store.state.role }}</el-tag>
          <el-button type="danger" text class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      
      <el-main class="app-main">
        <div class="page-container">
          <el-row :gutter="24">
            <el-col :span="8">
              <div class="dashboard-card credit-card">
                <div class="credit-score">
                  <el-progress type="dashboard" :percentage="creditScore" :color="scoreColor" :stroke-width="12">
                    <template #default="{ percentage }">
                      <span class="score-text">{{ percentage }}</span>
                      <span class="score-unit">分</span>
                    </template>
                  </el-progress>
                  <div class="credit-label">信用评分</div>
                </div>
                <div class="credit-detail">
                  <div class="info-block">
                    <div class="info-item">
                      <span class="info-label">链上更新</span>
                      <span class="info-value">{{ credit?.lastUpdate || '暂无' }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">链上交易ID</span>
                      <span class="info-value hash-value" :title="credit?.txId">{{ credit?.txId || '暂无' }}</span>
                    </div>
                  </div>
                  <el-collapse v-model="creditCollapse" class="credit-collapse">
                    <el-collapse-item title="信用分明细" name="detail">
                      <div class="credit-steps">
                        <div
                          v-for="(item, idx) in creditDetail"
                          :key="idx"
                          class="credit-step-item"
                        >
                          <div class="step-indicator">
                            <div class="step-dot" :class="`dot-${item.type}`"></div>
                            <div v-if="idx < creditDetail.length - 1" class="step-line"></div>
                          </div>
                          <div class="step-body">
                            <div class="step-header">
                              <span class="step-label">{{ item.step }}</span>
                              <span class="step-score" :class="item.score > 0 ? 'text-success' : 'text-danger'">
                                {{ item.score > 0 ? '+' + item.score : item.score }}
                              </span>
                            </div>
                            <div class="step-title" v-if="item.jobTitle">{{ item.jobTitle }}</div>
                            <div class="step-desc" v-if="item.description">{{ item.description }}</div>
                            <div class="step-running">
                              累计：<strong>{{ item.running }}</strong> 分
                            </div>
                          </div>
                        </div>
                      </div>
                    </el-collapse-item>
                  </el-collapse>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="dashboard-card chart-card">
                <div class="card-header">
                  <div class="card-title">技能能力雷达图</div>
                </div>
                <v-chart :option="radarOption" style="height:260px" autoresize />
              </div>
            </el-col>
            <el-col :span="8">
              <div class="dashboard-card chart-card">
                <div class="card-header">
                  <div class="card-title">兼职评分趋势</div>
                </div>
                <v-chart :option="barOption" style="height:260px" autoresize />
              </div>
            </el-col>
          </el-row>

          <div class="dashboard-card tabs-card">
            <el-tabs v-model="activeTab" class="modern-tabs">
              <el-tab-pane label="我的技能" name="skills">
                <div class="tab-toolbar">
                  <el-button type="primary" class="action-btn" @click="$router.push('/student/skill-submit')">
                    <el-icon><Plus /></el-icon>提交技能认证
                  </el-button>
                  <el-input
                    v-model="skillKeyword"
                    placeholder="搜索技能名称..."
                    clearable
                    class="search-input"
                    @input="handleSkillSearch"
                  >
                    <template #prefix><el-icon><Search /></el-icon></template>
                  </el-input>
                </div>
                <el-empty v-if="!skills.length && !skillsLoading" description="暂未提交技能" />
                <div v-else class="skill-cards">
                  <div
                    v-for="skill in skills"
                    :key="skill.skillId"
                    class="skill-item-card"
                    @click="showHistory(skill)"
                  >
                    <div class="skill-header">
                      <div class="skill-name">{{ skill.skillName }}</div>
                      <el-tag :type="statusType(skill.status)" effect="light" round size="small">{{ skill.status }}</el-tag>
                    </div>
                    <div class="skill-desc">{{ skill.description }}</div>
                    <div class="skill-image" v-if="skill.imageUrl">
                      <img :src="skill.imageUrl" class="skill-thumb" />
                    </div>
                    <div class="skill-meta">
                      <div class="meta-item">
                        <span class="meta-label">提交:</span>
                        <span class="meta-value">{{ skill.submissionDate }}</span>
                      </div>
                      <div class="meta-item" v-if="skill.verifyDate">
                        <span class="meta-label">审核:</span>
                        <span class="meta-value">{{ skill.verifyDate }}</span>
                      </div>
                    </div>
                    <div class="skill-footer">
                      <span class="chain-link" v-if="skill.txId">链上存证: {{ skill.txId.substring(0, 24) }}... &rarr;</span>
                      <span class="chain-link" v-else>点击查看链上追溯 &rarr;</span>
                    </div>
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane label="兼职记录" name="jobs">
                <el-table :data="jobs" class="modern-table" v-loading="jobsLoading" empty-text="暂无兼职记录">
                  <el-table-column prop="jobTitle" label="兼职标题" min-width="150" />
                  <el-table-column prop="company" label="企业" min-width="120" />
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" effect="light" size="small">{{ row.status }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="evaluationScore" label="评分" width="80">
                    <template #default="{ row }">
                      <span class="score-badge" v-if="row.evaluationScore">{{ row.evaluationScore }}</span>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="evaluationComment" label="评价" show-overflow-tooltip min-width="200" />
                  <el-table-column prop="completionDate" label="完成时间" width="170">
                    <template #default="{ row }">
                      <span class="time-text">{{ row.completionDate || '-' }}</span>
                    </template>
                  </el-table-column>
                </el-table>
                <div class="pagination-wrap" v-if="jobsTotal > jobsSize">
                  <el-pagination
                    v-model:current-page="jobsPage"
                    :page-size="jobsSize"
                    :total="jobsTotal"
                    background
                    layout="total, prev, pager, next"
                    @current-change="loadJobsPage"
                  />
                </div>
              </el-tab-pane>
            </el-tabs>
          </div>

          <el-dialog v-model="historyVisible" :title="'技能追溯 - ' + selectedSkill.skillName" width="560px" destroy-on-close class="modern-dialog">
            <div class="chain-badge-container">
              <div class="chain-badge-modern">
                <el-icon><Link /></el-icon> 
                <span>区块链存证 - 不可篡改</span>
              </div>
            </div>
            <el-timeline v-if="historyList.length" class="modern-timeline">
              <el-timeline-item
                v-for="(item, idx) in historyList"
                :key="idx"
                :timestamp="item.time"
                :type="item.type"
                :color="timelineColor(item.type)"
                placement="top"
              >
                <div class="timeline-content-card">
                  <div class="timeline-action">{{ item.action }}</div>
                  <div class="timeline-detail">{{ item.detail }}</div>
                </div>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无追溯记录" />
          </el-dialog>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { RadarChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { mySkills, myJobs, myCredit, skillHistory, searchSkills, myCreditDetail } from '../api'

use([CanvasRenderer, RadarChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useStore()
const router = useRouter()
const activeTab = ref('skills')
const skills = ref([])
const jobs = ref([])
const allJobs = ref([])
const credit = ref(null)
const skillsLoading = ref(false)
const jobsLoading = ref(false)

const jobsPage = ref(1)
const jobsSize = ref(10)
const jobsTotal = ref(0)

const historyVisible = ref(false)
const selectedSkill = ref({})
const historyList = ref([])
const skillKeyword = ref('')

const creditCollapse = ref([])
const creditDetail = ref([])

const creditScore = computed(() => credit.value?.creditScore ?? 70)

const scoreColor = computed(() => {
  const s = creditScore.value
  if (s >= 90) return '#10b981'
  if (s >= 70) return '#3b82f6'
  if (s >= 50) return '#f59e0b'
  return '#ef4444'
})

const statusType = (status) => {
  const map = { '待审核': 'warning', '教师已通过': 'primary', '已审核': 'success', '拒绝': 'danger', '校级拒绝': 'danger' }
  return map[status] || 'info'
}

const timelineColor = (type) => {
  const map = { 'primary': '#3b82f6', 'success': '#10b981', 'danger': '#ef4444', 'warning': '#f59e0b' }
  return map[type] || '#94a3b8'
}

const showHistory = async (skill) => {
  selectedSkill.value = skill
  historyVisible.value = true
  historyList.value = []
  try {
    const res = await skillHistory(skill.skillId)
    historyList.value = res.data || []
  } catch {
    historyList.value = []
  }
}

let searchTimer = null
const handleSkillSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(async () => {
    if (!skillKeyword.value.trim()) {
      loadSkills()
      return
    }
    skillsLoading.value = true
    try {
      const res = await searchSkills(skillKeyword.value.trim())
      skills.value = res.data || []
    } catch {
      loadSkills()
    } finally {
      skillsLoading.value = false
    }
  }, 300)
}

const radarOption = computed(() => ({
  tooltip: { backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
  radar: {
    indicator: [
      { name: '技能认证', max: 100 },
      { name: '兼职经验', max: 100 },
      { name: '企业评分', max: 100 },
      { name: '活跃度', max: 100 },
      { name: '可信度', max: 100 }
    ],
    center: ['50%', '50%'],
    radius: '65%',
    splitArea: { areaStyle: { color: ['transparent'] } },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    splitLine: { lineStyle: { color: '#e2e8f0' } },
    axisName: { color: '#64748b' }
  },
  series: [{
    type: 'radar',
    data: [{
      value: [
        Math.min(skills.value.filter(s => s.status === '已审核').length * 20, 100),
        Math.min(jobs.value.length * 15, 100),
        creditScore.value,
        Math.min((skills.value.length + jobs.value.length) * 10, 100),
        creditScore.value
      ],
      name: '综合能力',
      areaStyle: { color: 'rgba(59, 130, 246, 0.15)' },
      lineStyle: { color: '#3b82f6', width: 2 },
      itemStyle: { color: '#3b82f6' }
    }]
  }]
}))

const barOption = computed(() => {
  const completedJobs = allJobs.value.filter(j => j.status === '已完成')
  return {
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
    grid: { left: 40, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      data: completedJobs.map(j => j.jobTitle || '兼职'),
      axisLabel: { color: '#64748b', fontSize: 11 },
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisTick: { show: false }
    },
    yAxis: { 
      type: 'value', max: 10, min: 0,
      axisLabel: { color: '#64748b' },
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
    },
    series: [{
      type: 'bar',
      barWidth: '24px',
      data: completedJobs.map(j => j.evaluationScore ?? 0),
      itemStyle: { 
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [{ offset: 0, color: '#60a5fa' }, { offset: 1, color: '#3b82f6' }]
        },
        borderRadius: [4, 4, 0, 0] 
      }
    }]
  }
})

const loadSkills = async () => {
  skillsLoading.value = true
  try {
    const res = await mySkills()
    skills.value = res.data || []
  } finally {
    skillsLoading.value = false
  }
}

const loadJobs = async () => {
  jobsLoading.value = true
  try {
    const allRes = await myJobs()
    allJobs.value = allRes.data || []
    jobsTotal.value = allJobs.value.length
    loadJobsPage(1)
  } finally {
    jobsLoading.value = false
  }
}

const loadJobsPage = (p) => {
  jobsPage.value = p
  const start = (p - 1) * jobsSize.value
  jobs.value = allJobs.value.slice(start, start + jobsSize.value)
}

const loadCredit = async () => {
  try {
    const res = await myCredit()
    credit.value = res.data
  } catch {}
  try {
    const detailRes = await myCreditDetail()
    creditDetail.value = detailRes.data || []
  } catch {}
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

onMounted(() => {
  loadSkills()
  loadJobs()
  loadCredit()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.modern-dashboard {
  background: #f4f7fb;
  min-height: 100vh;
  font-family: 'Inter', 'PingFang SC', sans-serif;
}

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

.header-left { 
  display: flex; 
  align-items: center; 
  gap: 16px; 
}

.logo-box {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #6366f1, #3b82f6);
  color: white;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
}

.header-title { 
  font-size: 18px; 
  font-weight: 700; 
  color: #0f172a; 
  letter-spacing: 0.5px;
}

.header-right { 
  display: flex; 
  align-items: center; 
  gap: 16px; 
}

.user-tag, .role-tag {
  border-radius: 6px;
  font-weight: 500;
  border: none;
}

.user-tag { background: #eff6ff; color: #1d4ed8; }
.role-tag { background: #f1f5f9; color: #475569; }

.logout-btn {
  font-weight: 600;
  border-radius: 6px;
  transition: all 0.2s;
}
.logout-btn:hover { background: #fef2f2; }

/* Main Content */
.app-main {
  padding: 32px;
  height: calc(100vh - 64px);
  overflow-y: auto;
}

.page-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* Dashboard Cards */
.dashboard-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.03);
  transition: transform 0.2s, box-shadow 0.2s;
  height: 100%;
  box-sizing: border-box;
}

.card-header {
  margin-bottom: 20px;
}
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
  background: #3b82f6;
  border-radius: 2px;
  margin-right: 8px;
}

/* Credit Card Specific */
.credit-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.credit-score { 
  text-align: center; 
  margin-bottom: 24px;
}

.score-text { 
  font-size: 36px; 
  font-weight: 800; 
  color: #0f172a;
  line-height: 1;
}
.score-unit {
  font-size: 14px;
  font-weight: 600;
  color: #64748b;
  margin-left: 2px;
}

.credit-label { 
  margin-top: -12px; 
  color: #64748b; 
  font-size: 13px; 
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.credit-detail { width: 100%; }

.info-block {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 16px;
  border: 1px solid #e2e8f0;
}
.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}
.info-item:last-child { margin-bottom: 0; }
.info-label { color: #64748b; }
.info-value { color: #334155; font-weight: 500; }
.hash-value {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: monospace;
}

/* Credit Timeline Overrides */
.credit-collapse {
  border: none;
  background: transparent;
}
:deep(.el-collapse-item__header) {
  background: transparent;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 600;
  color: #334155;
}
:deep(.el-collapse-item__wrap) {
  background: transparent;
  border-bottom: none;
}

.credit-steps { padding-top: 16px; }
.credit-step-item { display: flex; gap: 16px; padding-bottom: 16px; }
.step-indicator { display: flex; flex-direction: column; align-items: center; width: 16px; flex-shrink: 0; }
.step-dot {
  width: 10px; height: 10px; border-radius: 50%; margin-top: 6px; flex-shrink: 0;
  box-shadow: 0 0 0 3px rgba(255,255,255,0.8);
}
.dot-success { background: #10b981; }
.dot-primary { background: #3b82f6; }
.dot-warning { background: #f59e0b; }
.dot-info { background: #94a3b8; }
.step-line { width: 2px; flex: 1; background: #e2e8f0; min-height: 24px; margin-top: 4px; }
.step-body { flex: 1; min-width: 0; }
.step-header { display: flex; justify-content: space-between; align-items: flex-start; }
.step-label { font-weight: 600; font-size: 14px; color: #1e293b; }
.step-score { font-size: 13px; font-weight: 700; background: #f8fafc; padding: 2px 8px; border-radius: 12px; }
.text-success { color: #10b981; }
.text-danger { color: #ef4444; }
.step-title { font-size: 13px; color: #475569; margin-top: 4px; }
.step-desc { font-size: 12px; color: #64748b; margin-top: 2px; }
.step-running { font-size: 12px; color: #94a3b8; margin-top: 6px; }
.step-running strong { color: #3b82f6; }

/* Tabs Card */
.tabs-card {
  margin-top: 24px;
  padding-top: 16px;
}

.modern-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e2e8f0;
}
.modern-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
  color: #64748b;
  padding: 0 24px;
}
.modern-tabs :deep(.el-tabs__item.is-active) {
  color: #3b82f6;
  font-weight: 600;
}
.modern-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px 3px 0 0;
  background-color: #3b82f6;
}

.tab-toolbar { 
  margin: 20px 0; 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
}
.action-btn {
  border-radius: 8px;
  font-weight: 600;
  padding: 10px 20px;
  height: 40px;
}
.search-input { width: 260px; }
.search-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background: #f8fafc;
}
.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6 inset;
  background: #fff;
}

/* Skill Cards */
.skill-cards { 
  display: grid; 
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr)); 
  gap: 20px; 
}
.skill-item-card { 
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 20px;
  background: #fff;
  cursor: pointer; 
  transition: all 0.25s ease; 
}
.skill-item-card:hover { 
  border-color: #bfdbfe; 
  box-shadow: 0 10px 25px -5px rgba(59, 130, 246, 0.1);
  transform: translateY(-2px); 
}
.skill-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: flex-start; 
  margin-bottom: 12px;
}
.skill-name { 
  font-size: 16px;
  font-weight: 600; 
  color: #1e293b;
}
.skill-desc { 
  color: #64748b; 
  font-size: 13px; 
  line-height: 1.5;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.skill-image {
  margin-bottom: 12px;
  border-radius: 8px;
  overflow: hidden;
}
.skill-thumb {
  width: 100%;
  max-height: 160px;
  object-fit: cover;
  display: block;
}
.skill-meta { 
  display: flex; 
  gap: 20px; 
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}
.meta-item {
  font-size: 12px;
}
.meta-label { color: #94a3b8; margin-right: 4px; }
.meta-value { color: #475569; font-weight: 500; }

.skill-footer {
  margin-top: 16px;
  text-align: right;
}
.chain-link {
  font-size: 12px;
  font-weight: 600;
  color: #3b82f6;
  opacity: 0.8;
  transition: opacity 0.2s;
}
.skill-item-card:hover .chain-link {
  opacity: 1;
}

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
.score-badge {
  background: #eff6ff;
  color: #3b82f6;
  padding: 4px 10px;
  border-radius: 6px;
  font-weight: 700;
  font-size: 13px;
}
.time-text {
  color: #64748b;
  font-size: 13px;
}
.pagination-wrap { 
  display: flex; 
  justify-content: flex-end; 
  margin-top: 24px; 
}

/* Dialog & Timeline */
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
.chain-badge-container { 
  margin-bottom: 24px; 
}
.chain-badge-modern {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
  padding: 10px 16px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  border: 1px solid rgba(16, 185, 129, 0.2);
}
.modern-timeline {
  padding-left: 4px;
}
.timeline-content-card { 
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 16px;
  margin-top: -6px;
}
.timeline-action { 
  font-weight: 600; 
  font-size: 14px; 
  color: #1e293b; 
}
.timeline-detail { 
  margin-top: 6px; 
  font-size: 13px; 
  color: #64748b; 
  line-height: 1.5;
}
</style>
