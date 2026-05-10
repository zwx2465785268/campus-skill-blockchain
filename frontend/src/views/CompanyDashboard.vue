<template>
  <div class="company-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-icon :size="28"><OfficeBuilding /></el-icon>
          <span class="header-title">企业工作台</span>
        </div>
        <div class="header-right">
          <el-tag>{{ store.state.username }}</el-tag>
          <el-tag type="warning">企业</el-tag>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <el-row :gutter="20" style="margin-bottom:24px">
          <el-col :span="6" v-for="(card, i) in statCards" :key="i">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-inner">
                <div class="stat-icon" :style="{ background: card.bg }">
                  <el-icon :size="24" :color="card.color"><component :is="card.icon" /></el-icon>
                </div>
                <div class="stat-body">
                  <div class="stat-num">{{ card.value }}</div>
                  <div class="stat-title">{{ card.label }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-card>
              <template #header><span class="card-title">查询学生信用</span></template>
              <div style="display:flex;gap:12px">
                <el-input v-model="queryUserId" placeholder="输入学生ID" @keyup.enter="queryCreditInfo" />
                <el-button type="primary" @click="queryCreditInfo">查询</el-button>
              </div>
              <div v-if="creditInfo" class="credit-result">
                <el-progress type="dashboard" :percentage="creditInfo.creditScore" :color="scoreColor(creditInfo.creditScore)" :stroke-width="12" :width="140">
                  <template #default="{ percentage }">
                    <span style="font-size:24px;font-weight:700">{{ percentage }}</span>
                  </template>
                </el-progress>
                <div class="credit-meta">
                  <p>更新：{{ creditInfo.lastUpdate || '-' }}</p>
                  <p>链上TxID：{{ creditInfo.txId || '暂无' }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card>
              <template #header><span class="card-title">兼职状态分布</span></template>
              <v-chart v-if="jobs.length" :option="jobPieOption" style="height:220px" autoresize />
              <el-empty v-else description="暂无兼职数据" :image-size="80" />
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span class="card-title">发布兼职</span>
                  <el-button type="primary" size="small" @click="$router.push('/company/post-job')">新增</el-button>
                </div>
              </template>
              <p class="quick-post-tip">为学生发布兼职机会，完成后可对学生进行评价上链</p>
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top:24px">
          <template #header>
            <div class="card-header">
              <span class="card-title">兼职记录管理</span>
              <div style="display:flex;gap:8px;align-items:center">
                <el-radio-group v-model="statusFilter" size="small" @change="loadJobs(1)">
                  <el-radio-button value="">全部</el-radio-button>
                  <el-radio-button value="进行中">进行中</el-radio-button>
                  <el-radio-button value="已完成">已完成</el-radio-button>
                </el-radio-group>
                <el-button type="primary" size="small" :loading="jobsLoading" @click="loadJobs(1)">刷新</el-button>
              </div>
            </div>
          </template>
          <el-table :data="filteredJobs" border stripe v-loading="jobsLoading" empty-text="暂无兼职记录">
            <el-table-column prop="jobTitle" label="兼职标题" />
            <el-table-column prop="userId" label="学生ID" width="180" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="evaluationScore" label="评分" width="80">
              <template #default="{ row }">
                <span v-if="row.evaluationScore != null">{{ row.evaluationScore }}</span>
                <span v-else style="color:#909399">-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === '进行中'" type="primary" size="small" @click="showEvaluate(row)">评价</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap" v-if="jobsTotal > 0">
            <el-pagination
              v-model:current-page="jobsPage"
              :page-size="jobsSize"
              :total="jobsTotal"
              layout="total, prev, pager, next"
              @current-change="loadJobs"
            />
          </div>
        </el-card>
      </el-main>
    </el-container>

    <el-dialog v-model="evaluateDialog" title="评价学生" width="420px">
      <el-form :model="evaluateForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="evaluateForm.score" :max="10" show-score />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evaluateForm.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Document, Finished, DataAnalysis } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { queryCredit, companyJobsPage, evaluateJob } from '../api'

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

const jobsPage = ref(1)
const jobsSize = ref(10)
const jobsTotal = ref(0)
const statusFilter = ref('')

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
    { label: '已完成', value: done, icon: Finished, color: '#22c55e', bg: '#f0fdf4' },
    { label: '进行中', value: active, icon: DataAnalysis, color: '#f59e0b', bg: '#fffbeb' },
    { label: '平均评分', value: avg, icon: DataAnalysis, color: '#8b5cf6', bg: '#faf5ff' }
  ]
})

const jobPieOption = computed(() => {
  const list = jobs.value
  const done = list.filter(j => j.status === '已完成').length
  const active = list.filter(j => j.status === '进行中').length
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['50%', '80%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      emphasis: { label: { show: true, fontWeight: 'bold' } },
      data: [
        { value: done, name: '已完成', itemStyle: { color: '#22c55e' } },
        { value: active, name: '进行中', itemStyle: { color: '#f59e0b' } }
      ]
    }]
  }
})

const scoreColor = (s) => {
  if (s >= 90) return '#67C23A'
  if (s >= 70) return '#409EFF'
  if (s >= 50) return '#E6A23C'
  return '#F56C6C'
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
    await evaluateJob({
      jobId: currentJob.value.jobId,
      evaluationScore: evaluateForm.value.score,
      evaluationComment: evaluateForm.value.comment
    })
    ElMessage.success('评价成功')
    evaluateDialog.value = false
    loadJobs(jobsPage.value)
  } catch {}
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

onMounted(() => loadJobs())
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
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 16px; font-weight: 600; }

/* 统计卡片 */
.stat-card { cursor: default; }
.stat-card :deep(.el-card__body) { padding: 20px; }
.stat-inner { display: flex; align-items: center; gap: 16px; }
.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  border-radius: 12px;
  flex-shrink: 0;
}
.stat-num { font-size: 26px; font-weight: 700; color: #1e293b; line-height: 1; }
.stat-title { font-size: 13px; color: #94a3b8; margin-top: 4px; }

.credit-result { margin-top: 20px; display: flex; align-items: center; gap: 24px; }
.credit-meta p { margin: 4px 0; font-size: 13px; color: #909399; }
.quick-post-tip { color: #909399; font-size: 14px; line-height: 2; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
