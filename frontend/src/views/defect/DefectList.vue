<template>
  <div class="defect-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>缺陷管理</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        提交缺陷
      </el-button>
    </div>

    <!-- 严重程度统计 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card stat-critical">
          <div class="stat-label">严重</div>
          <div class="stat-value">{{ stats.critical }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card stat-major">
          <div class="stat-label">主要</div>
          <div class="stat-value">{{ stats.major }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card stat-minor">
          <div class="stat-label">次要</div>
          <div class="stat-value">{{ stats.minor }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card stat-total">
          <div class="stat-label">总计</div>
          <div class="stat-value">{{ stats.total }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline label-width="auto">
        <el-form-item label="项目">
          <el-select
            v-model="searchForm.projectId"
            placeholder="全部项目"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="p in projects"
              :key="p.id"
              :label="p.projectName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 140px"
          >
            <el-option label="待处理" :value="0" />
            <el-option label="修复中" :value="1" />
            <el-option label="验证中" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="严重程度">
          <el-select
            v-model="searchForm.severity"
            placeholder="全部严重程度"
            clearable
            style="width: 140px"
          >
            <el-option label="严重" value="critical" />
            <el-option label="主要" value="major" />
            <el-option label="次要" value="minor" />
            <el-option label="轻微" value="trivial" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select
            v-model="searchForm.assigneeId"
            placeholder="全部负责人"
            clearable
            filterable
            style="width: 160px"
          >
            <el-option
              v-for="u in users"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="按标题或编码搜索"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="defectList"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="defectCode" label="缺陷编码" width="130" sortable />
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目" width="130" show-overflow-tooltip />
        <el-table-column prop="severity" label="严重程度" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="severityTagType(row.severity)" effect="dark" size="small">
              {{ severityLabel(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="light" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag type="info" effect="plain" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="110" />
        <el-table-column prop="submitterName" label="提交人" width="110" />
        <el-table-column prop="foundVersion" label="版本" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="100">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDetailDialog(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status !== 3"
              type="success"
              link
              size="small"
              @click="openStatusChangeDialog(row)"
            >
              状态变更
            </el-button>
            <el-button type="warning" link size="small" @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确认删除该缺陷吗？"
              confirm-button-text="删除"
              confirm-button-type="danger"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && defectList.length === 0" description="暂无缺陷数据" />

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchDefects"
          @current-change="fetchDefects"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑缺陷' : '提交缺陷'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="项目" prop="projectId">
          <el-select
            v-model="form.projectId"
            placeholder="选择项目"
            style="width: 100%"
            :disabled="isEdit"
          >
            <el-option
              v-for="p in projects"
              :key="p.id"
              :label="p.projectName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="form.severity" placeholder="选择严重程度" style="width: 100%">
            <el-option label="严重" value="critical" />
            <el-option label="主要" value="major" />
            <el-option label="次要" value="minor" />
            <el-option label="轻微" value="trivial" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
            <el-option label="功能" value="功能" />
            <el-option label="界面" value="界面" />
            <el-option label="性能" value="性能" />
            <el-option label="安全" value="安全" />
            <el-option label="兼容性" value="兼容性" />
          </el-select>
        </el-form-item>
        <el-form-item label="发现版本" prop="foundVersion">
          <el-input v-model="form.foundVersion" placeholder="例如 v1.0.0" />
        </el-form-item>
        <el-form-item label="模块" prop="happenModule">
          <el-input v-model="form.happenModule" placeholder="请输入模块名称" />
        </el-form-item>
        <el-form-item label="负责人" prop="assigneeId">
          <el-select
            v-model="form.assigneeId"
            placeholder="请先选择项目"
            style="width: 100%"
            filterable
            clearable
            :disabled="!form.projectId"
          >
            <el-option
              v-for="u in users"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '保存' : '提交' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="缺陷详情"
      width="650px"
    >
      <template v-if="currentDefect">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="缺陷编码" :span="2">
            {{ currentDefect.defectCode }}
          </el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">
            {{ currentDefect.title }}
          </el-descriptions-item>
          <el-descriptions-item label="项目">
            {{ currentDefect.projectName }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(currentDefect.status)" size="small">
              {{ statusLabel(currentDefect.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="严重程度">
            <el-tag :type="severityTagType(currentDefect.severity)" size="small">
              {{ severityLabel(currentDefect.severity) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="类型">
            {{ currentDefect.type }}
          </el-descriptions-item>
          <el-descriptions-item label="发现版本">
            {{ currentDefect.foundVersion || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="模块">
            {{ currentDefect.happenModule || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="负责人">
            {{ currentDefect.assigneeName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="提交人">
            {{ currentDefect.submitterName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">
            {{ formatDateTime(currentDefect.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ currentDefect.description || '-' }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentDefect.rootCause"
            label="根本原因"
            :span="2"
          >
            {{ currentDefect.rootCause }}
          </el-descriptions-item>
          <el-descriptions-item
            v-if="currentDefect.solution"
            label="解决方案"
            :span="2"
          >
            {{ currentDefect.solution }}
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>

    <!-- 状态变更对话框 -->
    <el-dialog
      v-model="statusChangeVisible"
      title="状态变更"
      width="450px"
      :close-on-click-modal="false"
    >
      <el-form ref="statusChangeFormRef" :model="statusChangeForm" label-width="110px">
        <el-form-item label="当前状态">
          <el-tag :type="statusTagType(currentDefect?.status)" size="small">
            {{ statusLabel(currentDefect?.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="目标状态" prop="targetStatus">
          <el-select
            v-model="statusChangeForm.targetStatus"
            placeholder="选择目标状态"
            style="width: 100%"
          >
            <el-option
              v-for="opt in allowedNextStatuses"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="statusChangeForm.targetStatus === 3" label="确认关闭">
          <span style="color: var(--el-color-danger)">确认关闭此缺陷？</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusChangeVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleStatusChange">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getDefects, getDefect, createDefect, updateDefect, deleteDefect, updateDefectStatus } from '@/api/defect'
import { getProjects, getProjectMemberUsers } from '@/api/project'

// ---- 表格状态 ----
const loading = ref(false)
const submitting = ref(false)
const defectList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

// ---- 查询数据 ----
const projects = ref([])
const users = ref([])

// ---- 搜索表单 ----
const searchForm = reactive({
  projectId: null,
  status: null,
  severity: null,
  assigneeId: null,
  keyword: ''
})

// ---- 严重程度统计 ----
const stats = computed(() => {
  const list = defectList.value
  return {
    critical: list.filter(d => d.severity === 'critical').length,
    major: list.filter(d => d.severity === 'major').length,
    minor: list.filter(d => d.severity === 'minor').length,
    total: list.length
  }
})

// ---- 创建/编辑对话框 ----
const dialogVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const form = reactive({
  projectId: null,
  title: '',
  description: '',
  severity: '',
  type: '',
  foundVersion: '',
  happenModule: '',
  assigneeId: null
})

const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

// ---- 详情对话框 ----
const detailVisible = ref(false)
const currentDefect = ref(null)

// ---- 状态变更对话框 ----
const statusChangeVisible = ref(false)
const statusChangeFormRef = ref(null)
const statusChangeForm = reactive({
  targetStatus: null
})

const allowedNextStatuses = [
  { value: 0, label: '待处理' },
  { value: 1, label: '修复中' },
  { value: 2, label: '验证中' },
  { value: 3, label: '已关闭' }
]

// ====================== 工具方法 ======================

const severityTagType = (severity) => {
  const map = { critical: 'danger', major: 'warning', minor: 'primary', trivial: 'info' }
  return map[severity] || 'info'
}

const severityLabel = (severity) => {
  const map = { critical: '严重', major: '主要', minor: '次要', trivial: '轻微' }
  return map[severity] || severity
}

const statusTagType = (status) => {
  const map = { 0: 'danger', 1: 'warning', 2: 'primary', 3: 'success' }
  return map[status] || 'info'
}

const statusLabel = (status) => {
  const map = { 0: '待处理', 1: '修复中', 2: '验证中', 3: '已关闭' }
  return map[status] || '未知'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const formatDateTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${formatDate(date)} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

// ====================== 数据获取 ======================

const fetchDefects = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      ...searchForm
    }
    Object.keys(params).forEach(k => {
      if (params[k] === null || params[k] === '' || params[k] === undefined) {
        delete params[k]
      }
    })

    const res = await getDefects(params)
    defectList.value = res.data.records || res.data.rows || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error(err.message || '获取缺陷列表失败')
  } finally {
    loading.value = false
  }
}

const fetchProjects = async () => {
  try {
    const res = await getProjects({ pageSize: 200 })
    projects.value = res.data.records || res.data.rows || res.data.list || []
  } catch (err) {
    // 静默失败 —— 项目是辅助数据
  }
}

const fetchProjectMembers = async (projectId) => {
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

// 监听创建/编辑表单中的项目ID以更新成员下拉列表
watch(() => form.projectId, (newVal) => {
  form.assigneeId = null
  fetchProjectMembers(newVal)
})

// ====================== 搜索 ======================

const handleSearch = () => {
  page.value = 1
  fetchDefects()
}

const handleReset = () => {
  searchForm.projectId = null
  searchForm.status = null
  searchForm.severity = null
  searchForm.assigneeId = null
  searchForm.keyword = ''
  page.value = 1
  fetchDefects()
}

// ====================== 打开对话框 ======================

const openCreateDialog = () => {
  isEdit.value = false
  editingId.value = null
  form.projectId = null
  form.title = ''
  form.description = ''
  form.severity = ''
  form.type = ''
  form.foundVersion = ''
  form.happenModule = ''
  form.assigneeId = null
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  editingId.value = row.id
  form.projectId = row.projectId
  form.title = row.title
  form.description = row.description || ''
  form.severity = row.severity
  form.type = row.type
  form.foundVersion = row.foundVersion || ''
  form.happenModule = row.happenModule || ''
  form.assigneeId = row.assigneeId || null
  dialogVisible.value = true
}

const openDetailDialog = async (row) => {
  try {
    const res = await getDefect(row.id)
    currentDefect.value = { ...row, ...(res.data || {}) }
    detailVisible.value = true
  } catch (err) {
    // 回退到行数据
    currentDefect.value = row
    detailVisible.value = true
  }
}

const openStatusChangeDialog = (row) => {
  currentDefect.value = row
  statusChangeForm.targetStatus = null
  statusChangeVisible.value = true
}

// ====================== 增删改查操作 ======================

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateDefect(editingId.value, { ...form })
      ElMessage.success('缺陷更新成功')
    } else {
      await createDefect({ ...form })
      ElMessage.success('缺陷提交成功')
    }
    dialogVisible.value = false
    fetchDefects()
  } catch (err) {
    ElMessage.error(err.message || `更新/提交缺陷失败`)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await deleteDefect(row.id)
    ElMessage.success('缺陷删除成功')
    if (defectList.value.length <= 1 && page.value > 1) {
      page.value--
    }
    fetchDefects()
  } catch (err) {
    ElMessage.error(err.message || '删除缺陷失败')
  }
}

const handleStatusChange = async () => {
  if (statusChangeForm.targetStatus === null || statusChangeForm.targetStatus === undefined) {
    ElMessage.warning('请选择目标状态')
    return
  }

  submitting.value = true
  try {
    await updateDefectStatus(currentDefect.value.id, { status: statusChangeForm.targetStatus })
    ElMessage.success('状态变更成功')
    statusChangeVisible.value = false
    fetchDefects()
  } catch (err) {
    ElMessage.error(err.message || '状态变更失败')
  } finally {
    submitting.value = false
  }
}

// ====================== 生命周期 ======================

onMounted(() => {
  fetchProjects()
  fetchDefects()
})
</script>

<style scoped>
.defect-list {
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

/* ---- 统计行 ---- */
.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  text-align: center;
  border-radius: 8px;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
}

.stat-critical {
  border-left: 4px solid var(--el-color-danger);
}
.stat-critical .stat-value {
  color: var(--el-color-danger);
}

.stat-major {
  border-left: 4px solid var(--el-color-warning);
}
.stat-major .stat-value {
  color: var(--el-color-warning);
}

.stat-minor {
  border-left: 4px solid var(--el-color-primary);
}
.stat-minor .stat-value {
  color: var(--el-color-primary);
}

.stat-total {
  border-left: 4px solid var(--el-color-info);
}
.stat-total .stat-value {
  color: var(--el-color-info);
}

/* ---- 搜索 ---- */
.search-card {
  margin-bottom: 16px;
}

/* ---- 表格 ---- */
.table-card {
  min-height: 400px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0 0;
}

.el-table {
  cursor: default;
}
</style>
