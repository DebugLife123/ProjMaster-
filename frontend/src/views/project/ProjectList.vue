<template>
  <div class="project-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>项目管理</h2>
      <el-button type="primary" @click="$router.push('/projects/create')">
        <el-icon><Plus /></el-icon>
        创建项目
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline label-width="auto">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="按名称或编码搜索"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            style="width: 140px"
          >
            <el-option label="立项中" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已暂停" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已归档" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.projectType"
            placeholder="全部类型"
            clearable
            style="width: 140px"
          >
            <el-option label="小程序" value="mini_program" />
            <el-option label="App" value="app" />
            <el-option label="网页类" value="web" />
            <el-option label="客户端" value="client" />
          </el-select>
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
        :data="projectList"
        stripe
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column prop="projectCode" label="项目编码" width="140" sortable />
        <el-table-column prop="projectName" label="项目名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="managerName" label="负责人" width="120" />
        <el-table-column prop="projectType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.projectType)" effect="plain" size="small">
              {{ typeLabel(row.projectType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="light" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="工期" width="240" align="center">
          <template #default="{ row }">
            <span v-if="row.startDate && row.endDate">
              {{ formatDate(row.startDate) }} ~ {{ formatDate(row.endDate) }}
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="handleView(row)">
              查看
            </el-button>
            <el-button type="warning" link size="small" @click.stop="handleEdit(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status !== 4"
              type="info"
              link
              size="small"
              @click.stop="handleArchive(row)"
            >
              归档
            </el-button>
            <el-popconfirm
              title="确认删除该项目吗？"
              confirm-button-text="删除"
              confirm-button-type="danger"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small" @click.stop>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="!loading && projectList.length === 0" description="暂无项目数据" />

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchProjects"
          @current-change="fetchProjects"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getProjects, deleteProject, archiveProject } from '@/api/project'

const router = useRouter()

// 搜索表单
const searchForm = reactive({
  keyword: '',
  status: null,
  projectType: ''
})

// 表格数据
const loading = ref(false)
const projectList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

// 状态辅助方法
const statusTagType = (status) => {
  const map = { 0: 'info', 1: 'primary', 2: 'warning', 3: 'success', 4: 'info' }
  return map[status] || 'info'
}

const statusLabel = (status) => {
  const map = { 0: '立项中', 1: '进行中', 2: '已暂停', 3: '已完成', 4: '已归档' }
  return map[status] || '未知'
}
const typeTagType = (t) => ({ mini_program: 'success', app: 'primary', web: 'warning', client: 'info' }[t] || 'info')
const typeLabel = (t) => ({ mini_program: '小程序', app: 'App', web: '网页类', client: '客户端' }[t] || t || '-')

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 获取项目
const fetchProjects = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      ...searchForm
    }
    if (!params.keyword) delete params.keyword
    if (params.status === '' || params.status === null) delete params.status
    if (!params.projectType) delete params.projectType

    const res = await getProjects(params)
    projectList.value = res.data.records || res.data.rows || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error(err.message || '获取项目列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索/重置
const handleSearch = () => {
  page.value = 1
  fetchProjects()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.status = null
  searchForm.projectType = ''
  page.value = 1
  fetchProjects()
}

// 操作
const handleView = (row) => {
  router.push(`/projects/${row.id}`)
}

const handleEdit = (row) => {
  router.push(`/projects/${row.id}/edit`)
}

const handleArchive = async (row) => {
  try {
    await archiveProject(row.id)
    ElMessage.success('项目归档成功')
    fetchProjects()
  } catch (err) {
    ElMessage.error(err.message || '归档项目失败')
  }
}

const handleDelete = async (row) => {
  try {
    await deleteProject(row.id)
    ElMessage.success('项目删除成功')
    fetchProjects()
  } catch (err) {
    ElMessage.error(err.message || '删除项目失败')
  }
}

const handleRowClick = (row) => {
  router.push(`/projects/${row.id}`)
}

onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.project-list {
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
  min-height: 400px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0 0;
}

.text-muted {
  color: var(--el-text-color-placeholder);
}

.el-table {
  cursor: pointer;
}
</style>
