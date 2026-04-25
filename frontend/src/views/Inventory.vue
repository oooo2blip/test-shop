<template>
  <div class="inventory">
    <el-card class="summary-card">
      <div class="summary-row">
        <el-statistic title="低库存商品" :value="lowStockCount" class="low-stock-stat">
          <template #suffix>
            <el-tag type="danger">预警</el-tag>
          </template>
        </el-statistic>
        <el-statistic title="总商品数" :value="totalCount" />
      </div>
    </el-card>

    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="商品名称/描述"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="searchForm.categoryId"
            placeholder="全部分类"
            clearable
          >
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="库存状态">
          <el-select
            v-model="searchForm.lowStockOnly"
            placeholder="全部状态"
            clearable
          >
            <el-option label="仅显示低库存" :value="true" />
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
          <span>库存列表</span>
          <el-button type="primary" @click="showLowStockDialog = true">
            <el-icon><Warning /></el-icon>
            查看预警商品 ({{ lowStockCount }})
          </el-button>
        </div>
      </template>
      
      <el-table :data="products" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" />
        <el-table-column label="分类" width="120">
          <template #default="scope">
            {{ scope.row.category?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="售价" width="120">
          <template #default="scope">
            ¥{{ scope.row.price?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="进货价" width="120">
          <template #default="scope">
            ¥{{ scope.row.purchasePrice?.toFixed(2) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="当前库存" width="120">
          <template #default="scope">
            <span :class="getStockClass(scope.row)">
              {{ scope.row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="预警线" width="100">
          <template #default="scope">
            {{ scope.row.minStock }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ scope.row.status === 'ACTIVE' ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="openAdjustDialog(scope.row)">
              调整库存
            </el-button>
            <el-button type="info" link @click="viewHistory(scope.row)">
              查看历史
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="adjustDialogVisible"
      title="库存调整"
      width="500px"
    >
      <el-form :model="adjustForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input :value="currentProduct?.name" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="currentProduct?.stock" disabled />
        </el-form-item>
        <el-form-item label="调整类型">
          <el-select v-model="adjustForm.type" placeholder="请选择调整类型" style="width: 100%">
            <el-option label="入库" value="IN" />
            <el-option label="出库" value="OUT" />
            <el-option label="盘盈" value="PROFIT" />
            <el-option label="盘亏" value="LOSS" />
          </el-select>
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="adjustForm.quantity" :min="1" :max="10000" />
        </el-form-item>
        <el-form-item label="调整后库存">
          <el-input :value="adjustedStock" disabled />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="adjustForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdjust" :loading="submitting">
          确认调整
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="historyDialogVisible"
      title="库存调整历史"
      width="700px"
    >
      <el-table :data="adjustmentHistory" v-loading="historyLoading">
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="getAdjustTypeTag(scope.row.type)">
              {{ getAdjustTypeLabel(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column label="单价" width="120">
          <template #default="scope">
            ¥{{ scope.row.unitPrice?.toFixed(2) || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount?.toFixed(2) || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作员" width="120">
          <template #default="scope">
            {{ scope.row.user?.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>

    <el-dialog
      v-model="showLowStockDialog"
      title="低库存预警商品"
      width="800px"
    >
      <el-table :data="lowStockProducts" v-loading="lowStockLoading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商品名称" />
        <el-table-column label="分类" width="120">
          <template #default="scope">
            {{ scope.row.category?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="当前库存" width="100">
          <template #default="scope">
            <span class="low-stock">{{ scope.row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="预警线" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" link @click="openAdjustDialog(scope.row)">
              调整库存
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Warning } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const products = ref([])
const categories = ref([])
const lowStockProducts = ref([])
const lowStockCount = ref(0)
const lowStockLoading = ref(false)

const totalCount = computed(() => products.value.length)

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  lowStockOnly: null
})

const adjustDialogVisible = ref(false)
const currentProduct = ref(null)
const adjustForm = reactive({
  type: '',
  quantity: 1,
  remark: ''
})
const submitting = ref(false)

const adjustedStock = computed(() => {
  if (!currentProduct.value) return 0
  const type = adjustForm.type
  const quantity = adjustForm.quantity
  switch (type) {
    case 'IN':
    case 'PROFIT':
      return currentProduct.value.stock + quantity
    case 'OUT':
    case 'LOSS':
      return Math.max(0, currentProduct.value.stock - quantity)
    default:
      return currentProduct.value.stock
  }
})

const historyDialogVisible = ref(false)
const adjustmentHistory = ref([])
const historyLoading = ref(false)

const showLowStockDialog = ref(false)

const fetchCategories = async () => {
  try {
    const res = await request.get('/categories')
    categories.value = res
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.categoryId) params.categoryId = searchForm.categoryId
    if (searchForm.lowStockOnly !== null) params.lowStockOnly = searchForm.lowStockOnly
    
    const res = await request.get('/inventory', { params })
    products.value = res
  } catch (error) {
    console.error('获取库存列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchLowStockProducts = async () => {
  try {
    const res = await request.get('/inventory/low-stock')
    lowStockProducts.value = res
    lowStockCount.value = res.length
  } catch (error) {
    console.error('获取低库存商品失败:', error)
  }
}

const handleSearch = () => {
  fetchProducts()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.categoryId = null
  searchForm.lowStockOnly = null
  fetchProducts()
}

const getStockClass = (row) => {
  if (row.stock < row.minStock) {
    return 'low-stock'
  }
  return ''
}

const openAdjustDialog = (product) => {
  currentProduct.value = product
  adjustForm.type = ''
  adjustForm.quantity = 1
  adjustForm.remark = ''
  adjustDialogVisible.value = true
}

const submitAdjust = async () => {
  if (!adjustForm.type) {
    ElMessage.warning('请选择调整类型')
    return
  }
  if (!adjustForm.quantity || adjustForm.quantity < 1) {
    ElMessage.warning('请输入有效的调整数量')
    return
  }
  
  submitting.value = true
  try {
    await request.post('/inventory/adjust', {
      productId: currentProduct.value.id,
      type: adjustForm.type,
      quantity: adjustForm.quantity,
      remark: adjustForm.remark
    })
    ElMessage.success('库存调整成功')
    adjustDialogVisible.value = false
    showLowStockDialog.value = false
    fetchProducts()
    fetchLowStockProducts()
  } catch (error) {
    console.error('库存调整失败:', error)
  } finally {
    submitting.value = false
  }
}

const viewHistory = async (product) => {
  historyDialogVisible.value = true
  historyLoading.value = true
  try {
    const res = await request.get('/inventory/adjustments', {
      params: { productId: product.id }
    })
    adjustmentHistory.value = res
  } catch (error) {
    console.error('获取调整历史失败:', error)
  } finally {
    historyLoading.value = false
  }
}

const getAdjustTypeLabel = (type) => {
  const labels = {
    'IN': '入库',
    'OUT': '出库',
    'PROFIT': '盘盈',
    'LOSS': '盘亏'
  }
  return labels[type] || type
}

const getAdjustTypeTag = (type) => {
  const tags = {
    'IN': 'success',
    'OUT': 'danger',
    'PROFIT': 'warning',
    'LOSS': 'info'
  }
  return tags[type] || 'info'
}

onMounted(() => {
  fetchCategories()
  fetchProducts()
  fetchLowStockProducts()
})
</script>

<style scoped>
.inventory {
  padding: 0;
}

.summary-card {
  margin-bottom: 20px;
}

.summary-row {
  display: flex;
  gap: 40px;
}

.low-stock-stat {
  color: #f56c6c;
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

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}
</style>
