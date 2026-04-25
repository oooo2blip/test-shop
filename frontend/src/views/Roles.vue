<template>
  <div class="roles">
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span>角色列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>
      
      <el-table :data="roles" v-loading="loading" style="width: 100%" row-key="id">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="code" label="角色编码" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column label="菜单权限" min-width="200">
          <template #default="scope">
            <div class="menu-permissions">
              <el-tag
                v-for="menu in scope.row.menus?.slice(0, 5)"
                :key="menu.id"
                size="small"
                type="info"
                style="margin: 2px;"
              >
                {{ menu.name }}
              </el-tag>
              <el-tag
                v-if="scope.row.menus?.length > 5"
                size="small"
                type="info"
                style="margin: 2px;"
              >
                共{{ scope.row.menus.length }}个
              </el-tag>
              <span v-if="!scope.row.menus?.length">无</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="warning" link @click="handleAssignMenus(scope.row)">
              分配菜单
            </el-button>
            <el-button
              type="danger"
              link
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色编码，如：ADMIN" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.enabled">
            <el-radio :value="true">启用</el-radio>
            <el-radio :value="false">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="assignMenusDialogVisible" title="分配菜单权限" width="600px">
      <div class="menu-tree-container">
        <el-tree
          ref="menuTreeRef"
          :data="menuTree"
          show-checkbox
          node-key="id"
          :default-checked-keys="checkedMenuIds"
          :props="{ label: 'name', children: 'children' }"
          check-strictly
        />
      </div>
      <template #footer>
        <el-button @click="assignMenusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAssignMenus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const roles = ref([])
const menus = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const formRef = ref(null)
const menuTreeRef = ref(null)
const assignMenusDialogVisible = ref(false)
const currentRoleId = ref(null)
const checkedMenuIds = ref([])

const menuTree = computed(() => {
  return buildMenuTree(menus.value)
})

const form = reactive({
  id: null,
  code: '',
  name: '',
  description: '',
  enabled: true
})

const rules = {
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const buildMenuTree = (menuList) => {
  const map = {}
  const tree = []
  
  menuList.forEach(menu => {
    map[menu.id] = { ...menu, children: [] }
  })
  
  menuList.forEach(menu => {
    const node = map[menu.id]
    if (menu.parent?.id && map[menu.parent.id]) {
      map[menu.parent.id].children.push(node)
    } else if (!menu.parent?.id) {
      tree.push(node)
    }
  })
  
  return tree
}

const fetchRoles = async () => {
  loading.value = true
  try {
    const res = await request.get('/roles')
    roles.value = res
  } catch (error) {
    console.error('获取角色列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchMenus = async () => {
  try {
    const res = await request.get('/menus')
    menus.value = res
  } catch (error) {
    console.error('获取菜单列表失败:', error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  form.id = null
  form.code = ''
  form.name = ''
  form.description = ''
  form.enabled = true
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  form.id = row.id
  form.code = row.code
  form.name = row.name
  form.description = row.description
  form.enabled = row.enabled ?? true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          code: form.code,
          name: form.name,
          description: form.description,
          enabled: form.enabled
        }
        
        if (isEdit.value) {
          await request.put(`/roles/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/roles', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchRoles()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleAssignMenus = (row) => {
  currentRoleId.value = row.id
  checkedMenuIds.value = row.menus?.map(m => m.id) || []
  assignMenusDialogVisible.value = true
}

const handleConfirmAssignMenus = async () => {
  if (!menuTreeRef.value) return
  
  const checkedKeys = menuTreeRef.value.getCheckedKeys()
  try {
    await request.put(`/roles/${currentRoleId.value}/menus`, {
      menuIds: checkedKeys
    })
    ElMessage.success('分配成功')
    assignMenusDialogVisible.value = false
    fetchRoles()
  } catch (error) {
    console.error('分配菜单失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/roles/${row.id}`)
    ElMessage.success('删除成功')
    fetchRoles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchRoles()
  fetchMenus()
})
</script>

<style scoped>
.roles {
  padding: 0;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.menu-permissions {
  display: flex;
  flex-wrap: wrap;
}

.menu-tree-container {
  max-height: 400px;
  overflow-y: auto;
}
</style>
