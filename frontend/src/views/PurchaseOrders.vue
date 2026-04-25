<template>
  <div class="purchase-orders">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="采购单号"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
          >
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待审批" value="PENDING_APPROVAL" />
            <el-option label="已审批" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="部分入库" value="PARTIALLY_RECEIVED" />
            <el-option label="全部入库" value="FULLY_RECEIVED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商">
          <el-select
            v-model="searchForm.supplierId"
            placeholder="全部供应商"
            clearable
          >
            <el-option
              v-for="supplier in suppliers"
              :key="supplier.id"
              :label="supplier.name"
              :value="supplier.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span>采购单列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建采购单
          </el-button>
        </div>
      </template>
      
      <el-table :data="purchaseOrders" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="采购单号" width="200" />
        <el-table-column label="供应商" width="150">
          <template #default="scope">
            {{ scope.row.supplier?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="总金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建人" width="100">
          <template #default="scope">
            {{ scope.row.createdBy?.realName || scope.row.createdBy?.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button
              v-if="scope.row.status === 'DRAFT'"
              type="primary"
              link
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="scope.row.status === 'DRAFT'"
              type="success"
              link
              @click="handleSubmit(scope.row)"
            >
              提交审批
            </el-button>
            <el-button
              v-if="scope.row.status === 'PENDING_APPROVAL'"
              type="success"
              link
              @click="handleApprove(scope.row)"
            >
              审批
            </el-button>
            <el-button
              v-if="scope.row.status === 'APPROVED' || scope.row.status === 'PARTIALLY_RECEIVED'"
              type="warning"
              link
              @click="handleReceive(scope.row)"
            >
              入库
            </el-button>
            <el-button
              v-if="scope.row.status !== 'FULLY_RECEIVED' && scope.row.status !== 'CANCELLED'"
              type="danger"
              link
              @click="handleCancel(scope.row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="formDialogVisible" :title="formDialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="供应商" prop="supplierId">
          <el-select
            v-model="form.supplierId"
            placeholder="请选择供应商"
            style="width: 100%"
          >
            <el-option
              v-for="supplier in suppliers"
              :key="supplier.id"
              :label="supplier.name"
              :value="supplier.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="商品明细">
          <el-table :data="form.items" style="width: 100%" border>
            <el-table-column label="商品" min-width="200">
              <template #default="scope">
                <el-select
                  v-model="scope.row.productId"
                  placeholder="选择商品"
                  style="width: 100%"
                  @change="handleProductChange(scope.$index, scope.row)"
                >
                  <el-option
                    v-for="product in products"
                    :key="product.id"
                    :label="product.name"
                    :value="product.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="采购数量" width="120">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.quantity"
                  :min="1"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template #default="scope">
                <el-input-number
                  v-model="scope.row.unitPrice"
                  :min="0"
                  :precision="2"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template #default="scope">
                ¥{{ (scope.row.quantity * scope.row.unitPrice).toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" link @click="removeItem(scope.$index)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" link style="margin-top: 12px" @click="addItem">
            <el-icon><Plus /></el-icon>
            添加商品
          </el-button>
        </el-form-item>
        <el-form-item label="总金额">
          <span class="total-amount">¥{{ calculateTotal.toFixed(2) }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFormSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailDialogVisible" title="采购单详情" width="700px">
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="采购单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentOrder.status)">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="供应商">
            {{ currentOrder.supplier?.name || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总金额">
            ¥{{ currentOrder.totalAmount?.toFixed(2) }}
          </el-descriptions-item>
          <el-descriptions-item label="创建人">
            {{ currentOrder.createdBy?.realName || currentOrder.createdBy?.username || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="审批人">
            {{ currentOrder.approvedBy?.realName || currentOrder.approvedBy?.username || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(currentOrder.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="审批时间">
            {{ formatDate(currentOrder.approvedAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentOrder.remark || '-' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <h4 style="margin: 20px 0 10px;">商品明细</h4>
        <el-table :data="currentOrder.items" size="small" border>
          <el-table-column label="商品名称" prop="product.name" />
          <el-table-column label="采购数量" prop="quantity" width="100" />
          <el-table-column label="已入库数量" prop="receivedQuantity" width="100" />
          <el-table-column label="单价" width="100">
            <template #default="scope">
              ¥{{ scope.row.unitPrice?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="scope">
              ¥{{ scope.row.totalPrice?.toFixed(2) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="approveDialogVisible" title="审批采购单" width="500px">
      <el-form label-width="80px">
        <el-form-item label="审批意见">
          <el-input
            v-model="approveForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject">拒绝</el-button>
        <el-button type="success" @click="handleConfirmApprove">通过</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="receiveDialogVisible" title="采购入库" width="600px">
      <el-table :data="receiveItems" style="width: 100%" border>
        <el-table-column label="商品" prop="product.name" />
        <el-table-column label="采购数量" width="100">
          <template #default="scope">
            {{ scope.row.quantity }}
          </template>
        </el-table-column>
        <el-table-column label="已入库" width="100">
          <template #default="scope">
            {{ scope.row.receivedQuantity }}
          </template>
        </el-table-column>
        <el-table-column label="待入库" width="100">
          <template #default="scope">
            {{ scope.row.quantity - scope.row.receivedQuantity }}
          </template>
        </el-table-column>
        <el-table-column label="本次入库" width="120">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.receiveQuantity"
              :min="0"
              :max="scope.row.quantity - scope.row.receivedQuantity"
              style="width: 100%"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmReceive">确认入库</el-button>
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
const purchaseOrders = ref([])
const suppliers = ref([])
const products = ref([])

const formDialogVisible = ref(false)
const formDialogTitle = ref('新建采购单')
const isEdit = ref(false)
const formRef = ref(null)

const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const approveDialogVisible = ref(false)
const approveForm = reactive({
  remark: ''
})

const receiveDialogVisible = ref(false)
const receiveItems = ref([])

const searchForm = reactive({
  keyword: '',
  status: null,
  supplierId: null
})

const form = reactive({
  id: null,
  supplierId: null,
  remark: '',
  items: []
})

const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }]
}

const statusMap = {
  'DRAFT': { text: '草稿', type: 'info' },
  'PENDING_APPROVAL': { text: '待审批', type: 'warning' },
  'APPROVED': { text: '已审批', type: 'primary' },
  'REJECTED': { text: '已拒绝', type: 'danger' },
  'PARTIALLY_RECEIVED': { text: '部分入库', type: 'warning' },
  'FULLY_RECEIVED': { text: '全部入库', type: 'success' },
  'CANCELLED': { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const calculateTotal = computed(() => {
  return form.items.reduce((sum, item) => {
    return sum + (item.quantity * item.unitPrice)
  }, 0)
})

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const fetchSuppliers = async () => {
  try {
    const res = await request.get('/suppliers', { params: { active: true } })
    suppliers.value = res
  } catch (error) {
    console.error('获取供应商列表失败:', error)
  }
}

const fetchProducts = async () => {
  try {
    const res = await request.get('/products', { params: { status: 'ACTIVE' } })
    products.value = res
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const fetchPurchaseOrders = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.supplierId) params.supplierId = searchForm.supplierId
    
    const res = await request.get('/purchase-orders', { params })
    purchaseOrders.value = res
  } catch (error) {
    console.error('获取采购单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchPurchaseOrders()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = null
  searchForm.supplierId = null
  fetchPurchaseOrders()
}

const handleAdd = () => {
  isEdit.value = false
  formDialogTitle.value = '新建采购单'
  form.id = null
  form.supplierId = null
  form.remark = ''
  form.items = [{ productId: null, quantity: 1, unitPrice: 0 }]
  formDialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  formDialogTitle.value = '编辑采购单'
  form.id = row.id
  form.supplierId = row.supplier.id
  form.remark = row.remark || ''
  form.items = row.items.map(item => ({
    productId: item.product.id,
    quantity: item.quantity,
    unitPrice: item.unitPrice
  }))
  formDialogVisible.value = true
}

const addItem = () => {
  form.items.push({ productId: null, quantity: 1, unitPrice: 0 })
}

const removeItem = (index) => {
  if (form.items.length > 1) {
    form.items.splice(index, 1)
  }
}

const handleProductChange = (index, item) => {
  const product = products.value.find(p => p.id === item.productId)
  if (product) {
    item.unitPrice = product.purchasePrice || product.price
  }
}

const handleFormSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (form.items.length === 0 || !form.items[0].productId) {
        ElMessage.warning('请至少添加一个商品')
        return
      }
      
      try {
        const data = {
          supplierId: form.supplierId,
          remark: form.remark,
          items: form.items.filter(item => item.productId)
        }
        
        if (isEdit.value) {
          await request.put(`/purchase-orders/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/purchase-orders', data)
          ElMessage.success('创建成功')
        }
        formDialogVisible.value = false
        fetchPurchaseOrders()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleViewDetail = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交该采购单审批吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/purchase-orders/${row.id}/submit`)
    ElMessage.success('提交成功')
    fetchPurchaseOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

const handleApprove = (row) => {
  currentOrder.value = row
  approveForm.remark = ''
  approveDialogVisible.value = true
}

const handleConfirmApprove = async () => {
  try {
    await request.put(`/purchase-orders/${currentOrder.value.id}/approve`, {
      remark: approveForm.remark
    })
    ElMessage.success('审批通过')
    approveDialogVisible.value = false
    fetchPurchaseOrders()
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleReject = async () => {
  try {
    await request.put(`/purchase-orders/${currentOrder.value.id}/reject`, {
      remark: approveForm.remark
    })
    ElMessage.success('已拒绝')
    approveDialogVisible.value = false
    fetchPurchaseOrders()
  } catch (error) {
    console.error('拒绝失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleReceive = (row) => {
  currentOrder.value = row
  receiveItems.value = row.items.map(item => ({
    ...item,
    receiveQuantity: 0
  }))
  receiveDialogVisible.value = true
}

const handleConfirmReceive = async () => {
  const itemsToReceive = receiveItems.value.filter(item => item.receiveQuantity > 0)
  if (itemsToReceive.length === 0) {
    ElMessage.warning('请输入入库数量')
    return
  }
  
  try {
    const data = {
      items: itemsToReceive.map(item => ({
        itemId: item.id,
        quantity: item.receiveQuantity
      }))
    }
    await request.put(`/purchase-orders/${currentOrder.value.id}/receive`, data)
    ElMessage.success('入库成功')
    receiveDialogVisible.value = false
    fetchPurchaseOrders()
  } catch (error) {
    console.error('入库失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该采购单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/purchase-orders/${row.id}/cancel`)
    ElMessage.success('取消成功')
    fetchPurchaseOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchSuppliers()
  fetchProducts()
  fetchPurchaseOrders()
})
</script>

<style scoped>
.purchase-orders {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.order-detail {
  padding: 10px;
}
</style>
