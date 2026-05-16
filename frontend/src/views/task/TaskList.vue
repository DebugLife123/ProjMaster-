<template>
  <div class="task-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>任务管理</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>创建任务
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline label-width="auto">
        <el-form-item label="项目">
          <el-select
            v-model="searchForm.projectId"
            placeholder="选择项目"
            clearable
            style="width: 180px"
            @change="handleSearch"
          >
            <el-option
              v-for="p in projectOptions"
              :key="p.id"
              :label="p.projectName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="选择状态"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option label="待办" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已关闭" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select
            v-model="searchForm.assigneeId"
            placeholder="选择负责人"
            clearable
            filterable
            style="width: 180px"
            @change="handleSearch"
          >
            <el-option
              v-for="u in userOptions"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="任务名称/编码"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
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
        :data="tableData"
        v-loading="loading"
        stripe
        border
        empty-text="暂无任务数据"
      >
        <el-table-column prop="taskCode" label="任务编码" width="140" />
        <el-table-column prop="taskName" label="任务名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目" width="140" show-overflow-tooltip />
        <el-table-column prop="assigneeName" label="负责人" width="120" />
        <el-table-column prop="priority" label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="priorityType(row.priority)" size="small" effect="dark">
              {{ priorityLabel(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="160" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.progress ?? 0"
              :status="row.progress >= 100 ? 'success' : undefined"
              :stroke-width="16"
              :text-inside="true"
            />
          </template>
        </el-table-column>
        <el-table-column prop="planEndDate" label="截止日期" width="120" align="center" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openViewDialog(row)">
              查看
            </el-button>
            <el-button type="warning" size="small" link @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确认删除该任务吗？"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" size="small" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="!loading && tableData.length === 0" description="暂无任务数据" />

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="任务详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-descriptions v-if="currentTask" :column="2" border>
        <el-descriptions-item label="任务编码" :span="1">{{ currentTask.taskCode }}</el-descriptions-item>
        <el-descriptions-item label="任务名称" :span="1">{{ currentTask.taskName }}</el-descriptions-item>
        <el-descriptions-item label="项目" :span="1">{{ currentTask.projectName }}</el-descriptions-item>
        <el-descriptions-item label="负责人" :span="1">{{ currentTask.assigneeName }}</el-descriptions-item>
        <el-descriptions-item label="类型" :span="1">
          <el-tag size="small">{{ typeLabel(currentTask.type) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="优先级" :span="1">
          <el-tag :type="priorityType(currentTask.priority)" size="small" effect="dark">
            {{ priorityLabel(currentTask.priority) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态" :span="1">
          <el-tag :type="statusType(currentTask.status)" size="small">
            {{ statusLabel(currentTask.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="进度" :span="1">
          <el-progress
            :percentage="currentTask.progress ?? 0"
            :stroke-width="14"
            style="width: 160px"
          />
        </el-descriptions-item>
        <el-descriptions-item label="计划开始" :span="1">{{ currentTask.planStartDate }}</el-descriptions-item>
        <el-descriptions-item label="计划结束" :span="1">{{ currentTask.planEndDate }}</el-descriptions-item>
        <el-descriptions-item label="预估工时" :span="1">{{ currentTask.estimatedHours ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ currentTask.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEditing ? '编辑任务' : '创建任务'"
      width="650px"
      :close-on-click-modal="false"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="top"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="项目" prop="projectId">
              <el-select
                v-model="formData.projectId"
                placeholder="选择项目"
                filterable
                style="width: 100%"
                :disabled="isEditing"
              >
                <el-option
                  v-for="p in projectOptions"
                  :key="p.id"
                  :label="p.projectName"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务名称" prop="taskName">
              <el-input v-model="formData.taskName" placeholder="请输入任务名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务编码" prop="taskCode">
              <el-input v-model="formData.taskCode" placeholder="自动生成或手动输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="formData.type" placeholder="选择类型" style="width: 100%">
                <el-option label="任务" value="task" />
                <el-option label="缺陷" value="bug" />
                <el-option label="优化" value="improvement" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="formData.priority" placeholder="选择优先级" style="width: 100%">
                <el-option label="P0 - 严重" value="P0" />
                <el-option label="P1 - 高" value="P1" />
                <el-option label="P2 - 中" value="P2" />
                <el-option label="P3 - 低" value="P3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="assigneeId">
              <el-select
                v-model="formData.assigneeId"
                placeholder="请先选择项目"
                filterable
                style="width: 100%"
                :disabled="!formData.projectId"
              >
                <el-option
                  v-for="u in userOptions"
                  :key="u.id"
                  :label="u.realName || u.username"
                  :value="u.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="计划开始日期" prop="planStartDate">
              <el-date-picker
                v-model="formData.planStartDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="计划结束日期" prop="planEndDate">
              <el-date-picker
                v-model="formData.planEndDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预估工时" prop="estimatedHours">
              <el-input-number
                v-model="formData.estimatedHours"
                :min="0"
                :precision="1"
                :step="0.5"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入任务描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getTasks, getTask, createTask, updateTask, deleteTask } from '@/api/task'
import { getProjects, getProjectMemberUsers } from '@/api/project'
import { getAllUsersSimple } from '@/api/user'

// ---------- 搜索 ----------
const searchForm = reactive({
  projectId: null,
  status: null,
  assigneeId: null,
  keyword: ''
})

const projectOptions = ref([])
const userOptions = ref([])

// ---------- 表格 ----------
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (searchForm.projectId) params.projectId = searchForm.projectId
    if (searchForm.status !== null && searchForm.status !== '') params.status = searchForm.status
    if (searchForm.assigneeId) params.assigneeId = searchForm.assigneeId
    if (searchForm.keyword) params.keyword = searchForm.keyword

    const res = await getTasks(params)
    const data = res.data
    if (data) {
      tableData.value = data.records ?? []
      total.value = data.total ?? 0
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (e) {
    ElMessage.error('获取任务列表失败')
    tableData.value = []
    total.value = 0
  }
  loading.value = false
}

const handleSearch = () => {
  currentPage.value = 1
  fetchData()
}

const handleReset = () => {
  searchForm.projectId = null
  searchForm.status = null
  searchForm.assigneeId = null
  searchForm.keyword = ''
  currentPage.value = 1
  fetchData()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchData()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchData()
}

// ---------- 显示辅助方法 ----------
const priorityType = (p) => {
  switch (String(p)) {
    case 'P0': return 'danger'
    case 'P1': return 'warning'
    case 'P2': return 'primary'
    case 'P3': return 'info'
    default: return 'info'
  }
}

const priorityLabel = (p) => {
  const map = { P0: '紧急', P1: '高', P2: '中', P3: '低' }
  return map[p] || '中'
}

const statusType = (s) => {
  switch (s) {
    case 0: return 'info'
    case 1: return 'primary'
    case 2: return 'success'
    case 3: return 'info'
    case 4: return 'info'
    default: return 'info'
  }
}

const statusLabel = (s) => {
  switch (s) {
    case 0: return '待办'
    case 1: return '进行中'
    case 2: return '已完成'
    case 3: return '已关闭'
    case 4: return '已取消'
    default: return '未知'
  }
}

const typeLabel = (t) => {
  const map = { task: '任务', bug: '缺陷', improvement: '优化' }
  return map[t] || t || '-'
}

// ---------- 查看对话框 ----------
const viewDialogVisible = ref(false)
const currentTask = ref(null)

const openViewDialog = async (row) => {
  try {
    const res = await getTask(row.id)
    currentTask.value = res.data ?? row
  } catch {
    currentTask.value = row
  }
  viewDialogVisible.value = true
}

// ---------- 创建/编辑对话框 ----------
const formDialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)

const formData = reactive({
  projectId: null,
  taskName: '',
  taskCode: '',
  type: 'task',
  priority: 'P2',
  description: '',
  assigneeId: null,
  planStartDate: '',
  planEndDate: '',
  estimatedHours: null
})

const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  taskCode: [{ max: 50, message: '最多50个字符', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  assigneeId: [{ required: true, message: '请选择负责人', trigger: 'change' }],
  planStartDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  planEndDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const resetForm = () => {
  if (formRef.value) formRef.value.resetFields()
  formData.projectId = null
  formData.taskName = ''
  formData.taskCode = ''
  formData.type = 'task'
  formData.priority = 'P2'
  formData.description = ''
  formData.assigneeId = null
  formData.planStartDate = ''
  formData.planEndDate = ''
  formData.estimatedHours = null
  editingId.value = null
  isEditing.value = false
}

const openCreateDialog = () => {
  resetForm()
  formDialogVisible.value = true
}

const openEditDialog = async (row) => {
  resetForm()
  isEditing.value = true
  editingId.value = row.id
  // 用当前数据预填充
  formData.projectId = row.projectId
  formData.taskName = row.taskName
  formData.taskCode = row.taskCode
  formData.type = row.type || 'task'
  formData.priority = row.priority ?? 'P2'
  formData.description = row.description || ''
  formData.assigneeId = row.assigneeId
  formData.planStartDate = row.planStartDate || ''
  formData.planEndDate = row.planEndDate || ''
  formData.estimatedHours = row.estimatedHours ?? null
  formDialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEditing.value) {
      await updateTask(editingId.value, { ...formData })
      ElMessage.success('任务更新成功')
    } else {
      await createTask({ ...formData })
      ElMessage.success('任务创建成功')
    }
    formDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error(isEditing.value ? '更新任务失败' : '创建任务失败')
  }
  submitLoading.value = false
}

// ---------- 删除 ----------
const handleDelete = async (row) => {
  try {
    await deleteTask(row.id)
    ElMessage.success('任务删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除任务失败')
  }
}

// ---------- 项目范围成员 ----------
const fetchProjectMembers = async (projectId) => {
  if (!projectId) {
    userOptions.value = []
    return
  }
  try {
    const res = await getProjectMemberUsers(projectId)
    userOptions.value = res.data ?? []
  } catch {
    userOptions.value = []
  }
}

watch(() => formData.projectId, (newVal) => {
  formData.assigneeId = null
  fetchProjectMembers(newVal)
})

// ---------- 初始化 ----------
const loadOptions = async () => {
  try {
    const projRes = await getProjects({ page: 1, pageSize: 999 })
    projectOptions.value = projRes.data?.records ?? []
  } catch {
    // 静默失败
  }
  // 搜索栏负责人下拉框加载全部用户
  try {
    const userRes = await getAllUsersSimple()
    userOptions.value = userRes.data ?? []
  } catch {
    // 静默失败
  }
}

// 当搜索栏选择项目后，负责人下拉框同步为该项目成员
watch(() => searchForm.projectId, async (newVal) => {
  if (!newVal) {
    // 清空项目时重新加载全部用户
    try {
      const userRes = await getAllUsersSimple()
      userOptions.value = userRes.data ?? []
    } catch { userOptions.value = [] }
    searchForm.assigneeId = null
    return
  }
  await fetchProjectMembers(newVal)
  searchForm.assigneeId = null
})

onMounted(() => {
  loadOptions()
  fetchData()
})
</script>

<style scoped>
.task-list {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.table-card {
  border-radius: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding: 8px 0;
}

.el-empty {
  margin: 40px 0;
}

.el-descriptions {
  margin-top: 8px;
}
</style>
