<template>
  <div class="student-home">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-icon :size="28"><School /></el-icon>
          <span class="header-title">校园技能认证平台</span>
        </div>
        <div class="header-right">
          <el-tag type="success" size="large">{{ store.state.username }}</el-tag>
          <el-tag>{{ store.state.role }}</el-tag>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <el-row :gutter="24">
          <el-col :span="8">
            <div class="credit-card">
              <div class="credit-score">
                <el-progress type="dashboard" :percentage="creditScore" :color="scoreColor" :stroke-width="12">
                  <template #default="{ percentage }">
                    <span class="score-text">{{ percentage }}分</span>
                  </template>
                </el-progress>
                <div class="credit-label">信用评分</div>
              </div>
              <div class="credit-detail">
                <el-descriptions :column="1" border size="small">
                  <el-descriptions-item label="链上更新">{{ credit?.lastUpdate || '暂无' }}</el-descriptions-item>
                  <el-descriptions-item label="链上交易ID">{{ credit?.txId || '暂无' }}</el-descriptions-item>
                </el-descriptions>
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
                            <el-tag :type="item.type" size="small" effect="plain">
                              {{ item.score > 0 ? '+' + item.score : item.score }}
                            </el-tag>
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
            <div class="chart-card">
              <div class="chart-title">技能能力雷达图</div>
              <v-chart :option="radarOption" style="height:240px" autoresize />
            </div>
          </el-col>
          <el-col :span="8">
            <div class="chart-card">
              <div class="chart-title">兼职评分趋势</div>
              <v-chart :option="barOption" style="height:240px" autoresize />
            </div>
          </el-col>
        </el-row>

        <el-tabs v-model="activeTab" class="content-tabs" style="margin-top:24px">
          <el-tab-pane label="我的技能" name="skills">
            <div class="tab-toolbar">
              <el-button type="primary" @click="$router.push('/student/skill-submit')">
                <el-icon><Plus /></el-icon>提交技能认证
              </el-button>
              <el-input
                v-model="skillKeyword"
                placeholder="搜索技能名称..."
                clearable
                style="width:220px"
                @input="handleSkillSearch"
              >
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
            <el-empty v-if="!skills.length && !skillsLoading" description="暂未提交技能" />
            <div v-else class="skill-cards">
              <el-card
                v-for="skill in skills"
                :key="skill.skillId"
                class="skill-item"
                shadow="hover"
                @click="showHistory(skill)"
              >
                <template #header>
                  <div class="skill-header">
                    <span class="skill-name">{{ skill.skillName }}</span>
                    <el-tag :type="statusType(skill.status)" size="small">{{ skill.status }}</el-tag>
                  </div>
                </template>
                <p>{{ skill.description }}</p>
                <div class="skill-meta">
                  <span>提交：{{ skill.submissionDate }}</span>
                  <span v-if="skill.verifyDate">审核：{{ skill.verifyDate }}</span>
                </div>
                <div class="skill-chain-hint">点击查看链上追溯 →</div>
              </el-card>
            </div>
          </el-tab-pane>
          <el-tab-pane label="兼职记录" name="jobs">
            <el-table :data="jobs" border stripe v-loading="jobsLoading" empty-text="暂无兼职记录">
              <el-table-column prop="jobTitle" label="兼职标题" />
              <el-table-column prop="company" label="企业" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="evaluationScore" label="评分" width="80">
                <template #default="{ row }">{{ row.evaluationScore ?? '-' }}</template>
              </el-table-column>
              <el-table-column prop="evaluationComment" label="评价" show-overflow-tooltip />
              <el-table-column prop="completionDate" label="完成时间" width="170">
                <template #default="{ row }">{{ row.completionDate || '-' }}</template>
              </el-table-column>
            </el-table>
            <div class="pagination-wrap" v-if="jobsTotal > jobsSize">
              <el-pagination
                v-model:current-page="jobsPage"
                :page-size="jobsSize"
                :total="jobsTotal"
                layout="total, prev, pager, next"
                @current-change="loadJobsPage"
              />
            </div>
          </el-tab-pane>
        </el-tabs>

        <el-dialog v-model="historyVisible" :title="'技能追溯 - ' + selectedSkill.skillName" width="560px" destroy-on-close>
          <div class="chain-badge">
            <el-tag type="success" effect="dark" size="large">
              <el-icon><Link /></el-icon> 区块链存证 - 不可篡改
            </el-tag>
          </div>
          <el-timeline v-if="historyList.length">
            <el-timeline-item
              v-for="(item, idx) in historyList"
              :key="idx"
              :timestamp="item.time"
              :type="item.type"
              :color="timelineColor(item.type)"
              placement="top"
            >
              <el-card shadow="hover" class="timeline-card">
                <div class="timeline-action">{{ item.action }}</div>
                <div class="timeline-detail">{{ item.detail }}</div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无追溯记录" />
        </el-dialog>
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
  if (s >= 90) return '#67C23A'
  if (s >= 70) return '#409EFF'
  if (s >= 50) return '#E6A23C'
  return '#F56C6C'
})

const statusType = (status) => {
  const map = { '待审核': 'warning', '已审核': 'success', '拒绝': 'danger' }
  return map[status] || 'info'
}

const timelineColor = (type) => {
  const map = { 'primary': '#409EFF', 'success': '#67C23A', 'danger': '#F56C6C', 'warning': '#E6A23C' }
  return map[type] || '#909399'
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
  tooltip: {},
  radar: {
    indicator: [
      { name: '技能认证', max: 100 },
      { name: '兼职经验', max: 100 },
      { name: '企业评分', max: 100 },
      { name: '活跃度', max: 100 },
      { name: '可信度', max: 100 }
    ],
    center: ['50%', '55%'],
    radius: '70%'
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
      areaStyle: { color: 'rgba(64, 158, 255, 0.25)' },
      lineStyle: { color: '#409EFF', width: 2 },
      itemStyle: { color: '#409EFF' }
    }]
  }]
}))

const barOption = computed(() => {
  const completedJobs = allJobs.value.filter(j => j.status === '已完成')
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 10, bottom: 30 },
    xAxis: {
      type: 'category',
      data: completedJobs.map(j => j.jobTitle || '兼职'),
      axisLabel: { rotate: 20, fontSize: 10 }
    },
    yAxis: { type: 'value', max: 10, min: 0 },
    series: [{
      type: 'bar',
      data: completedJobs.map(j => j.evaluationScore ?? 0),
      itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] }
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
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.header-left { display: flex; align-items: center; gap: 12px; }
.header-title { font-size: 18px; font-weight: 600; color: #303133; }
.header-right { display: flex; align-items: center; gap: 12px; }
.credit-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.credit-score { text-align: center; }
.score-text { font-size: 28px; font-weight: 700; }
.credit-label { margin-top: -8px; color: #909399; font-size: 14px; }
.credit-detail { width: 100%; margin-top: 12px; }
.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.chart-title { font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.content-tabs { background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.tab-toolbar { margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center; }
.skill-cards { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.skill-item { border: 1px solid #ebeef5; cursor: pointer; transition: all 0.2s; }
.skill-item:hover { border-color: #409EFF; transform: translateY(-2px); }
.skill-header { display: flex; justify-content: space-between; align-items: center; }
.skill-name { font-weight: 600; }
.skill-item p { color: #606266; font-size: 14px; margin: 0; }
.skill-meta { margin-top: 8px; font-size: 12px; color: #c0c4cc; display: flex; gap: 16px; }
.skill-chain-hint { margin-top: 10px; font-size: 12px; color: #409EFF; text-align: right; border-top: 1px dashed #ebeef5; padding-top: 8px; }
.chain-badge { text-align: center; margin-bottom: 20px; }
.timeline-card { margin-bottom: 4px; }
.timeline-action { font-weight: 600; font-size: 15px; color: #303133; }
.timeline-detail { margin-top: 6px; font-size: 13px; color: #606266; }
.credit-collapse { margin-top: 10px; }
.credit-steps { padding: 4px 0 0 8px; }
.credit-step-item { display: flex; gap: 12px; padding-bottom: 12px; }
.step-indicator { display: flex; flex-direction: column; align-items: center; width: 16px; flex-shrink: 0; }
.step-dot {
  width: 12px; height: 12px; border-radius: 50%; margin-top: 4px; flex-shrink: 0;
}
.dot-success { background: #67C23A; }
.dot-primary { background: #409EFF; }
.dot-warning { background: #E6A23C; }
.dot-info { background: #909399; }
.step-line { width: 2px; flex: 1; background: #ebeef5; min-height: 24px; }
.step-body { flex: 1; min-width: 0; }
.step-header { display: flex; justify-content: space-between; align-items: center; }
.step-label { font-weight: 600; font-size: 13px; color: #303133; }
.step-title { font-size: 12px; color: #606266; margin-top: 2px; }
.step-desc { font-size: 12px; color: #909399; margin-top: 2px; }
.step-running { font-size: 12px; color: #C0C4CC; margin-top: 4px; }
.step-running strong { color: #303133; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
