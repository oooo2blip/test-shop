<template>
  <div class="orders">
    <h2 class="page-title">订单管理</h2>
    
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="">
          <template #label>
            <span>全部</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="待付款" name="PENDING">
          <template #label>
            <span>待付款</span>
            <el-badge :value="getOrderCount('PENDING')" :hidden="getOrderCount('PENDING') === 0" class="badge" />
          </template>
        </el-tab-pane>
        <el-tab-pane label="已付款" name="PAID">
          <template #label>
            <span>已付款</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已完成" name="COMPLETED">
          <template #label>
            <span>已完成</span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已取消" name="CANCELLED">
          <template #label>
            <span>已取消</span>
          </template>
        </el-tab-pane>
      </el-tabs>
      
      <el-table :data="orders" v-loading="loading" style="width: 100%" @row-click="handleViewDetail">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column label="商品信息" width="200">
          <template #default="scope">
            <div v-for="item in scope.row.items.slice(0, 2)" :key="item.id" class="order-item">
              <span class="item-name">{{ item.product.name }}</span>
              <span class="item-qty">x{{ item.quantity }}</span>
            </div>
            <div v-if="scope.row.items.length > 2" class="more-text">
              等{{ scope.row.items.length }}件商品
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="scope">
            <span class="amount">¥{{ scope.row.totalAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click.stop="handleViewDetail(scope.row)">
              详情
            </el-button>
            <el-button
              v-if="scope.row.status === 'PAID' || scope.row.status === 'COMPLETED'"
              type="success"
              link
              @click.stop="handlePrint(scope.row)"
            >
              打印
            </el-button>
            <el-button
              v-if="scope.row.status === 'PENDING'"
              type="success"
              link
              @click.stop="handlePay(scope.row)"
            >
              付款
            </el-button>
            <el-button
              v-if="scope.row.status === 'PENDING'"
              type="danger"
              link
              @click.stop="handleCancel(scope.row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount">¥{{ currentOrder.totalAmount?.toFixed(2) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span class="amount">¥{{ currentOrder.actualPaid?.toFixed(2) || '0.00' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(currentOrder.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDate(currentOrder.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>
        
        <h4 style="margin: 20px 0 10px;">商品列表</h4>
        <el-table :data="currentOrder.items" size="small">
          <el-table-column prop="product.name" label="商品名称" />
          <el-table-column label="单价" width="100">
            <template #default="scope">
              ¥{{ scope.row.unitPrice?.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="小计" width="120">
            <template #default="scope">
              ¥{{ scope.row.totalPrice?.toFixed(2) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="currentOrder && (currentOrder.status === 'PAID' || currentOrder.status === 'COMPLETED')"
          type="primary"
          @click="handlePrint(currentOrder)"
        >
          打印小票
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const orders = ref([])
const activeTab = ref('')
const detailVisible = ref(false)
const currentOrder = ref(null)

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const statusMap = {
  'PENDING': { text: '待付款', type: 'warning' },
  'PAID': { text: '已付款', type: 'primary' },
  'SHIPPED': { text: '已发货', type: 'info' },
  'COMPLETED': { text: '已完成', type: 'success' },
  'CANCELLED': { text: '已取消', type: 'info' },
  'REFUNDED': { text: '已退款', type: 'danger' },
  'PARTIALLY_REFUNDED': { text: '部分退款', type: 'warning' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const getOrderCount = (status) => {
  return orders.value.filter(o => o.status === status).length
}

const fetchOrders = async (status = null) => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1,
      size: pagination.size
    }
    if (status) params.status = status
    
    const res = await request.get('/orders', { params })
    orders.value = res.list || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchOrders(activeTab.value || null)
}

const handleCurrentChange = (page) => {
  pagination.page = page
  fetchOrders(activeTab.value || null)
}

const handleTabChange = (tab) => {
  pagination.page = 1
  fetchOrders(tab || null)
}

const handleViewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm('确定要标记该订单为已付款吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/orders/${row.id}/pay`)
    ElMessage.success('付款成功')
    fetchOrders(activeTab.value || null)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('付款失败:', error)
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/orders/${row.id}/cancel`)
    ElMessage.success('取消成功')
    fetchOrders(activeTab.value || null)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  }
}

const handlePrint = async (row) => {
  try {
    await request.post(`/print/order/${row.id}`)
    ElMessage.success('打印成功')
  } catch (error) {
    console.error('打印失败:', error)
    ElMessage.error(error.response?.data?.message || '打印失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  color: #303133;
}

.badge {
  margin-left: 8px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}

.item-name {
  color: #303133;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-qty {
  color: #909399;
}

.more-text {
  font-size: 12px;
  color: #909399;
}

.amount {
  color: #f56c6c;
  font-weight: bold;
}

.order-detail {
  padding: 10px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
