<template>
  <div class="role-list">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>角色管理</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        创建角色
      </el-button>
    </div>

    <!-- 表格 -->
    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="roleList" stripe style="width: 100%">
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="roleCode" label="角色编码" width="140" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" effect="light" size="small">
              {{ row.status === 0 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userCount" label="用户数" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.userCount ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-popconfirm
              title="确认删除该角色？"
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

      <el-empty v-if="!loading && roleList.length === 0" description="暂无角色数据" />

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchRoles"
          @current-change="fetchRoles"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑角色' : '创建角色'"
      width="640px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="唯一角色编码" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="0" />
            <el-option label="禁用" :value="1" />
          </el-select>
        </el-form-item>

        <!-- 权限分配 -->
        <el-divider content-position="left">权限分配</el-divider>
        <el-form-item label="权限">
          <div class="permission-tree-wrapper">
            <el-tree
              ref="treeRef"
              :data="permissionTree"
              :props="treeProps"
              node-key="id"
              show-checkbox
              check-strictly
              :default-expanded-keys="expandedKeys"
              :default-checked-keys="checkedKeys"
              empty-text="暂无可用权限"
            />
          </div>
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
import {
  getRoles,
  getAllRoles,
  getPermissionTree,
  getRolePermissions,
  createRole,
  updateRole,
  deleteRole
} from '@/api/user'

// 表格数据
const loading = ref(false)
const roleList = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

// 对话框状态
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const formRef = ref(null)

const defaultForm = {
  roleName: '',
  roleCode: '',
  description: '',
  status: 0
}

const form = reactive({ ...defaultForm })

const rules = {
  roleName: [{ required: true, message: '角色名称不能为空', trigger: 'blur' }],
  roleCode: [{ required: true, message: '角色编码不能为空', trigger: 'blur' }]
}

// 权限树
const treeRef = ref(null)
const permissionTree = ref([])
const expandedKeys = ref([])
const checkedKeys = ref([])

const treeProps = {
  children: 'children',
  label: 'name'
}

// 获取角色
const fetchRoles = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    const res = await getRoles(params)
    roleList.value = res.data.records || res.data.rows || res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error(err.message || '获取角色列表失败')
  } finally {
    loading.value = false
  }
}

// 获取权限树
const fetchPermissionTree = async () => {
  try {
    const res = await getPermissionTree()
    permissionTree.value = res.data || []
    // 收集所有节点ID用于默认展开
    collectNodeIds(permissionTree.value)
  } catch (err) {
    ElMessage.error(err.message || '获取权限列表失败')
  }
}

// 递归收集所有节点ID作为展开的键
const collectNodeIds = (nodes) => {
  if (!nodes) return
  nodes.forEach(node => {
    if (node.id) {
      expandedKeys.value.push(node.id)
    }
    if (node.children && node.children.length > 0) {
      collectNodeIds(node.children)
    }
  })
}

// 获取角色当前权限
const fetchRolePermissions = async (roleId) => {
  try {
    const res = await getRolePermissions(roleId)
    const perms = res.data || []
    // 从权限数组中提取ID
    checkedKeys.value = perms.map(p => p.id || p)
  } catch (err) {
    ElMessage.error(err.message || '获取角色权限失败')
  }
}

// 打开对话框
const openCreateDialog = () => {
  isEditing.value = false
  editingId.value = null
  Object.assign(form, { ...defaultForm })
  checkedKeys.value = []
  dialogVisible.value = true
  fetchPermissionTree()
  nextTick(() => formRef.value?.clearValidate())
}

const openEditDialog = async (row) => {
  isEditing.value = true
  editingId.value = row.id
  Object.assign(form, {
    roleName: row.roleName || '',
    roleCode: row.roleCode || '',
    description: row.description || '',
    status: row.status ?? 0
  })
  checkedKeys.value = []
  await fetchPermissionTree()
  await fetchRolePermissions(row.id)
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

// 重置表单
const resetForm = () => {
  Object.assign(form, { ...defaultForm })
  checkedKeys.value = []
  expandedKeys.value = []
  formRef.value?.resetFields()
}

// 提交
const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 从树中获取已选中的权限ID
    const checkedNodes = treeRef.value?.getCheckedKeys() || []
    const halfCheckedNodes = treeRef.value?.getHalfCheckedKeys() || []
    const permissionIds = [...checkedNodes, ...halfCheckedNodes]

    const data = {
      roleName: form.roleName,
      roleCode: form.roleCode,
      description: form.description,
      status: form.status,
      permissionIds
    }

    if (isEditing.value) {
      await updateRole(editingId.value, data)
      ElMessage.success('角色更新成功')
    } else {
      await createRole(data)
      ElMessage.success('角色创建成功')
    }

    dialogVisible.value = false
    fetchRoles()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// 操作
const handleDelete = async (row) => {
  try {
    await deleteRole(row.id)
    ElMessage.success('角色删除成功')
    fetchRoles()
  } catch (err) {
    ElMessage.error(err.message || '删除角色失败')
  }
}

onMounted(() => {
  fetchRoles()
})
</script>

<style scoped>
.role-list {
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

.table-card {
  min-height: 400px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0 0;
}

.permission-tree-wrapper {
  width: 100%;
  max-height: 360px;
  overflow-y: auto;
  border: 1px solid var(--el-border-color-light);
  border-radius: 4px;
  padding: 8px;
}
</style>
