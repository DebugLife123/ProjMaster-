<template>
  <div class="project-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑项目' : '创建项目' }}</h2>
    </div>

    <el-card shadow="never" v-loading="pageLoading">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="140px"
        label-position="right"
        style="max-width: 640px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="form.projectName" placeholder="请输入项目名称" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="项目编码" prop="projectCode">
          <el-input v-model="form.projectCode" placeholder="请输入项目编码（例如：PRJ-001）" maxlength="50" />
        </el-form-item>

        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入项目描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="项目类型" prop="projectType">
          <el-select v-model="form.projectType" placeholder="请选择类型" style="width: 100%">
            <el-option label="小程序" value="mini_program" />
            <el-option label="App" value="app" />
            <el-option label="网页类" value="web" />
            <el-option label="客户端" value="client" />
          </el-select>
        </el-form-item>

        <el-form-item label="优先级" prop="priority">
          <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="P0 - 紧急" value="P0" />
            <el-option label="P1 - 高" value="P1" />
            <el-option label="P2 - 中" value="P2" />
            <el-option label="P3 - 低" value="P3" />
          </el-select>
        </el-form-item>

        <el-form-item label="负责人" prop="managerId">
          <el-select
            v-model="form.managerId"
            placeholder="请选择负责人"
            filterable
            style="width: 100%"
            :loading="userLoading"
          >
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.realName || user.username"
              :value="user.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            placeholder="选择结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            :disabled-date="disabledEndDate"
          />
        </el-form-item>

        <el-form-item label="预算" prop="budget">
          <el-input-number
            v-model="form.budget"
            :min="0"
            :precision="2"
            :step="1000"
            placeholder="请输入预算"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getProject,
  createProject,
  updateProject
} from '@/api/project'
import { getUsers } from '@/api/user'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const pageLoading = ref(false)
const submitLoading = ref(false)
const userList = ref([])
const userLoading = ref(false)

const form = reactive({
  projectName: '',
  projectCode: '',
  description: '',
  projectType: '',
  priority: 'P2',
  managerId: null,
  startDate: '',
  endDate: '',
  budget: null
})

const rules = {
  projectName: [
    { required: true, message: '项目名称不能为空', trigger: 'blur' },
    { max: 100, message: '最多100个字符', trigger: 'blur' }
  ],
  projectCode: [
    { max: 50, message: '最多50个字符', trigger: 'blur' }
  ]
}

const disabledEndDate = (time) => {
  if (form.startDate) {
    return time.getTime() < new Date(form.startDate).getTime()
  }
  return false
}

// 获取用户列表供负责人选择
const fetchUsers = async () => {
  userLoading.value = true
  try {
    const res = await getUsers()
    userList.value = res.data.records || res.data.rows || res.data.list || []
  } catch (err) {
    // 静默失败 —— 用户列表对表单是可选的
    userList.value = []
  } finally {
    userLoading.value = false
  }
}

// 获取已有项目数据供编辑模式使用
const fetchProject = async () => {
  if (!isEdit.value) return
  pageLoading.value = true
  try {
    const res = await getProject(route.params.id)
    const data = res.data
    form.projectName = data.projectName || ''
    form.projectCode = data.projectCode || ''
    form.description = data.description || ''
    form.projectType = data.projectType || ''
    form.priority = data.priority || 'P2'
    form.managerId = data.managerId ?? data.manager?.id ?? null
    form.startDate = data.startDate || ''
    form.endDate = data.endDate || ''
    form.budget = data.budget ?? null
  } catch (err) {
    ElMessage.error(err.message || '加载项目数据失败')
    router.push('/projects')
  } finally {
    pageLoading.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const payload = { ...form }
    if (payload.budget === null) delete payload.budget

    if (isEdit.value) {
      await updateProject(route.params.id, payload)
      ElMessage.success('项目更新成功')
    } else {
      await createProject(payload)
      ElMessage.success('项目创建成功')
    }
    router.push('/projects')
  } catch (err) {
    ElMessage.error(err.message || (isEdit.value ? '更新项目失败' : '创建项目失败'))
  } finally {
    submitLoading.value = false
  }
}

const handleCancel = () => {
  router.push('/projects')
}

onMounted(() => {
  fetchUsers()
  fetchProject()
})
</script>

<style scoped>
.project-form {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
</style>
