<template>
  <div class="operation-log">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>操作日志</h2>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline label-width="auto">
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="用户名"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="模块">
          <el-select
            v-model="searchForm.module"
            placeholder="全部"
            clearable
            style="width: 140px"
          >
            <el-option label="用户" value="user" />
            <el-option label="角色" value="role" />
            <el-option label="项目" value="project" />
            <el-option label="任务" value="task" />
            <el-option label="需求" value="requirement" />
            <el-option label="缺陷" value="defect" />
            <el-option label="系统" value="system" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="~"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            style="width: 240px"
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
      <el-table v-loading="loading" :data="logList" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="module" label="模块" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="moduleTagType(row.module)" effect="plain" size="small">
              {{ row.module }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operation" label="操作" min-width="160" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="duration" label="耗时" width="100" align="center">
          <template #default="{ row }">
            <span>{{ row.duration }}ms</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" effect="light" size="small">
              {{ row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && logList.length === 0" description="暂无操作日志" />

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchLogs"
          @current-change="fetchLogs"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="操作详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form label-width="100px" v-if="detailData">
        <el-form-item label="用户名">
          <span>{{ detailData.username }}</span>
        </el-form-item>
        <el-form-item label="模块">
          <el-tag :type="moduleTagType(detailData.module)" effect="plain" size="small">
            {{ detailData.module }}
          </el-tag>
        </el-form-item>
        <el-form-item label="操作">
          <span>{{ detailData.operation }}</span>
        </el-form-item>
        <el-form-item label="IP地址">
          <span>{{ detailData.ip }}</span>
        </el-form-item>
        <el-form-item label="耗时">
          <span>{{ detailData.duration }}ms</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="detailData.status === 0 ? 'success' : 'danger'" effect="light" size="small">
            {{ detailData.status === 0 ? '成功' : '失败' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="时间">
          <span>{{ detailData.createTime }}</span>
        </el-form-item>
        <el-form-item label="请求参数">
          <el-input
            :model-value="formatJSON(detailData.requestParams)"
            type="textarea"
            :rows="6"
            readonly
            class="json-textarea"
          />
        </el-form-item>
        <el-form-item label="响应结果">
          <el-input
            :model-value="formatJSON(detailData.responseResult)"
            type="textarea"
            :rows="6"
            readonly
            class="json-textarea"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperationLogs, getOperationLog } from '@/api/system'

// 搜索表单
const searchForm = reactive({
  username: '',
  module: ''
})
const dateRange = ref(null)

// 表格数据
const loading = ref(false)
const logList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

// 详情对话框
const detailVisible = ref(false)
const detailData = ref(null)

// 模块标签颜色
const moduleTagType = (module) => {
  const map = {
    user: 'primary',
    role: 'warning',
    project: 'success',
    task: 'info',
    requirement: '',
    defect: 'danger',
    system: ''
  }
  return map[module?.toLowerCase()] || ''
}

// 格式化JSON以供显示
const formatJSON = (data) => {
  if (!data) return ''
  try {
    const obj = typeof data === 'string' ? JSON.parse(data) : data
    return JSON.stringify(obj, null, 2)
  } catch {
    return String(data)
  }
}

// 获取日志
const fetchLogs = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (searchForm.username) params.username = searchForm.username
    if (searchForm.module) params.module = searchForm.module
    if (dateRange.value) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const res = await getOperationLogs(params)
    logList.value = res.data.records || res.data.rows || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error(err.message || '获取操作日志失败')
  } finally {
    loading.value = false
  }
}

// 搜索/重置
const handleSearch = () => {
  page.value = 1
  fetchLogs()
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.module = ''
  dateRange.value = null
  page.value = 1
  fetchLogs()
}

// 详情
const openDetail = async (row) => {
  detailData.value = null
  try {
    const res = await getOperationLog(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } catch (err) {
    // 如果单独的详情API失败，回退到行数据
    detailData.value = row
    detailVisible.value = true
  }
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.operation-log {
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

.json-textarea {
  font-family: 'Courier New', Courier, monospace;
  font-size: 13px;
  line-height: 1.5;
}
</style>
