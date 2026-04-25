<template>
  <div class="menus">
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span>菜单列表</span>
          <el-button type="primary" @click="handleAddTopLevel">
            <el-icon><Plus /></el-icon>
            新增顶级菜单
          </el-button>
        </div>
      </template>
      
      <el-table
        :data="menuTree"
        v-loading="loading"
        style="width: 100%"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
      >
        <el-table-column prop="name" label="菜单名称" />
        <el-table-column prop="path" label="路由路径">
          <template #default="scope">
            <el-tag v-if="scope.row.path" type="info" size="small">
              {{ scope.row.path }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="component" label="组件路径">
          <template #default="scope">
            <span>{{ scope.row.component || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100">
          <template #default="scope">
            <el-icon v-if="scope.row.icon" style="font-size: 20px;">
              <component :is="getIconComponent(scope.row.icon)" />
            </el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="permission" label="权限标识" width="150">
          <template #default="scope">
            <el-tag v-if="scope.row.permission" type="primary" size="small">
              {{ scope.row.permission }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="150">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'" size="small" style="margin-right: 4px;">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
            <el-tag :type="scope.row.visible ? 'warning' : 'info'" size="small">
              {{ scope.row.visible ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleAddSubMenu(scope.row)">
              新增子菜单
            </el-button>
            <el-button type="warning" link @click="handleEdit(scope.row)">
              编辑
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="请输入路由路径，如：/products" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径，如：Products" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标名称，如：Goods" />
          <div style="color: #909399; font-size: 12px; margin-top: 4px;">
            可用图标：Goods, ShoppingCart, User, Setting, Document, DataAnalysis, Money, Ticket, UserFilled, Menu 等
          </div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="menuTreeForSelect"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.permission" placeholder="请输入权限标识，如：product:list" />
        </el-form-item>
        <el-form-item label="显示">
          <el-switch v-model="form.visible" />
          <span style="margin-left: 8px; color: #909399;">隐藏后菜单不会在侧边栏显示</span>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Goods, ShoppingCart, User, Setting, Document, DataAnalysis, Money, Ticket, Menu } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const menus = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const isEdit = ref(false)
const formRef = ref(null)

const iconMap = {
  'Goods': Goods,
  'ShoppingCart': ShoppingCart,
  'User': User,
  'Setting': Setting,
  'Document': Document,
  'DataAnalysis': DataAnalysis,
  'Money': Money,
  'Ticket': Ticket,
  'Menu': Menu
}

const getIconComponent = (iconName) => {
  return iconMap[iconName] || Menu
}

const menuTree = computed(() => {
  return buildMenuTree(menus.value)
})

const menuTreeForSelect = computed(() => {
  return menuTree.value
})

const form = reactive({
  id: null,
  name: '',
  path: '',
  component: '',
  icon: '',
  sort: 0,
  parentId: null,
  permission: '',
  visible: true,
  enabled: true
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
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

const fetchMenus = async () => {
  loading.value = true
  try {
    const res = await request.get('/menus')
    menus.value = res
  } catch (error) {
    console.error('获取菜单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.path = ''
  form.component = ''
  form.icon = ''
  form.sort = 0
  form.parentId = null
  form.permission = ''
  form.visible = true
  form.enabled = true
}

const handleAddTopLevel = () => {
  isEdit.value = false
  dialogTitle.value = '新增顶级菜单'
  resetForm()
  dialogVisible.value = true
}

const handleAddSubMenu = (row) => {
  isEdit.value = false
  dialogTitle.value = '新增子菜单'
  resetForm()
  form.parentId = row.id
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  form.id = row.id
  form.name = row.name
  form.path = row.path || ''
  form.component = row.component || ''
  form.icon = row.icon || ''
  form.sort = row.sort || 0
  form.parentId = row.parent?.id || null
  form.permission = row.permission || ''
  form.visible = row.visible ?? true
  form.enabled = row.enabled ?? true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          name: form.name,
          path: form.path,
          component: form.component,
          icon: form.icon,
          sort: form.sort,
          parentId: form.parentId,
          permission: form.permission,
          visible: form.visible,
          enabled: form.enabled
        }
        
        if (isEdit.value) {
          await request.put(`/menus/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/menus', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchMenus()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该菜单吗？子菜单也会被一并删除。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/menus/${row.id}`)
    ElMessage.success('删除成功')
    fetchMenus()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchMenus()
})
</script>

<style scoped>
.menus {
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
</style>
