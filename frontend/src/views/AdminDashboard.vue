<template>
  <div class="admin-dashboard modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-box logo-admin">
            <el-icon :size="24"><Setting /></el-icon>
          </div>
          <span class="header-title">管理员面板</span>
        </div>
        <div class="header-right">
          <el-tag type="primary" size="large" effect="light" class="user-tag">{{ store.state.username }}</el-tag>
          <el-tag effect="dark" type="danger" class="role-tag">管理员</el-tag>
          <el-button type="danger" text class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="app-main">
        <div class="page-container">
          <!-- 核心指标统计卡片 -->
          <el-row :gutter="24" class="stat-row">
            <el-col :span="6" v-for="stat in stats" :key="stat.label">
              <div class="dashboard-card stat-card" v-loading="statsLoading">
                <div class="stat-icon-wrapper" :style="{ backgroundColor: stat.bgColor }">
                  <el-icon :size="28" :color="stat.color"><component :is="stat.icon" /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stat.value }}</div>
                  <div class="stat-label">{{ stat.label }}</div>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="24" class="chart-row">
            <el-col :span="12">
              <div class="dashboard-card">
                <div class="card-header">
                  <span class="card-title">用户角色分布</span>
                </div>
                <v-chart :option="rolePieOption" style="height:280px" autoresize />
              </div>
            </el-col>
            <el-col :span="12">
              <div class="dashboard-card">
                <div class="card-header">
                  <span class="card-title">技能审核状态</span>
                </div>
                <v-chart :option="skillStatusPieOption" style="height:280px" autoresize />
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="24" class="chart-row">
            <el-col :span="12">
              <div class="dashboard-card">
                <div class="card-header">
                  <span class="card-title">信用分分布</span>
                </div>
                <v-chart :option="creditBarOption" style="height:280px" autoresize />
              </div>
            </el-col>
            <el-col :span="12">
              <div class="dashboard-card">
                <div class="card-header">
                  <span class="card-title">平台数据概览</span>
                </div>
                <v-chart :option="overviewOption" style="height:280px" autoresize />
              </div>
            </el-col>
          </el-row>

          <!-- 用户管理表格 -->
          <div class="dashboard-card table-card">
            <div class="card-header toolbar">
              <span class="card-title">用户管理</span>
              <el-button type="primary" class="action-btn" :loading="loading" @click="loadUsers(1)">刷新数据</el-button>
            </div>
            
            <el-table :data="users" class="modern-table" v-loading="loading" empty-text="暂无用户数据">
              <el-table-column prop="userId" label="用户ID" min-width="220" />
              <el-table-column prop="username" label="用户名" min-width="150">
                <template #default="{ row }">
                  <span class="username-text">{{ row.username }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="role" label="角色" width="120">
                <template #default="{ row }">
                  <el-tag :type="roleType(row.role)" effect="light" round size="small" class="role-badge">{{ row.role }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="注册时间" width="200">
                <template #default="{ row }">
                  <span class="time-text"><el-icon><Clock /></el-icon> {{ row.createTime }}</span>
                </template>
              </el-table-column>
              <el-table-column label="所属教师" width="100">
                <template #default="{ row }">
                  <span v-if="row.teacherUsername" class="strong-text">{{ row.teacherUsername }}</span>
                  <span v-else class="empty-text">未分配</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right" align="center">
                <template #default="{ row }">
                  <template v-if="row.role === '学生'">
                    <el-button type="primary" size="small" class="op-btn" @click="showAssignTeacher(row)">
                      {{ row.teacherId ? '更改教师' : '分配教师' }}
                    </el-button>
                    <el-popconfirm title="确认删除该学生？" @confirm="handleDelete(row.userId)">
                      <template #reference>
                        <el-button type="danger" text bg size="small" class="delete-btn">删除</el-button>
                      </template>
                    </el-popconfirm>
                  </template>
                  <template v-else-if="row.role !== '管理员'">
                    <el-popconfirm title="确认删除该用户？" @confirm="handleDelete(row.userId)">
                      <template #reference>
                        <el-button type="danger" text bg size="small" class="delete-btn">删除</el-button>
                      </template>
                    </el-popconfirm>
                  </template>
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
            </el-table>
            
            <div class="pagination-wrap" v-if="total > 0">
              <el-pagination
                v-model:current-page="page"
                :page-size="size"
                :total="total"
                background
                layout="total, prev, pager, next"
                @current-change="loadUsers"
              />
            </div>
          </div>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="assignTeacherVisible" title="分配教师" width="400px" destroy-on-close>
      <div class="dialog-body">
        <p style="margin-bottom:12px;color:#64748b;">为 <strong>{{ assignStudent?.username }}</strong> 选择指导教师</p>
        <el-select v-model="selectedTeacherId" placeholder="选择教师" style="width:100%" filterable>
          <el-option v-for="t in teacherList" :key="t.userId" :label="t.username" :value="t.userId" />
        </el-select>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="assignTeacherVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAssignTeacher">确认分配</el-button>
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
import { User, OfficeBuilding, Document, Clock, Setting } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { listUsers, listUsersPage, deleteUser, adminStats } from '../api'
import { listTeachers, assignTeacher } from '../api'

use([CanvasRenderer, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useStore()
const router = useRouter()
const users = ref([])
const loading = ref(false)
const statsLoading = ref(false)
const allUsers = ref([])

const assignTeacherVisible = ref(false)
const assignStudent = ref(null)
const selectedTeacherId = ref('')
const teacherList = ref([])

const page = ref(1)
const size = ref(10)
const total = ref(0)

const statsData = ref({
  totalUsers: 0,
  totalSkills: 0,
  totalJobs: 0,
  pendingSkills: 0,
  approvedSkills: 0,
  rejectedSkills: 0,
  skillStatusDistribution: [],
  roleDistribution: [],
  creditDistribution: []
})

const stats = computed(() => [
  { label: '总用户', value: statsData.value.totalUsers, icon: User, color: '#3b82f6', bgColor: '#eff6ff' },
  { label: '总技能', value: statsData.value.totalSkills, icon: Document, color: '#10b981', bgColor: '#ecfdf5' },
  { label: '总兼职', value: statsData.value.totalJobs, icon: OfficeBuilding, color: '#8b5cf6', bgColor: '#f5f3ff' },
  { label: '待审核技能', value: statsData.value.pendingSkills, icon: Clock, color: '#f59e0b', bgColor: '#fffbeb' }
])

const rolePieOption = computed(() => ({
  tooltip: { trigger: 'item', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
  legend: { bottom: 0, icon: 'circle', textStyle: { color: '#64748b' } },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['50%', '45%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    data: statsData.value.roleDistribution.map(item => ({
      value: item.value,
      name: item.name,
      itemStyle: { color: roleColor(item.name) }
    })),
    label: { formatter: '{b}: {c}', color: '#475569' }
  }]
}))

const roleColor = (role) => {
  const map = { '学生': '#10b981', '老师': '#f59e0b', '企业': '#64748b', '管理员': '#ef4444' }
  return map[role] || '#3b82f6'
}

const skillStatusPieOption = computed(() => ({
  tooltip: { trigger: 'item', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
  legend: { bottom: 0, icon: 'circle', textStyle: { color: '#64748b' } },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['50%', '45%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    data: statsData.value.skillStatusDistribution.map(item => ({
      value: item.value,
      name: item.name,
      itemStyle: { color: statusColor(item.name) }
    })),
    label: { formatter: '{b}: {c}', color: '#475569' }
  }]
}))

const statusColor = (status) => {
  const map = { '待审核': '#f59e0b', '已审核': '#10b981', '拒绝': '#ef4444' }
  return map[status] || '#94a3b8'
}

const creditBarOption = computed(() => ({
  tooltip: { trigger: 'axis', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { 
    type: 'category', 
    data: statsData.value.creditDistribution.map(d => d.name),
    axisLabel: { color: '#64748b' },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisTick: { show: false }
  },
  yAxis: { 
    type: 'value', 
    name: '人数',
    nameTextStyle: { color: '#94a3b8' },
    axisLabel: { color: '#64748b' },
    splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
  },
  series: [{
    type: 'bar',
    barWidth: '32px',
    data: statsData.value.creditDistribution.map(d => ({
      value: d.value,
      itemStyle: {
        color: creditBarColor(d.name),
        borderRadius: [4, 4, 0, 0]
      }
    }))
  }]
}))

const creditBarColor = (range) => {
  if (range === '90-100') return '#10b981'
  if (range === '80-89') return '#3b82f6'
  if (range === '70-79') return '#f59e0b'
  if (range === '60-69') return '#ef4444'
  return '#94a3b8'
}

const overviewOption = computed(() => ({
  tooltip: { trigger: 'axis', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { 
    type: 'category', 
    data: ['总用户', '总技能', '总兼职', '已审核', '待审核', '已拒绝'],
    axisLabel: { color: '#64748b', fontSize: 11 },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisTick: { show: false }
  },
  yAxis: { 
    type: 'value',
    axisLabel: { color: '#64748b' },
    splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
  },
  series: [{
    type: 'bar',
    barWidth: '24px',
    data: [
      { value: statsData.value.totalUsers, itemStyle: { color: '#3b82f6' } },
      { value: statsData.value.totalSkills, itemStyle: { color: '#10b981' } },
      { value: statsData.value.totalJobs, itemStyle: { color: '#8b5cf6' } },
      { value: statsData.value.approvedSkills, itemStyle: { color: '#10b981' } },
      { value: statsData.value.pendingSkills, itemStyle: { color: '#f59e0b' } },
      { value: statsData.value.rejectedSkills, itemStyle: { color: '#ef4444' } }
    ],
    itemStyle: { borderRadius: [4, 4, 0, 0] }
  }]
}))

const roleType = (role) => {
  const map = { '学生': 'success', '老师': 'warning', '企业': 'info', '管理员': 'danger' }
  return map[role] || 'primary'
}

const loadStats = async () => {
  statsLoading.value = true
  try {
    const res = await adminStats()
    if (res.data) {
      statsData.value = res.data
    }
  } catch {
    ElMessage.error('加载统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

const loadUsers = async (p = 1) => {
  loading.value = true
  try {
    const res = await listUsersPage(p, size.value)
    users.value = res.data.records || []
    total.value = res.data.total || 0
    page.value = p

    const all = await listUsers()
    allUsers.value = all.data || []
  } finally {
    loading.value = false
  }
}

const handleDelete = async (userId) => {
  try {
    await deleteUser(userId)
    ElMessage.success('删除成功')
    loadUsers(page.value)
    loadStats()
  } catch {}
}

const showAssignTeacher = async (student) => {
  assignStudent.value = student
  selectedTeacherId.value = student.teacherId || ''
  teacherList.value = []
  try {
    const res = await listTeachers()
    teacherList.value = res.data || []
  } catch {}
  assignTeacherVisible.value = true
}

const confirmAssignTeacher = async () => {
  if (!selectedTeacherId.value) {
    ElMessage.warning('请选择教师')
    return
  }
  try {
    await assignTeacher(assignStudent.value.userId, selectedTeacherId.value)
    ElMessage.success('教师分配成功')
    assignTeacherVisible.value = false
    loadUsers(page.value)
  } catch {}
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

onMounted(() => {
  loadStats()
  loadUsers()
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
.logo-admin {
  background: linear-gradient(135deg, #ef4444, #f43f5e);
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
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
  background: #ef4444; /* Admin accent color */
  border-radius: 2px;
  margin-right: 8px;
}

/* Layout Rows */
.stat-row { margin-bottom: 24px; }
.chart-row { margin-bottom: 24px; }
.table-card { padding-top: 24px; }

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

/* Table Section */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.action-btn {
  border-radius: 8px;
  font-weight: 600;
  padding: 8px 20px;
}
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

.username-text { font-weight: 600; color: #334155; }
.role-badge { font-weight: 600; border: none; }
.time-text {
  color: #64748b;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.delete-btn { font-weight: 600; border-radius: 6px; }
.op-btn { border-radius: 6px; font-weight: 600; }

.pagination-wrap { 
  display: flex; 
  justify-content: flex-end; 
  margin-top: 24px; 
}

</style>
