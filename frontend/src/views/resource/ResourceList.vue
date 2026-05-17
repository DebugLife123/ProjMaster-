<template>
  <div class="resource-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>资源管理</h2>
    </div>

    <!-- 项目选择器 (共享) -->
    <el-card class="project-selector-card" shadow="never">
      <el-form inline label-width="auto">
        <el-form-item label="项目">
          <el-select
            v-model="selectedProjectId"
            placeholder="选择项目"
            style="width: 260px"
            clearable
          >
            <el-option
              v-for="p in projects"
              :key="p.id"
              :label="p.projectName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 选项卡 -->
    <el-tabs v-model="activeTab" type="border-card">
      <!-- ============ Tab 1: Work Hours ============ -->
      <el-tab-pane label="工时" name="workHours">
        <template v-if="!selectedProjectId">
          <el-empty description="请先选择项目" />
        </template>
        <template v-else>
          <!-- 登记工时按钮 -->
          <div class="section-header">
            <span class="section-title">工时记录</span>
            <el-button type="primary" @click="openLogDialog">
              <el-icon><Plus /></el-icon>
              登记工时
            </el-button>
          </div>

          <!-- 工时表格 -->
          <el-card shadow="never" class="subsection-card">
            <el-table
              v-loading="workHourLoading"
              :data="workHourList"
              stripe
              style="width: 100%"
            >
              <el-table-column prop="userName" label="用户" width="120" />
              <el-table-column prop="workDate" label="工作日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.workDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="workHours" label="工时" width="90" align="center" />
              <el-table-column prop="taskName" label="任务" min-width="140" show-overflow-tooltip />
              <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
            </el-table>

            <el-empty
              v-if="!workHourLoading && workHourList.length === 0"
              description="暂无工时记录"
            />
          </el-card>

          <!-- 月度报告 -->
          <div class="section-header" style="margin-top: 24px;">
            <span class="section-title">月度报告</span>
          </div>
          <el-card shadow="never" class="subsection-card">
            <el-table
              v-loading="monthlyLoading"
              :data="monthlyReportList"
              stripe
              style="width: 100%"
            >
              <el-table-column prop="month" label="月份" width="140" sortable />
              <el-table-column prop="totalHours" label="总工时" width="140" align="center" />
              <el-table-column prop="userCount" label="人数" width="140" align="center" />
            </el-table>

            <el-empty
              v-if="!monthlyLoading && monthlyReportList.length === 0"
              description="暂无月度报告数据"
            />
          </el-card>

          <!-- 成员负载 -->
          <div class="section-header" style="margin-top: 24px;">
            <span class="section-title">成员负载</span>
          </div>
          <el-card shadow="never" class="subsection-card">
            <div v-if="memberLoadList.length > 0" class="member-load-list">
              <div
                v-for="member in memberLoadList"
                :key="member.userId || member.userName"
                class="member-load-item"
              >
                <div class="member-load-header">
                  <span class="member-name">{{ member.userName }}</span>
                  <span class="member-hours">
                    {{ member.workHours }} / {{ member.expectedHours }} h
                  </span>
                </div>
                <el-progress
                  :percentage="Math.min(Math.round((member.workHours / (member.expectedHours || 1)) * 100), 100)"
                  :status="member.workHours >= member.expectedHours ? 'success' : 'warning'"
                  :stroke-width="16"
                />
              </div>
            </div>
            <el-empty
              v-else-if="!memberLoadLoading"
              description="暂无成员负载数据"
            />
          </el-card>
        </template>
      </el-tab-pane>

      <!-- ============ Tab 2: Budget ============ -->
      <el-tab-pane label="预算" name="budget">
        <template v-if="!selectedProjectId">
          <el-empty description="请先选择项目" />
        </template>
        <template v-else>
          <!-- 预算汇总栏 -->
          <el-row :gutter="16" class="budget-summary">
            <el-col :span="8">
              <el-card shadow="never" class="budget-summary-card">
                <div class="summary-label">计划总计</div>
                <div class="summary-value">¥ {{ budgetSummary.totalPlanned }}</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="never" class="budget-summary-card">
                <div class="summary-label">实际总计</div>
                <div class="summary-value">¥ {{ budgetSummary.totalActual }}</div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="never" class="budget-summary-card">
                <div class="summary-label">差异总计</div>
                <div
                  class="summary-value"
                  :class="budgetSummary.totalDifference >= 0 ? 'text-success' : 'text-danger'"
                >
                  ¥ {{ budgetSummary.totalDifference }}
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 预算操作 -->
          <div class="section-header">
            <span class="section-title">预算详情</span>
            <el-button type="primary" @click="openBudgetDialog(false)">
              <el-icon><Plus /></el-icon>
              添加预算
            </el-button>
          </div>

          <!-- 预算表格 -->
          <el-card shadow="never" class="subsection-card">
            <el-table
              v-loading="budgetLoading"
              :data="budgetList"
              stripe
              style="width: 100%"
            >
              <el-table-column prop="budgetType" label="预算类型" width="120" align="center">
                <template #default="{ row }">
                  <el-tag effect="plain" size="small">{{ row.budgetType }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="plannedAmount" label="计划金额 (¥)" width="140" align="right" />
              <el-table-column prop="actualAmount" label="实际金额 (¥)" width="140" align="right" />
              <el-table-column label="差异 (¥)" width="140" align="right">
                <template #default="{ row }">
                  <span :class="(row.plannedAmount - row.actualAmount) >= 0 ? 'text-success' : 'text-danger'">
                    {{ (row.plannedAmount - row.actualAmount).toFixed(2) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
              <el-table-column label="审批文件" width="160" show-overflow-tooltip>
                <template #default="{ row }">
                  <a
                    v-if="row.approvalFileName"
                    href="javascript:void(0)"
                    class="file-link"
                    @click="downloadBudgetFile(row)"
                  >
                    <el-icon><Document /></el-icon>
                    {{ row.approvalFileName }}
                  </a>
                  <span v-else class="text-muted">-</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right" align="center">
                <template #default="{ row }">
                  <el-button type="warning" link size="small" @click="openBudgetDialog(true, row)">
                    编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-empty
              v-if="!budgetLoading && budgetList.length === 0"
              description="暂无预算数据"
            />
          </el-card>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- ====== Log Work Hour Dialog ====== -->
    <el-dialog
      v-model="workHourDialogVisible"
      title="登记工时"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="workHourFormRef"
        :model="workHourForm"
        :rules="workHourRules"
        label-width="120px"
      >
        <el-form-item label="项目" prop="projectId">
          <el-select
            v-model="workHourForm.projectId"
            placeholder="选择项目"
            style="width: 100%"
            disabled
          >
            <el-option
              v-for="p in projects"
              :key="p.id"
              :label="p.projectName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户" prop="userId">
          <el-select
            v-model="workHourForm.userId"
            placeholder="选择用户"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="u in users"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务" prop="taskId">
          <el-select
            v-model="workHourForm.taskId"
            placeholder="选择任务"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="t in tasks"
              :key="t.id"
              :label="t.taskName || t.name"
              :value="t.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="工作日期" prop="workDate">
          <el-date-picker
            v-model="workHourForm.workDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="工时" prop="workHours">
          <el-input-number
            v-model="workHourForm.workHours"
            :min="0.5"
            :max="24"
            :step="0.5"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="workHourForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="workHourDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleLogWorkHour">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- ====== Budget Dialog (Create / Edit) ====== -->
    <el-dialog
      v-model="budgetDialogVisible"
      :title="budgetIsEdit ? '编辑预算' : '设置预算'"
      width="540px"
      :close-on-click-modal="false"
      @closed="resetBudgetDialog"
    >
      <el-form
        ref="budgetFormRef"
        :model="budgetForm"
        :rules="budgetRules"
        label-width="120px"
      >
        <el-form-item label="预算类型" prop="budgetType">
          <el-select v-model="budgetForm.budgetType" placeholder="选择类型" style="width: 100%">
            <el-option label="人力" value="人力" />
            <el-option label="设备" value="设备" />
            <el-option label="软件" value="软件" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划金额" prop="plannedAmount">
          <el-input-number
            v-model="budgetForm.plannedAmount"
            :min="0"
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="budgetIsEdit" label="实际金额" prop="actualAmount">
          <el-input-number
            v-model="budgetForm.actualAmount"
            :min="0"
            :step="100"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="budgetForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="审批文件" prop="approvalFileId" required>
          <div class="approval-upload">
            <el-upload
              ref="budgetUploadRef"
              :auto-upload="false"
              :limit="1"
              :on-change="handleBudgetFileChange"
              :on-exceed="handleBudgetFileExceed"
              :on-remove="handleBudgetFileRemove"
              :file-list="budgetFileList"
              accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png,.zip"
            >
              <el-button type="primary" plain size="small">
                <el-icon><Upload /></el-icon>
                选择文件
              </el-button>
              <template #tip>
                <div class="el-upload__tip">支持 PDF/Word/Excel/图片/ZIP，必传</div>
              </template>
            </el-upload>
            <div v-if="budgetForm.approvalFileName && !pendingBudgetFile" class="current-file">
              <el-icon><Document /></el-icon>
              <span>{{ budgetForm.approvalFileName }}</span>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="budgetDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting || budgetUploading" @click="handleBudgetSubmit">
          {{ budgetIsEdit ? '保存' : '设置' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Upload, Document } from '@element-plus/icons-vue'
import { getProjects, getProjectMemberUsers } from '@/api/project'
import { getProjectTasks } from '@/api/task'
import {
  logWorkHour,
  getWorkHours,
  getMonthlyReport,
  getMemberLoad,
  setBudget,
  updateBudget,
  getBudgets
} from '@/api/resource'
import { uploadSharedFile, deleteFile, getDownloadUrl } from '@/api/file'

// ====================== 状态 ======================

// ---- 页面状态 ----
const activeTab = ref('workHours')
const selectedProjectId = ref(null)

// ---- 查询数据 ----
const projects = ref([])
const users = ref([])
const tasks = ref([])

// ---- 工时 ----
const workHourLoading = ref(false)
const workHourList = ref([])
const monthlyLoading = ref(false)
const monthlyReportList = ref([])
const memberLoadLoading = ref(false)
const memberLoadList = ref([])

// ---- 预算 ----
const budgetLoading = ref(false)
const budgetList = ref([])

// ---- 共享提交标志 ----
const submitting = ref(false)

// ====================== 计算属性 ======================

const budgetSummary = computed(() => {
  const list = budgetList.value
  if (list.length === 0) {
    return { totalPlanned: 0, totalActual: 0, totalDifference: 0 }
  }
  const totalPlanned = list.reduce((sum, b) => sum + (Number(b.plannedAmount) || 0), 0)
  const totalActual = list.reduce((sum, b) => sum + (Number(b.actualAmount) || 0), 0)
  return {
    totalPlanned: totalPlanned.toFixed(2),
    totalActual: totalActual.toFixed(2),
    totalDifference: (totalPlanned - totalActual).toFixed(2)
  }
})

// ====================== 辅助方法 ======================

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// ====================== 工时登记对话框 ======================

const workHourDialogVisible = ref(false)
const workHourFormRef = ref(null)
const workHourForm = reactive({
  projectId: null,
  userId: null,
  taskId: null,
  workDate: '',
  workHours: 1,
  description: ''
})
const workHourRules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  taskId: [{ required: true, message: '请选择任务', trigger: 'change' }],
  workDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  workHours: [{ required: true, message: '请输入工时', trigger: 'blur' }]
}

const openLogDialog = () => {
  workHourForm.projectId = selectedProjectId.value
  workHourForm.userId = null
  workHourForm.taskId = null
  workHourForm.workDate = ''
  workHourForm.workHours = 1
  workHourForm.description = ''
  fetchTasksForProject(selectedProjectId.value)
  workHourDialogVisible.value = true
}

const handleLogWorkHour = async () => {
  const valid = await workHourFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await logWorkHour({ ...workHourForm })
    ElMessage.success('工时登记成功')
    workHourDialogVisible.value = false
    fetchWorkHours()
    fetchMonthlyReport()
    fetchMemberLoad()
  } catch (err) {
    ElMessage.error(err.message || '登记工时失败')
  } finally {
    submitting.value = false
  }
}

// ====================== 预算对话框 ======================

const budgetDialogVisible = ref(false)
const budgetIsEdit = ref(false)
const budgetEditId = ref(null)
const budgetFormRef = ref(null)
const budgetUploadRef = ref(null)
const budgetUploading = ref(false)
const pendingBudgetFile = ref(null)
const budgetFileList = ref([])
const budgetForm = reactive({
  budgetType: '',
  plannedAmount: 0,
  actualAmount: 0,
  description: '',
  approvalFileId: null,
  approvalFileName: ''
})
const budgetRules = {
  budgetType: [{ required: true, message: '请选择预算类型', trigger: 'change' }],
  plannedAmount: [{ required: true, message: '请输入计划金额', trigger: 'blur' }]
}

const handleBudgetFileChange = async (file) => {
  budgetUploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file.raw)
    fd.append('description', '预算审批文件')
    const res = await uploadSharedFile(fd)
    if (res.data && res.data.id) {
      if (budgetForm.approvalFileId) {
        try { await deleteFile(budgetForm.approvalFileId) } catch {}
      }
      budgetForm.approvalFileId = res.data.id
      budgetForm.approvalFileName = res.data.originalName
      pendingBudgetFile.value = null
      budgetFileList.value = [{ name: file.name }]
      ElMessage.success('文件已上传')
    }
  } catch (err) {
    ElMessage.error('文件上传失败')
    budgetFileList.value = []
  } finally {
    budgetUploading.value = false
  }
}

const handleBudgetFileExceed = () => {
  ElMessage.warning('只能上传一个文件，请先移除当前文件')
}

const handleBudgetFileRemove = async () => {
  if (budgetForm.approvalFileId) {
    try { await deleteFile(budgetForm.approvalFileId) } catch {}
  }
  budgetForm.approvalFileId = null
  budgetForm.approvalFileName = ''
  pendingBudgetFile.value = null
  budgetFileList.value = []
}

const downloadBudgetFile = (row) => {
  if (!row.approvalFileId) return
  const token = localStorage.getItem('token')
  const url = getDownloadUrl(row.approvalFileId)
  fetch(url, { headers: { Authorization: `Bearer ${token}` } })
    .then(res => res.blob())
    .then(blob => {
      const blobUrl = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = blobUrl
      a.download = row.approvalFileName || '审批文件'
      a.click()
      URL.revokeObjectURL(blobUrl)
    })
    .catch(() => ElMessage.error('下载失败'))
}

const resetBudgetDialog = () => {
  pendingBudgetFile.value = null
  budgetFileList.value = []
  budgetUploadRef.value?.clearFiles()
}

const openBudgetDialog = (isEdit, row) => {
  budgetIsEdit.value = isEdit
  pendingBudgetFile.value = null
  budgetFileList.value = []
  budgetUploadRef.value?.clearFiles()
  if (isEdit && row) {
    budgetEditId.value = row.id
    budgetForm.budgetType = row.budgetType
    budgetForm.plannedAmount = row.plannedAmount
    budgetForm.actualAmount = row.actualAmount || 0
    budgetForm.description = row.description || ''
    budgetForm.approvalFileId = row.approvalFileId || null
    budgetForm.approvalFileName = row.approvalFileName || ''
    if (row.approvalFileName) {
      budgetFileList.value = [{ name: row.approvalFileName }]
    }
  } else {
    budgetEditId.value = null
    budgetForm.budgetType = ''
    budgetForm.plannedAmount = 0
    budgetForm.actualAmount = 0
    budgetForm.description = ''
    budgetForm.approvalFileId = null
    budgetForm.approvalFileName = ''
  }
  budgetDialogVisible.value = true
}

const handleBudgetSubmit = async () => {
  const valid = await budgetFormRef.value.validate().catch(() => false)
  if (!valid) return

  if (!budgetForm.approvalFileId) {
    ElMessage.warning('请上传审批文件')
    return
  }

  submitting.value = true
  try {
    const payload = {
      budgetType: budgetForm.budgetType,
      plannedAmount: budgetForm.plannedAmount,
      actualAmount: budgetForm.actualAmount,
      description: budgetForm.description,
      approvalFileId: budgetForm.approvalFileId
    }
    if (budgetIsEdit.value) {
      await updateBudget(budgetEditId.value, payload)
      ElMessage.success('预算更新成功')
    } else {
      await setBudget({ ...payload, projectId: selectedProjectId.value })
      ElMessage.success('预算设置成功')
    }
    budgetDialogVisible.value = false
    fetchBudgets()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// ====================== 数据获取 ======================

const fetchProjects = async () => {
  try {
    const res = await getProjects({ pageSize: 200 })
    projects.value = res.data.records || res.data.rows || res.data.list || []
  } catch (err) {
    // 静默失败
  }
}

const fetchUsers = async (projectId) => {
  if (!projectId) {
    users.value = []
    return
  }
  try {
    const res = await getProjectMemberUsers(projectId)
    users.value = res.data || []
  } catch (err) {
    users.value = []
  }
}

const fetchTasksForProject = async (projectId) => {
  if (!projectId) {
    tasks.value = []
    return
  }
  try {
    const res = await getProjectTasks(projectId)
    tasks.value = res.data || []
  } catch (err) {
    tasks.value = []
  }
}

const fetchWorkHours = async () => {
  if (!selectedProjectId.value) {
    workHourList.value = []
    return
  }
  workHourLoading.value = true
  try {
    const res = await getWorkHours({ projectId: selectedProjectId.value })
    workHourList.value = res.data || []
  } catch (err) {
    ElMessage.error(err.message || '获取工时数据失败')
    workHourList.value = []
  } finally {
    workHourLoading.value = false
  }
}

const fetchMonthlyReport = async () => {
  if (!selectedProjectId.value) {
    monthlyReportList.value = []
    return
  }
  monthlyLoading.value = true
  try {
    const res = await getMonthlyReport({ projectId: selectedProjectId.value })
    monthlyReportList.value = res.data || []
  } catch (err) {
    monthlyReportList.value = []
  } finally {
    monthlyLoading.value = false
  }
}

const fetchMemberLoad = async () => {
  if (!selectedProjectId.value) {
    memberLoadList.value = []
    return
  }
  memberLoadLoading.value = true
  try {
    const res = await getMemberLoad(selectedProjectId.value)
    memberLoadList.value = res.data || []
  } catch (err) {
    memberLoadList.value = []
  } finally {
    memberLoadLoading.value = false
  }
}

const fetchBudgets = async () => {
  if (!selectedProjectId.value) {
    budgetList.value = []
    return
  }
  budgetLoading.value = true
  try {
    const res = await getBudgets(selectedProjectId.value)
    budgetList.value = res.data || []
  } catch (err) {
    ElMessage.error(err.message || '获取预算数据失败')
    budgetList.value = []
  } finally {
    budgetLoading.value = false
  }
}

const fetchAllTabData = () => {
  fetchWorkHours()
  fetchMonthlyReport()
  fetchMemberLoad()
  fetchBudgets()
}

// ====================== 监听器 ======================

watch(selectedProjectId, (newVal) => {
  if (newVal) {
    fetchAllTabData()
    fetchUsers(newVal)
  } else {
    workHourList.value = []
    monthlyReportList.value = []
    memberLoadList.value = []
    budgetList.value = []
    users.value = []
  }
})

// ====================== 生命周期 ======================

onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.resource-list {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.project-selector-card {
  margin-bottom: 16px;
}

/* ---- 区域头部 ---- */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

/* ---- 子区域卡片 ---- */
.subsection-card {
  margin-bottom: 0;
}

/* ---- 预算汇总 ---- */
.budget-summary {
  margin-bottom: 20px;
}

.budget-summary-card {
  text-align: center;
  border-radius: 8px;
}

.budget-summary-card .summary-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-bottom: 4px;
}

.budget-summary-card .summary-value {
  font-size: 24px;
  font-weight: 700;
}

.text-success {
  color: var(--el-color-success);
}

.text-danger {
  color: var(--el-color-danger);
}

/* ---- 成员负载 ---- */
.member-load-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.member-load-item {
  padding: 0 4px;
}

.member-load-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.member-name {
  font-weight: 500;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.member-hours {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

/* ---- 审批文件上传 ---- */
.approval-upload {
  width: 100%;
}

.current-file {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 13px;
  color: #606266;
  padding: 6px 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.file-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #409eff;
  text-decoration: none;
  font-size: 13px;
}

.file-link:hover {
  color: #66b1ff;
}

.text-muted {
  color: #c0c4cc;
}

/* ---- 选项卡 ---- */
.el-tabs--border-card {
  box-shadow: none;
  border: 1px solid var(--el-color-border-light);
}
</style>
