<template>
  <div class="user-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button v-if="hasPerm('system:user:create')" type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        创建用户
      </el-button>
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
        <el-form-item label="真实姓名">
          <el-input
            v-model="searchForm.realName"
            placeholder="真实姓名"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部"
            clearable
            style="width: 120px"
          >
            <el-option label="启用" :value="0" />
            <el-option label="禁用" :value="1" />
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
      <el-table v-loading="loading" :data="userList" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="realName" label="真实姓名" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.role?.roleName || '未分配' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" effect="light" size="small">
              {{ row.status === 0 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="hasPerm('system:user:edit')" type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-popconfirm
              v-if="hasPerm('system:user:edit')"
              title="确认重置密码为默认密码？"
              confirm-button-text="重置密码"
              confirm-button-type="warning"
              @confirm="handleResetPassword(row)"
            >
              <template #reference>
                <el-button type="warning" link size="small">重置密码</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm
              v-if="hasPerm('system:user:delete')"
              title="确认删除该用户？"
              confirm-button-text="删除"
              confirm-button-type="danger"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && userList.length === 0" description="暂无用户数据" />

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchUsers"
          @current-change="fetchUsers"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑用户' : '创建用户'"
      width="520px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        @keyup.enter="submitForm"
      >
        <el-form-item v-if="!isEditing" label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="!isEditing" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="至少6个字符" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" clearable style="width: 100%">
            <el-option
              v-for="role in roleOptions"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getUsers, createUser, updateUser, deleteUser, resetPassword, getAllRoles } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const hasPerm = (perm) => userStore.permissions.includes(perm)

// 搜索表单
const searchForm = reactive({
  username: '',
  realName: '',
  status: null
})

// 表格数据
const loading = ref(false)
const userList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

// 对话框的角色选项
const roleOptions = ref([])

// 对话框状态
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const formRef = ref(null)

const defaultForm = {
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  roleId: null,
  status: 0
}

const form = reactive({ ...defaultForm })

const rules = {
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '真实姓名不能为空', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

// 获取用户
const fetchUsers = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (searchForm.username) params.username = searchForm.username
    if (searchForm.realName) params.realName = searchForm.realName
    if (searchForm.status !== null && searchForm.status !== '') params.status = searchForm.status

    const res = await getUsers(params)
    userList.value = res.data.records || res.data.rows || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error(err.message || '获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 获取对话框的角色选项
const fetchRoles = async () => {
  try {
    const res = await getAllRoles()
    roleOptions.value = res.data || []
  } catch (err) {
    ElMessage.error(err.message || '获取角色列表失败')
  }
}

// 搜索/重置
const handleSearch = () => {
  page.value = 1
  fetchUsers()
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.status = null
  page.value = 1
  fetchUsers()
}

// 打开对话框
const openCreateDialog = () => {
  isEditing.value = false
  editingId.value = null
  Object.assign(form, { ...defaultForm })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const openEditDialog = (row) => {
  isEditing.value = true
  editingId.value = row.id
  Object.assign(form, {
    realName: row.realName || '',
    email: row.email || '',
    phone: row.phone || '',
    roleId: row.roleId || null,
    status: row.status ?? 0,
    username: '',
    password: ''
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

// 重置表单
const resetForm = () => {
  Object.assign(form, { ...defaultForm })
  formRef.value?.resetFields()
}

// 提交
const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = {
      realName: form.realName,
      email: form.email,
      phone: form.phone,
      roleId: form.roleId,
      status: form.status
    }

    if (isEditing.value) {
      await updateUser(editingId.value, data)
      ElMessage.success('用户更新成功')
    } else {
      data.username = form.username
      data.password = form.password
      await createUser(data)
      ElMessage.success('用户创建成功')
    }

    dialogVisible.value = false
    fetchUsers()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// 操作
const handleResetPassword = async (row) => {
  try {
    await resetPassword(row.id)
    ElMessage.success('密码已重置为默认密码')
  } catch (err) {
    ElMessage.error(err.message || '重置密码失败')
  }
}

const handleDelete = async (row) => {
  try {
    await deleteUser(row.id)
    ElMessage.success('用户删除成功')
    fetchUsers()
  } catch (err) {
    ElMessage.error(err.message || '删除用户失败')
  }
}

onMounted(() => {
  fetchUsers()
  fetchRoles()
})
</script>

<style scoped>
.user-list {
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
</style>
