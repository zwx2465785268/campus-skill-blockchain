<template>
  <div class="reviewer-dashboard modern-dashboard">
    <el-container>
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-box logo-reviewer">
            <el-icon :size="24"><Checked /></el-icon>
          </div>
          <span class="header-title">校级审核工作台</span>
        </div>
        <div class="header-right">
          <el-tag type="primary" size="large" effect="light" class="user-tag">{{ store.state.username }}</el-tag>
          <el-tag effect="dark" class="role-tag" style="background: #7c3aed;">校级审核员</el-tag>
          <el-button type="danger" text class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="app-main">
        <div class="page-container">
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

          <div class="dashboard-card table-card">
            <div class="card-header toolbar">
              <span class="card-title">教师已通过 · 待校级审核</span>
              <el-button type="primary" class="action-btn" :loading="loading" @click="loadData(1)">刷新列表</el-button>
            </div>

            <el-table :data="skills" class="modern-table" v-loading="loading" empty-text="没有待校级审核的技能，请等待教师审核">
              <el-table-column prop="skillName" label="技能名称" min-width="150">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.skillName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="技能描述" show-overflow-tooltip min-width="220" />
              <el-table-column prop="teacherUsername" label="初审教师" width="100">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.teacherUsername }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="teacherVerifyDate" label="教师审核时间" width="180">
                <template #default="{ row }">
                  <span class="time-text"><el-icon><Clock /></el-icon> {{ row.teacherVerifyDate || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="studentUsername" label="学生" min-width="120" />
              <el-table-column prop="certificateUrl" label="证书链接" width="100" align="center">
                <template #default="{ row }">
                  <el-link v-if="row.certificateUrl" :href="row.certificateUrl" target="_blank" type="primary" :underline="false">查看</el-link>
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
              <el-table-column prop="imageUrl" label="证书图片" width="80" align="center">
                <template #default="{ row }">
                  <el-image v-if="row.imageUrl" :src="row.imageUrl" :preview-src-list="[row.imageUrl]" style="width:40px;height:40px;border-radius:6px" fit="cover" />
                  <span v-else class="empty-text">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="170" fixed="right" align="center">
                <template #default="{ row }">
                  <el-button type="success" size="small" class="op-btn" @click="approve(row)">通过</el-button>
                  <el-button type="danger" size="small" class="op-btn" plain @click="showReject(row)">拒绝</el-button>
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
                @current-change="loadData"
              />
            </div>
          </div>

          <div class="dashboard-card table-card" style="margin-top: 24px;">
            <div class="card-header">
              <span class="card-title">历史审核记录（近50条）</span>
            </div>
            <el-table :data="historySkills" class="modern-table" v-loading="historyLoading" empty-text="暂无历史审核记录">
              <el-table-column prop="skillName" label="技能名称" min-width="150">
                <template #default="{ row }">
                  <span class="strong-text">{{ row.skillName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="审核结果" width="120" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusType(row.status)" effect="light" round size="small">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="schoolVerifyDate" label="审核时间" width="180">
                <template #default="{ row }">
                  <span class="time-text"><el-icon><Clock /></el-icon> {{ row.schoolVerifyDate || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="txId" label="链上交易ID" min-width="220" show-overflow-tooltip>
                <template #default="{ row }">
                  <span class="code-text" v-if="row.txId">{{ row.txId }}</span>
                  <span class="empty-text" v-else>-</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="rejectVisible" title="校级拒绝原因" width="420px" class="modern-dialog" destroy-on-close>
      <div class="dialog-body">
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="4"
          placeholder="请输入拒绝原因，将反馈给教师和学生..."
        />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectVisible = false" class="dialog-btn">取消</el-button>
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
import { Checked, Clock, Document, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { pendingSchoolSkillsPage, schoolVerifySkill, allSkillsPage } from '../api'

const store = useStore()
const router = useRouter()
const skills = ref([])
const loading = ref(false)

const page = ref(1)
const size = ref(10)
const total = ref(0)

const rejectVisible = ref(false)
const rejectReason = ref('')
const currentSkill = ref(null)

const historySkills = ref([])
const historyLoading = ref(false)

const statCards = computed(() => [
  { label: '待校级审核', value: total.value, icon: Clock, color: '#f59e0b', bg: '#fffbeb' },
  { label: '今日通过', value: '-', icon: CircleCheck, color: '#10b981', bg: '#ecfdf5' },
  { label: '今日拒绝', value: '-', icon: CircleClose, color: '#ef4444', bg: '#fef2f2' },
  { label: '审核总数', value: '-', icon: Document, color: '#3b82f6', bg: '#eff6ff' }
])

const statusType = (status) => {
  const map = { '已审核': 'success', '校级拒绝': 'danger' }
  return map[status] || 'info'
}

const loadData = async (p = 1) => {
  loading.value = true
  try {
    const res = await pendingSchoolSkillsPage(p, size.value)
    skills.value = res.data.records || []
    total.value = res.data.total || 0
    page.value = p
  } finally {
    loading.value = false
  }
}

const loadHistory = async () => {
  historyLoading.value = true
  try {
    const res = await allSkillsPage(1, 50)
    const all = res.data.records || []
    historySkills.value = all.filter(s => s.schoolVerifyDate != null)
  } finally {
    historyLoading.value = false
  }
}

const approve = async (row) => {
  try {
    await schoolVerifySkill({ skillId: row.skillId, status: '已审核', rejectReason: '' })
    ElMessage.success('校级审核通过，技能已认证上链')
    loadData(page.value)
    loadHistory()
  } catch {}
}

const showReject = (row) => {
  currentSkill.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

const confirmReject = async () => {
  try {
    await schoolVerifySkill({
      skillId: currentSkill.value.skillId,
      status: '校级拒绝',
      rejectReason: rejectReason.value
    })
    ElMessage.success('校级已拒绝')
    rejectVisible.value = false
    loadData(page.value)
    loadHistory()
  } catch {}
}

const handleLogout = () => {
  store.commit('logout')
  router.push('/login')
}

onMounted(() => {
  loadData()
  loadHistory()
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
.logo-reviewer {
  background: linear-gradient(135deg, #7c3aed, #a78bfa);
  box-shadow: 0 2px 8px rgba(124, 58, 237, 0.3);
}
.header-title { font-size: 18px; font-weight: 700; color: #0f172a; letter-spacing: 0.5px; }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-tag, .role-tag { border-radius: 6px; font-weight: 500; border: none; }
.user-tag { background: #eff6ff; color: #1d4ed8; }
.logout-btn { font-weight: 600; border-radius: 6px; }
.logout-btn:hover { background: #fef2f2; }

/* Main */
.app-main {
  padding: 32px;
  min-height: calc(100vh - 64px);
}
.page-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* Cards */
.dashboard-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.03);
  box-sizing: border-box;
}
.card-header { margin-bottom: 20px; }
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  background: #7c3aed;
  border-radius: 2px;
  margin-right: 8px;
}

.stat-row { margin-bottom: 24px; }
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

.action-btn {
  border-radius: 8px;
  font-weight: 600;
  padding: 8px 20px;
}

/* Table */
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
.code-text { font-family: monospace; font-size: 12px; color: #64748b; background: #f1f5f9; padding: 2px 6px; border-radius: 4px; }
.empty-text { color: #cbd5e1; }
.time-text { color: #64748b; font-size: 13px; display: flex; align-items: center; gap: 4px; }
.op-btn { border-radius: 6px; font-weight: 600; }
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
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
.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }
.dialog-btn { border-radius: 8px; font-weight: 600; padding: 8px 24px; }
</style>
