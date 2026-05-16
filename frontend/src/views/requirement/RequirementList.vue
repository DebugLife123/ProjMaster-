<template>
  <div class="requirement-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>需求管理</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>创建需求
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
            <el-option label="待评审" :value="0" />
            <el-option label="已评审" :value="1" />
            <el-option label="开发中" :value="2" />
            <el-option label="测试中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已关闭" :value="5" />
            <el-option label="已拒绝" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select
            v-model="searchForm.priority"
            placeholder="选择优先级"
            clearable
            style="width: 150px"
            @change="handleSearch"
          >
            <el-option label="P0 - 严重" value="P0" />
            <el-option label="P1 - 高" value="P1" />
            <el-option label="P2 - 中" value="P2" />
            <el-option label="P3 - 低" value="P3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="标题/编码"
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
        empty-text="暂无需求数据"
      >
        <el-table-column prop="reqCode" label="需求编码" width="130" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目" width="140" show-overflow-tooltip />
        <el-table-column prop="category" label="类别" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="categoryType(row.category)">
              {{ categoryLabel(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="priorityType(row.priority)" size="small" effect="dark">
              {{ priorityLabel(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="proposerName" label="提出人" width="110" />
        <el-table-column prop="version" label="版本" width="90" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="110" align="center" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openViewDialog(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              link
              @click="openReviewDialog(row)"
            >
              评审
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="primary"
              size="small"
              link
              @click="handleSubmitReview(row)"
            >
              提交
            </el-button>
            <el-button type="warning" size="small" link @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确认删除该需求吗？"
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
      <el-empty v-if="!loading && tableData.length === 0" description="暂无需求数据" />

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
      title="需求详情"
      width="750px"
      :close-on-click-modal="false"
    >
      <el-tabs v-if="currentReq" type="border-card">
        <el-tab-pane label="详情">
          <el-descriptions :column="2" border style="margin-top: 8px;">
            <el-descriptions-item label="需求编码" :span="1">{{ currentReq.reqCode }}</el-descriptions-item>
            <el-descriptions-item label="标题" :span="1">{{ currentReq.title }}</el-descriptions-item>
            <el-descriptions-item label="项目" :span="1">{{ currentReq.projectName }}</el-descriptions-item>
            <el-descriptions-item label="类别" :span="1">
              <el-tag size="small" :type="categoryType(currentReq.category)">{{ categoryLabel(currentReq.category) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="优先级" :span="1">
              <el-tag :type="priorityType(currentReq.priority)" size="small" effect="dark">
                {{ priorityLabel(currentReq.priority) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态" :span="1">
              <el-tag :type="statusType(currentReq.status)" size="small">
                {{ statusLabel(currentReq.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="提出人" :span="1">{{ currentReq.proposerName }}</el-descriptions-item>
            <el-descriptions-item label="负责人" :span="1">{{ currentReq.assigneeName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="版本" :span="1">{{ currentReq.version }}</el-descriptions-item>
            <el-descriptions-item label="来源" :span="1">{{ currentReq.source || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="1">{{ currentReq.createTime }}</el-descriptions-item>
            <el-descriptions-item label="更新时间" :span="1">{{ currentReq.updateTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">
              {{ currentReq.description || '暂无描述' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="currentReq.reviewComment" label="评审意见" :span="2">
              {{ currentReq.reviewComment }}
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="变更记录">
          <div v-if="changeHistory.length === 0" style="text-align: center; padding: 40px 0; color: #909399;">
            暂无变更记录
          </div>
          <el-timeline v-else>
            <el-timeline-item
              v-for="(item, index) in changeHistory"
              :key="index"
              :timestamp="item.createTime || item.changedAt"
              placement="top"
            >
              <el-card shadow="hover">
                <p><strong>{{ item.operatorName || item.operator }}</strong> 修改了
                  <el-tag size="small" type="warning">{{ item.field }}</el-tag>
                  从 <code>{{ item.oldValue }}</code> 为 <code>{{ item.newValue }}</code>
                </p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 评审对话框 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="评审需求"
      width="500px"
      :close-on-click-modal="false"
      @close="resetReviewForm"
    >
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="statusType(reviewingReq?.status)" size="small">
            {{ statusLabel(reviewingReq?.status) }}
          </el-tag>
          <el-icon style="margin: 0 12px;"><Right /></el-icon>
          <el-tag :type="reviewingReq?.status === 0 ? 'success' : 'info'" size="small">
            {{ reviewingReq?.status === 0 ? '已评审' : '待评审' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="评审结果" prop="result">
          <el-select v-model="reviewForm.result" placeholder="选择结果" style="width: 100%">
            <el-option label="通过" :value="1" />
            <el-option label="拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="评审意见" prop="comment">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入评审意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewLoading" @click="handleReview">提交</el-button>
      </template>
    </el-dialog>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEditing ? '编辑需求' : '创建需求'"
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
            <el-form-item label="标题" prop="title">
              <el-input v-model="formData.title" placeholder="请输入需求标题" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="类别" prop="category">
              <el-select v-model="formData.category" placeholder="选择类别" style="width: 100%">
                <el-option label="功能性" value="functional" />
                <el-option label="非功能性" value="non-functional" />
                <el-option label="优化" value="optimization" />
              </el-select>
            </el-form-item>
          </el-col>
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
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="版本" prop="version">
              <el-input v-model="formData.version" placeholder="例如 v1.0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="来源" prop="source">
              <el-input v-model="formData.source" placeholder="例如 客户, 内部" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="提出人" prop="assigneeId">
          <el-select
            v-model="formData.assigneeId"
            placeholder="选择提出人"
            filterable
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="u in userOptions"
              :key="u.id"
              :label="u.realName || u.username"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入需求描述"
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
import { Plus, Right } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getRequirements,
  getRequirement,
  createRequirement,
  updateRequirement,
  deleteRequirement,
  reviewRequirement,
  getRequirementChanges
} from '@/api/requirement'
import { getProjects, getProjectMemberUsers } from '@/api/project'

// ---------- 搜索 ----------
const searchForm = reactive({
  projectId: null,
  status: null,
  priority: null,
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
    if (searchForm.priority) params.priority = searchForm.priority
    if (searchForm.keyword) params.keyword = searchForm.keyword

    const res = await getRequirements(params)
    const data = res.data
    if (data) {
      tableData.value = data.records ?? []
      total.value = data.total ?? 0
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (e) {
    ElMessage.error('获取需求列表失败')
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
  searchForm.priority = null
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
const categoryType = (cat) => {
  switch (cat) {
    case 'functional': return 'primary'
    case 'non-functional': return 'warning'
    case 'optimization': return 'success'
    default: return 'info'
  }
}

const categoryLabel = (cat) => {
  switch (cat) {
    case 'functional': return '功能性'
    case 'non-functional': return '非功能性'
    case 'optimization': return '优化'
    default: return cat || '-'
  }
}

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
    case 1: return 'success'
    case 2: return 'primary'
    case 3: return 'warning'
    case 4: return 'success'
    case 5: return 'info'
    case 6: return 'danger'
    default: return 'info'
  }
}

const statusLabel = (s) => {
  switch (s) {
    case 0: return '待评审'
    case 1: return '已评审'
    case 2: return '开发中'
    case 3: return '测试中'
    case 4: return '已完成'
    case 5: return '已关闭'
    case 6: return '已拒绝'
    default: return '未知'
  }
}

// ---------- 查看对话框 ----------
const viewDialogVisible = ref(false)
const currentReq = ref(null)
const changeHistory = ref([])

const openViewDialog = async (row) => {
  try {
    const res = await getRequirement(row.id)
    currentReq.value = res.data ?? row
  } catch {
    currentReq.value = row
  }
  // 获取变更记录
  try {
    const res = await getRequirementChanges(row.id)
    changeHistory.value = res.data ?? []
  } catch {
    changeHistory.value = []
  }
  viewDialogVisible.value = true
}

// ---------- 评审对话框 ----------
const reviewDialogVisible = ref(false)
const reviewingReq = ref(null)
const reviewFormRef = ref(null)
const reviewLoading = ref(false)

const reviewForm = reactive({
  result: 1,
  comment: ''
})

const reviewRules = {
  result: [{ required: true, message: '请选择评审结果', trigger: 'change' }]
}

const resetReviewForm = () => {
  if (reviewFormRef.value) reviewFormRef.value.resetFields()
  reviewForm.result = 1
  reviewForm.comment = ''
  reviewingReq.value = null
}

const openReviewDialog = (row) => {
  reviewingReq.value = row
  reviewForm.comment = ''
  reviewForm.result = 1
  reviewDialogVisible.value = true
}

const handleSubmitReview = async (row) => {
  try {
    await reviewRequirement(row.id, 1, '')
    ElMessage.success('需求已提交开发')
    fetchData()
  } catch (e) {
    ElMessage.error('提交失败')
  }
}

const handleReview = async () => {
  const valid = await reviewFormRef.value.validate().catch(() => false)
  if (!valid) return

  reviewLoading.value = true
  try {
    await reviewRequirement(reviewingReq.value.id, reviewForm.result, reviewForm.comment)
    ElMessage.success('评审提交成功')
    reviewDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error('评审提交失败')
  }
  reviewLoading.value = false
}

// ---------- 创建/编辑对话框 ----------
const formDialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)

const formData = reactive({
  projectId: null,
  title: '',
  description: '',
  category: 'functional',
  priority: 'P2',
  version: '',
  source: '',
  assigneeId: null
})

const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  version: [{ required: true, message: '请输入版本号', trigger: 'blur' }]
}

const resetForm = () => {
  if (formRef.value) formRef.value.resetFields()
  formData.projectId = null
  formData.title = ''
  formData.description = ''
  formData.category = 'functional'
  formData.priority = 'P2'
  formData.version = ''
  formData.source = ''
  formData.assigneeId = null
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
  // 先尝试获取完整详情
  try {
    const res = await getRequirement(row.id)
    const detail = res.data ?? row
    formData.projectId = detail.projectId
    formData.title = detail.title
    formData.description = detail.description || ''
    formData.category = detail.category || 'functional'
    formData.priority = detail.priority ?? 'P2'
    formData.version = detail.version || ''
    formData.source = detail.source || ''
    formData.assigneeId = detail.assigneeId ?? null
  } catch {
    // 回退到行数据
    formData.projectId = row.projectId
    formData.title = row.title
    formData.description = row.description || ''
    formData.category = row.category || 'functional'
    formData.priority = row.priority ?? 'P2'
    formData.version = row.version || ''
    formData.source = row.source || ''
    formData.assigneeId = row.assigneeId ?? null
  }
  formDialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEditing.value) {
      await updateRequirement(editingId.value, { ...formData })
      ElMessage.success('需求更新成功')
    } else {
      await createRequirement({ ...formData, proposerId: formData.assigneeId })
      ElMessage.success('需求创建成功')
    }
    formDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error(isEditing.value ? '更新需求失败' : '创建需求失败')
  }
  submitLoading.value = false
}

// ---------- 删除 ----------
const handleDelete = async (row) => {
  try {
    await deleteRequirement(row.id)
    ElMessage.success('需求删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除需求失败')
  }
}

// ---------- 查询数据 ----------
const fetchProjects = async () => {
  try {
    const res = await getProjects({ pageSize: 200 })
    projectOptions.value = res.data?.records ?? res.data ?? []
  } catch {
    projectOptions.value = []
  }
}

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

// 监听项目变更以更新成员下拉列表
watch(() => formData.projectId, (newVal) => {
  formData.assigneeId = null
  fetchProjectMembers(newVal)
})

// ---------- 初始化 ----------
onMounted(() => {
  fetchProjects()
  fetchData()
})
</script>

<style scoped>
.requirement-list {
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

.search-card {
  margin-bottom: 16px;
}

.table-card {
  margin-bottom: 16px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
