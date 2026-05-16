<template>
  <div class="project-detail">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/projects' }">项目列表</el-breadcrumb-item>
        <el-breadcrumb-item>项目详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 头部 -->
    <div class="detail-header">
      <div class="header-left">
        <h2>{{ project.projectName || '项目详情' }}</h2>
        <el-tag
          v-if="project.status !== undefined"
          :type="statusTagType(project.status)"
          effect="light"
          size="small"
        >
          {{ statusLabel(project.status) }}
        </el-tag>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleEdit">编辑</el-button>
        <el-button
          :type="project.status === 4 ? 'warning' : 'info'"
          @click="handleToggleArchive"
        >
          {{ project.status === 4 ? '取消归档' : '归档' }}
        </el-button>
        <el-popconfirm
          title="确认删除该项目吗？"
          confirm-button-type="danger"
          confirm-button-text="删除"
          @confirm="handleDelete"
        >
          <template #reference>
            <el-button type="danger">删除</el-button>
          </template>
        </el-popconfirm>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 选项卡 -->
    <template v-else>
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 选项卡1: 概览 -->
        <el-tab-pane label="概览" name="overview">
          <div class="tab-content">
            <!-- 快速统计 -->
            <el-row :gutter="20" class="stats-row">
              <el-col :span="6">
                <el-card shadow="never">
                  <div class="stat-item">
                    <div class="stat-value">{{ taskStats.total || 0 }}</div>
                    <div class="stat-label">任务总数</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div class="stat-item">
                    <div class="stat-value" style="color: var(--el-color-success)">{{ taskStats.completed || 0 }}</div>
                    <div class="stat-label">已完成</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div class="stat-item">
                    <div class="stat-value" style="color: var(--el-color-primary)">{{ members.length }}</div>
                    <div class="stat-label">成员</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="never">
                  <div class="stat-item">
                    <div class="stat-value" style="color: var(--el-color-danger)">{{ milestones.length }}</div>
                    <div class="stat-label">里程碑</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 基本信息 -->
            <el-card shadow="never" class="info-card">
              <template #header><span>基本信息</span></template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="项目名称">{{ project.projectName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="项目编码">{{ project.projectCode || '-' }}</el-descriptions-item>
                <el-descriptions-item label="项目类型">
                  <el-tag :type="typeTagType(project.projectType)" effect="plain" size="small">
                    {{ typeLabel(project.projectType) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="优先级">
                  <el-tag :type="priorityTagType(project.priority)" effect="plain" size="small">
                    {{ priorityLabel(project.priority) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="负责人">{{ project.managerName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="预算">{{ project.budget ? `¥${Number(project.budget).toLocaleString()}` : '-' }}</el-descriptions-item>
                <el-descriptions-item label="开始日期">{{ project.startDate || '-' }}</el-descriptions-item>
                <el-descriptions-item label="结束日期">{{ project.endDate || '-' }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="statusTagType(project.status)" effect="light" size="small">
                    {{ statusLabel(project.status) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">{{ formatDateTime(project.createTime) || '-' }}</el-descriptions-item>
                <el-descriptions-item label="项目描述" :span="2">{{ project.description || '暂无描述' }}</el-descriptions-item>
              </el-descriptions>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 选项卡2: 成员 -->
        <el-tab-pane label="成员" name="members">
          <div class="tab-content">
            <div class="tab-toolbar">
              <span class="tab-title">团队成员 ({{ members.length }})</span>
              <el-button type="primary" size="small" @click="showMemberDialog = true">
                <el-icon><Plus /></el-icon>
                添加成员
              </el-button>
            </div>
            <el-table :data="members" stripe v-loading="memberLoading">
              <el-table-column prop="userName" label="用户名" min-width="160" />
              <el-table-column label="角色" width="140">
                <template #default="{ row }">
                  <el-tag effect="plain" size="small">{{ roleNameByCode(row.role) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="加入时间" width="180">
                <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="120" align="center">
                <template #default="{ row }">
                  <template v-if="row.userId === project.managerId">
                    <el-tag type="warning" size="small">项目负责人</el-tag>
                  </template>
                  <el-popconfirm
                    v-else
                    title="确认移除该成员？"
                    confirm-button-type="danger"
                    @confirm="handleRemoveMember(row)"
                  >
                    <template #reference>
                      <el-button type="danger" link size="small">移除</el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!memberLoading && members.length === 0" description="暂无成员" />
          </div>
        </el-tab-pane>

        <!-- 选项卡3: 里程碑 -->
        <el-tab-pane label="里程碑" name="milestones">
          <div class="tab-content">
            <div class="tab-toolbar">
              <span class="tab-title">里程碑 ({{ milestones.length }})</span>
              <el-button type="primary" size="small" @click="openMilestoneDialog()">
                <el-icon><Plus /></el-icon>
                添加里程碑
              </el-button>
            </div>
            <el-table :data="milestones" stripe v-loading="milestoneLoading">
              <el-table-column prop="name" label="名称" min-width="160" />
              <el-table-column prop="planDate" label="计划日期" width="120">
                <template #default="{ row }">{{ row.planDate || '-' }}</template>
              </el-table-column>
              <el-table-column prop="actualDate" label="实际日期" width="120">
                <template #default="{ row }">{{ row.actualDate || '-' }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="140" align="center">
                <template #default="{ row }">
                  <el-tag :type="milestoneStatusTagType(row.status)" effect="light" size="small">
                    {{ milestoneStatusLabel(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" align="center">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="openMilestoneDialog(row)">编辑</el-button>
                  <el-popconfirm
                    title="确认删除此里程碑？"
                    confirm-button-type="danger"
                    @confirm="handleDeleteMilestone(row)"
                  >
                    <template #reference>
                      <el-button type="danger" link size="small">删除</el-button>
                    </template>
                  </el-popconfirm>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!milestoneLoading && milestones.length === 0" description="暂无里程碑" />
          </div>
        </el-tab-pane>

        <!-- 选项卡4: 任务 -->
        <el-tab-pane label="任务" name="tasks">
          <div class="tab-content">
            <div class="tab-toolbar">
              <span class="tab-title">项目任务 ({{ tasks.length }})</span>
              <el-button type="primary" size="small" @click="goToTaskList">
                查看所有任务
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            <el-table :data="tasks" stripe v-loading="taskLoading">
              <el-table-column prop="taskName" label="任务名称" min-width="180" show-overflow-tooltip />
              <el-table-column prop="assigneeName" label="负责人" width="130" />
              <el-table-column prop="priority" label="优先级" width="90" align="center">
                <template #default="{ row }">
                  <el-tag :type="priorityTagType(row.priority)" effect="plain" size="small">{{ priorityLabel(row.priority) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="110" align="center">
                <template #default="{ row }">
                  <el-tag :type="taskStatusTagType(row.status)" effect="light" size="small">{{ taskStatusLabel(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="progress" label="进度" width="140">
                <template #default="{ row }">
                  <el-progress :percentage="row.progress || 0" :stroke-width="16" />
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!taskLoading && tasks.length === 0" description="该项目暂无任务" />
          </div>
        </el-tab-pane>

        <!-- 选项卡5: 甘特图 -->
        <el-tab-pane label="甘特图" name="gantt">
          <div class="tab-content tab-gantt">
            <p>查看完整的甘特图时间线视图。</p>
            <el-button type="primary" @click="goToGantt">
              打开甘特图
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </template>

    <!-- 添加/编辑成员对话框 -->
    <el-dialog
      v-model="showMemberDialog"
      title="添加成员"
      width="420px"
      :close-on-click-modal="false"
    >
      <el-form :model="memberForm" label-width="80px">
        <el-form-item label="用户" required>
          <el-select
            v-model="memberForm.userId"
            placeholder="请选择用户"
            filterable
            style="width: 100%"
            :loading="userLoading"
            @change="onMemberUserChange"
          >
            <el-option
              v-for="u in userList"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="memberForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="r in roleOptions"
              :key="r.id"
              :label="r.roleName"
              :value="r.roleCode"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showMemberDialog = false">取消</el-button>
        <el-button type="primary" :loading="memberSubmitLoading" @click="handleAddMember">添加</el-button>
      </template>
    </el-dialog>

    <!-- 添加/编辑里程碑对话框 -->
    <el-dialog
      v-model="showMilestoneDialog"
      :title="milestoneForm.id ? '编辑里程碑' : '添加里程碑'"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form :model="milestoneForm" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="milestoneForm.name" placeholder="请输入里程碑名称" />
        </el-form-item>
        <el-form-item label="计划日期" required>
          <el-date-picker
            v-model="milestoneForm.planDate"
            type="date"
            placeholder="选择计划日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="实际日期">
          <el-date-picker
            v-model="milestoneForm.actualDate"
            type="date"
            placeholder="选择实际日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" required>
          <el-select v-model="milestoneForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已延迟" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showMilestoneDialog = false">取消</el-button>
        <el-button type="primary" :loading="milestoneSubmitLoading" @click="handleMilestoneSubmit">
          {{ milestoneForm.id ? '更新' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, ArrowRight } from '@element-plus/icons-vue'
import {
  getProject,
  deleteProject,
  archiveProject,
  getMembers,
  addMember,
  removeMember,
  getMilestones,
  addMilestone,
  updateMilestone,
  deleteMilestone
} from '@/api/project'
import { getProjectTasks, getTaskStats } from '@/api/task'
import { getUsers, getAllRoles } from '@/api/user'

const route = useRoute()
const router = useRouter()
const projectId = computed(() => route.params.id)

const loading = ref(true)
const activeTab = ref('overview')
const project = ref({})

// ============ 状态辅助方法 ============
const statusTagType = (s) => ({ 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'info' }[s] || 'info')
const statusLabel = (s) => ({ 0: '立项中', 1: '进行中', 2: '已暂停', 3: '已完成', 4: '已归档' }[s] || '未知')
const priorityTagType = (p) => ({ P0: 'danger', P1: 'warning', P2: 'primary', P3: 'info' }[p] || 'info')
const priorityLabel = (p) => ({ P0: '紧急', P1: '高', P2: '中', P3: '低' }[p] || '-')
const milestoneStatusTagType = (s) => ({ 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')
const milestoneStatusLabel = (s) => ({ 0: '未开始', 1: '进行中', 2: '已完成', 3: '已延迟' }[s] || '未知')
const taskStatusTagType = (s) => ({ 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'danger' }[s] || 'info')
const taskStatusLabel = (s) => ({ 0: '待处理', 1: '进行中', 2: '已暂停', 3: '已完成', 4: '已取消' }[s] || '未知')
const typeTagType = (t) => ({ mini_program: 'success', app: 'primary', web: 'warning', client: 'info' }[t] || 'info')
const typeLabel = (t) => ({ mini_program: '小程序', app: 'App', web: '网页类', client: '客户端' }[t] || t || '-')

const formatDateTime = (dt) => {
  if (!dt) return ''
  const d = new Date(dt)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

// ============ 获取项目 ============
const fetchProject = async () => {
  loading.value = true
  try {
    const res = await getProject(projectId.value)
    project.value = res.data
  } catch (err) {
    ElMessage.error(err.message || '加载项目失败')
    router.push('/projects')
  } finally {
    loading.value = false
  }
}

// ============ 任务统计 ============
const taskStats = ref({ total: 0, completed: 0 })

const fetchTaskStats = async () => {
  try {
    const res = await getTaskStats(projectId.value)
    // 后端返回 [{status:0,total:3},{status:3,total:2},...] —— 聚合
    const stats = res.data || []
    let total = 0, completed = 0
    for (const s of stats) {
      total += Number(s.total) || 0
      if (Number(s.status) === 3) completed = Number(s.total) || 0
    }
    taskStats.value = { total, completed }
  } catch {
    taskStats.value = { total: 0, completed: 0 }
  }
}

// ============ 成员 ============
const members = ref([])
const memberLoading = ref(false)
const showMemberDialog = ref(false)
const memberSubmitLoading = ref(false)
const userList = ref([])
const userLoading = ref(false)
const roleOptions = ref([])

const memberForm = reactive({
  userId: null,
  role: ''
})

const fetchMembers = async () => {
  memberLoading.value = true
  try {
    const res = await getMembers(projectId.value)
    members.value = res.data.records || res.data.rows || res.data.list || res.data || []
  } catch {
    members.value = []
  } finally {
    memberLoading.value = false
  }
}

const fetchUsers = async () => {
  userLoading.value = true
  try {
    const res = await getUsers({ page: 1, pageSize: 999 })
    userList.value = res.data.records || res.data.rows || res.data.list || res.data || []
  } catch {
    userList.value = []
  } finally {
    userLoading.value = false
  }
}

const fetchRoleOptions = async () => {
  try {
    const res = await getAllRoles()
    roleOptions.value = res.data || []
  } catch {
    roleOptions.value = []
  }
}

// 选用户后自动匹配系统角色
const onMemberUserChange = (userId) => {
  if (!userId) {
    memberForm.role = ''
    return
  }
  const user = userList.value.find(u => u.id === userId)
  if (user && user.role && user.role.roleCode) {
    memberForm.role = user.role.roleCode
  }
}

// 根据角色编码返回角色名称
const roleNameByCode = (code) => {
  if (!code) return '-'
  const found = roleOptions.value.find(r => r.roleCode === code)
  return found ? found.roleName : code
}

const handleAddMember = async () => {
  if (!memberForm.userId || !memberForm.role) {
    ElMessage.warning('请选择用户和角色')
    return
  }
  memberSubmitLoading.value = true
  try {
    await addMember({
      projectId: Number(projectId.value),
      userId: memberForm.userId,
      role: memberForm.role
    })
    ElMessage.success('成员添加成功')
    showMemberDialog.value = false
    memberForm.userId = null
    memberForm.role = ''
    fetchMembers()
  } catch (err) {
    ElMessage.error(err.message || '添加成员失败')
  } finally {
    memberSubmitLoading.value = false
  }
}

const handleRemoveMember = async (row) => {
  try {
    await removeMember(row.id)
    ElMessage.success('成员已移除')
    fetchMembers()
  } catch (err) {
    ElMessage.error(err.message || '移除成员失败')
  }
}

// ============ 里程碑 ============
const milestones = ref([])
const milestoneLoading = ref(false)
const showMilestoneDialog = ref(false)
const milestoneSubmitLoading = ref(false)

const milestoneForm = reactive({
  id: null,
  name: '',
  planDate: '',
  actualDate: '',
  status: 0
})

const fetchMilestones = async () => {
  milestoneLoading.value = true
  try {
    const res = await getMilestones(projectId.value)
    milestones.value = res.data.records || res.data.rows || res.data.list || res.data || []
  } catch {
    milestones.value = []
  } finally {
    milestoneLoading.value = false
  }
}

const openMilestoneDialog = (row) => {
  if (row) {
    milestoneForm.id = row.id
    milestoneForm.name = row.name || ''
    milestoneForm.planDate = row.planDate || ''
    milestoneForm.actualDate = row.actualDate || ''
    milestoneForm.status = row.status ?? 0
  } else {
    milestoneForm.id = null
    milestoneForm.name = ''
    milestoneForm.planDate = ''
    milestoneForm.actualDate = ''
    milestoneForm.status = 0
  }
  showMilestoneDialog.value = true
}

const resetMilestoneForm = () => {
  milestoneForm.id = null
  milestoneForm.name = ''
  milestoneForm.planDate = ''
  milestoneForm.actualDate = ''
  milestoneForm.status = 0
}

const handleMilestoneSubmit = async () => {
  if (!milestoneForm.name || !milestoneForm.planDate) {
    ElMessage.warning('名称和计划日期不能为空')
    return
  }
  milestoneSubmitLoading.value = true
  try {
    const payload = {
      projectId: Number(projectId.value),
      name: milestoneForm.name,
      planDate: milestoneForm.planDate,
      actualDate: milestoneForm.actualDate || null,
      status: milestoneForm.status
    }
    if (milestoneForm.id) {
      await updateMilestone(milestoneForm.id, payload)
      ElMessage.success('里程碑已更新')
    } else {
      await addMilestone(payload)
      ElMessage.success('里程碑已添加')
    }
    showMilestoneDialog.value = false
    resetMilestoneForm()
    fetchMilestones()
  } catch (err) {
    ElMessage.error(err.message || '保存里程碑失败')
  } finally {
    milestoneSubmitLoading.value = false
  }
}

const handleDeleteMilestone = async (row) => {
  try {
    await deleteMilestone(row.id)
    ElMessage.success('里程碑已删除')
    fetchMilestones()
  } catch (err) {
    ElMessage.error(err.message || '删除里程碑失败')
  }
}

// ============ 任务 ============
const tasks = ref([])
const taskLoading = ref(false)

const fetchTasks = async () => {
  taskLoading.value = true
  try {
    const res = await getProjectTasks(projectId.value)
    tasks.value = res.data.records || res.data.rows || res.data.list || res.data || []
  } catch {
    tasks.value = []
  } finally {
    taskLoading.value = false
  }
}

const goToTaskList = () => {
  router.push({ path: '/tasks', query: { projectId: projectId.value } })
}

const goToGantt = () => {
  router.push(`/projects/${projectId.value}/gantt`)
}

// ============ 操作 ============
const handleEdit = () => {
  router.push(`/projects/${projectId.value}/edit`)
}

const handleToggleArchive = async () => {
  try {
    await archiveProject(projectId.value)
    ElMessage.success(project.value.status === 4 ? '项目已取消归档' : '项目已归档')
    fetchProject()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  }
}

const handleDelete = async () => {
  try {
    await deleteProject(projectId.value)
    ElMessage.success('项目已删除')
    router.push('/projects')
  } catch (err) {
    ElMessage.error(err.message || '删除项目失败')
  }
}

// ============ 初始化 ============
onMounted(() => {
  fetchProject()
  fetchTaskStats()
  fetchMembers()
  fetchMilestones()
  fetchTasks()
  fetchUsers()
  fetchRoleOptions()
})
</script>

<style scoped>
.project-detail {
  padding: 20px;
}

.breadcrumb {
  margin-bottom: 16px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.header-actions {
  display: flex;
  gap: 8px;
}

.loading-wrapper {
  padding: 40px;
}

.tab-content {
  padding: 12px 8px;
}

.tab-gantt {
  text-align: center;
  padding: 60px 20px;
}

.tab-gantt p {
  margin-bottom: 16px;
  color: var(--el-text-color-secondary);
  font-size: 15px;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-item {
  text-align: center;
  padding: 8px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

.info-card {
  margin-top: 8px;
}

.tab-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.tab-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
</style>
