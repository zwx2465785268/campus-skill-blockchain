<template>
  <div class="admin-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <el-icon :size="28"><Setting /></el-icon>
          <span class="header-title">管理员面板</span>
        </div>
        <div class="header-right">
          <el-tag>{{ store.state.username }}</el-tag>
          <el-tag type="danger">管理员</el-tag>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main>
        <el-row :gutter="24" style="margin-bottom:24px">
          <el-col :span="6" v-for="stat in stats" :key="stat.label">
            <el-card class="stat-card" shadow="hover" v-loading="statsLoading">
              <div class="stat-content">
                <el-icon :size="36" :color="stat.color"><component :is="stat.icon" /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">{{ stat.value }}</div>
                  <div class="stat-label">{{ stat.label }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="24">
          <el-col :span="12">
            <el-card>
              <template #header><span class="card-title">用户角色分布</span></template>
              <v-chart :option="rolePieOption" style="height:300px" autoresize />
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header><span class="card-title">技能审核状态</span></template>
              <v-chart :option="skillStatusPieOption" style="height:300px" autoresize />
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="24" style="margin-top:24px">
          <el-col :span="12">
            <el-card>
              <template #header><span class="card-title">信用分分布</span></template>
              <v-chart :option="creditBarOption" style="height:300px" autoresize />
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header><span class="card-title">平台数据概览</span></template>
              <v-chart :option="overviewOption" style="height:300px" autoresize />
            </el-card>
          </el-col>
        </el-row>

        <el-card style="margin-top:24px">
          <template #header>
            <div class="toolbar">
              <span class="card-title">用户管理</span>
              <el-button type="primary" :loading="loading" @click="loadUsers(1)">刷新</el-button>
            </div>
          </template>
          <el-table :data="users" border stripe v-loading="loading" empty-text="暂无用户数据">
            <el-table-column prop="userId" label="用户ID" width="200" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="roleType(row.role)" size="small">{{ row.role }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" width="170" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-popconfirm title="确认删除该用户？" @confirm="handleDelete(row.userId)">
                  <template #reference>
                    <el-button type="danger" size="small" :disabled="row.role === '管理员'">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap" v-if="total > 0">
            <el-pagination
              v-model:current-page="page"
              :page-size="size"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadUsers"
            />
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, OfficeBuilding, Document, Clock } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { listUsers, listUsersPage, deleteUser, adminStats } from '../api'

use([CanvasRenderer, PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useStore()
const router = useRouter()
const users = ref([])
const loading = ref(false)
const statsLoading = ref(false)
const allUsers = ref([])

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
  { label: '总用户', value: statsData.value.totalUsers, icon: User, color: '#409EFF' },
  { label: '总技能', value: statsData.value.totalSkills, icon: Document, color: '#67C23A' },
  { label: '总兼职', value: statsData.value.totalJobs, icon: OfficeBuilding, color: '#E6A23C' },
  { label: '待审核技能', value: statsData.value.pendingSkills, icon: Clock, color: '#F56C6C' }
])

const rolePieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['50%', '45%'],
    data: statsData.value.roleDistribution.map(item => ({
      value: item.value,
      name: item.name,
      itemStyle: { color: roleColor(item.name) }
    })),
    label: { formatter: '{b}: {c}' }
  }]
}))

const roleColor = (role) => {
  const map = { '学生': '#67C23A', '老师': '#E6A23C', '企业': '#909399', '管理员': '#F56C6C' }
  return map[role] || '#409EFF'
}

const skillStatusPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['50%', '45%'],
    data: statsData.value.skillStatusDistribution.map(item => ({
      value: item.value,
      name: item.name,
      itemStyle: { color: statusColor(item.name) }
    })),
    label: { formatter: '{b}: {c}' }
  }]
}))

const statusColor = (status) => {
  const map = { '待审核': '#E6A23C', '已审核': '#67C23A', '拒绝': '#F56C6C' }
  return map[status] || '#909399'
}

const creditBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 50, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: statsData.value.creditDistribution.map(d => d.name) },
  yAxis: { type: 'value', name: '人数' },
  series: [{
    type: 'bar',
    barWidth: '50%',
    data: statsData.value.creditDistribution.map(d => ({
      value: d.value,
      itemStyle: {
        color: creditBarColor(d.name)
      }
    }))
  }]
}))

const creditBarColor = (range) => {
  if (range === '90-100') return '#67C23A'
  if (range === '80-89') return '#409EFF'
  if (range === '70-79') return '#E6A23C'
  if (range === '60-69') return '#F56C6C'
  return '#909399'
}

const overviewOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 50, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: ['总用户', '总技能', '总兼职', '已审核', '待审核', '已拒绝'] },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    barWidth: '50%',
    data: [
      { value: statsData.value.totalUsers, itemStyle: { color: '#409EFF' } },
      { value: statsData.value.totalSkills, itemStyle: { color: '#67C23A' } },
      { value: statsData.value.totalJobs, itemStyle: { color: '#E6A23C' } },
      { value: statsData.value.approvedSkills, itemStyle: { color: '#67C23A' } },
      { value: statsData.value.pendingSkills, itemStyle: { color: '#E6A23C' } },
      { value: statsData.value.rejectedSkills, itemStyle: { color: '#F56C6C' } }
    ]
  }]
}))

const roleType = (role) => {
  const map = { '学生': 'success', '老师': 'warning', '企业': '', '管理员': 'danger' }
  return map[role] || 'info'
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
.stat-card .stat-content { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 14px; color: #909399; }
.card-title { font-size: 16px; font-weight: 600; }
.toolbar { display: flex; justify-content: space-between; align-items: center; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
