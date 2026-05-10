<template>
  <div class="teacher-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-icon :size="28"><School /></el-icon>
          <span class="header-title">教师工作台</span>
        </div>
        <div class="header-right">
          <el-tag>{{ store.state.username }}</el-tag>
          <el-tag type="warning">老师</el-tag>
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
          <el-col :span="16">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span class="card-title">待审核技能</span>
                  <el-button type="primary" :loading="loading" @click="loadPending(1)">刷新列表</el-button>
                </div>
              </template>
              <el-table :data="skills" border stripe v-loading="loading" empty-text="没有待审核的技能">
                <el-table-column prop="skillName" label="技能名称" />
                <el-table-column prop="description" label="描述" show-overflow-tooltip />
                <el-table-column prop="userId" label="学生ID" width="180" />
                <el-table-column prop="certificateUrl" label="证书链接" width="120">
                  <template #default="{ row }">
                    <el-link v-if="row.certificateUrl" :href="row.certificateUrl" target="_blank">查看</el-link>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="submissionDate" label="提交时间" width="170" />
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button type="success" size="small" @click="approve(row)">通过</el-button>
                    <el-button type="danger" size="small" @click="showReject(row)">拒绝</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <div class="pagination-wrap" v-if="pendingTotal > 0">
                <el-pagination
                  v-model:current-page="pendingPage"
                  :page-size="pendingSize"
                  :total="pendingTotal"
                  layout="total, prev, pager, next"
                  @current-change="loadPending"
                />
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card style="margin-bottom:20px">
              <template #header><span class="card-title">审核状态分布</span></template>
              <v-chart v-if="reviewTotal > 0" :option="reviewPieOption" style="height:220px" autoresize />
              <el-empty v-else description="暂无审核数据" :image-size="80" />
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top:24px">
          <template #header>
            <span class="card-title">学生技能查询</span>
          </template>
          <div style="display:flex;gap:12px">
            <el-input v-model="searchUserId" placeholder="输入学生ID，留空查看全部" style="width:300px" @keyup.enter="searchSkills" />
            <el-button type="primary" @click="searchSkills">查询</el-button>
          </div>
          <el-table :data="searchedSkills" border stripe style="margin-top:16px" v-loading="searchLoading" empty-text="暂无数据">
            <el-table-column prop="skillName" label="技能名称" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="submissionDate" label="提交时间" width="170" />
            <el-table-column prop="verifyDate" label="审核时间" width="170" />
          </el-table>
          <div class="pagination-wrap" v-if="searchTotal > 0">
            <el-pagination
              v-model:current-page="searchPage"
              :page-size="searchSize"
              :total="searchTotal"
              layout="total, prev, pager, next"
              @current-change="loadSearchPage"
            />
          </div>
        </el-card>
      </el-main>
    </el-container>

    <el-dialog v-model="rejectDialog" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialog = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { School, Clock, CircleCheck, CircleClose } from '@element-plus/icons-vue'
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
  { label: '审核通过', value: reviewApproved.value, icon: CircleCheck, color: '#22c55e', bg: '#f0fdf4' },
  { label: '已拒绝', value: reviewRejected.value, icon: CircleClose, color: '#ef4444', bg: '#fef2f2' },
  { label: '本月审核', value: reviewTotal.value, icon: School, color: '#3b82f6', bg: '#eff6ff' }
])

const reviewPieOption = computed(() => {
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
        { value: reviewApproved.value, name: '已审核', itemStyle: { color: '#22c55e' } },
        { value: reviewRejected.value, name: '已拒绝', itemStyle: { color: '#ef4444' } },
        { value: pendingTotal.value, name: '待审核', itemStyle: { color: '#f59e0b' } }
      ]
    }]
  }
})

const statusType = (status) => {
  const map = { '待审核': 'warning', '已审核': 'success', '拒绝': 'danger' }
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
    reviewApproved.value = all.filter(s => s.status === '已审核').length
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
    await verifySkill({ skillId: row.skillId, status: '已审核', rejectReason: '' })
    ElMessage.success('审核通过')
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
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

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
</style>
