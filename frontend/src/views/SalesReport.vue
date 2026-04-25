<template>
  <div class="sales-report">
    <el-card class="period-card">
      <el-radio-group v-model="period" size="large" @change="fetchData">
        <el-radio-button label="day">今日</el-radio-button>
        <el-radio-button label="week">本周</el-radio-button>
        <el-radio-button label="month">本月</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="exportData" style="margin-left: 20px">
        <el-icon><Download /></el-icon>
        导出数据
      </el-button>
    </el-card>

    <div class="stats-row">
      <el-card class="stat-card">
        <div class="stat-icon sales">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">¥{{ stats.totalSales?.toFixed(2) || '0.00' }}</div>
          <div class="stat-label">销售额</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon orders">
          <el-icon><List /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.orderCount || 0 }}</div>
          <div class="stat-label">订单数</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon avg">
          <el-icon><DataLine /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">¥{{ stats.avgOrderValue?.toFixed(2) || '0.00' }}</div>
          <div class="stat-label">客单价</div>
        </div>
      </el-card>
    </div>

    <div class="chart-row">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>销售趋势</span>
            <el-radio-group v-model="trendPeriod" size="small" @change="fetchTrendData">
              <el-radio-button label="day">今日</el-radio-button>
              <el-radio-button label="week">本周</el-radio-button>
              <el-radio-button label="month">本月</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div ref="trendChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <div class="chart-row">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>热销商品 TOP 10</span>
            <el-button type="primary" size="small" @click="exportTopProducts">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </template>
        <el-table :data="topProducts" v-loading="topProductsLoading">
          <el-table-column prop="rank" label="排名" width="80" align="center">
            <template #default="scope">
              <el-tag :type="getRankTag(scope.$index + 1)">
                {{ scope.$index + 1 }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="quantity" label="销量" width="120" align="center">
            <template #default="scope">
              <span class="quantity">{{ scope.row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="revenue" label="销售额" width="150" align="right">
            <template #default="scope">
              <span class="revenue">¥{{ scope.row.revenue?.toFixed(2) || '0.00' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-card class="orders-card">
      <template #header>
        <div class="table-header">
          <span>订单明细</span>
        </div>
      </template>
      <el-table :data="orders" v-loading="ordersLoading">
        <el-table-column prop="orderNo" label="订单号" width="220" />
        <el-table-column label="会员" width="120">
          <template #default="scope">
            {{ scope.row.member?.name || '散客' }}
          </template>
        </el-table-column>
        <el-table-column label="商品数量" width="100" align="center">
          <template #default="scope">
            {{ scope.row.items?.length || 0 }} 件
          </template>
        </el-table-column>
        <el-table-column label="订单金额" width="120" align="right">
          <template #default="scope">
            ¥{{ scope.row.totalAmount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="折扣金额" width="120" align="right">
          <template #default="scope">
            <span v-if="scope.row.discountAmount > 0" class="discount">
              -¥{{ scope.row.discountAmount?.toFixed(2) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="120" align="right">
          <template #default="scope">
            <span class="paid">¥{{ scope.row.actualPaid?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="100" align="center">
          <template #default="scope">
            {{ getPaymentLabel(scope.row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getOrderStatusTag(scope.row.status)">
              {{ getOrderStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Download, Money, List, DataLine
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import * as XLSX from 'xlsx'
import request from '../utils/request'

const period = ref('day')
const trendPeriod = ref('week')

const stats = ref({
  totalSales: 0,
  orderCount: 0,
  avgOrderValue: 0
})

const topProducts = ref([])
const topProductsLoading = ref(false)

const orders = ref([])
const ordersLoading = ref(false)

const trendChartRef = ref(null)
let trendChart = null

const fetchStats = async () => {
  try {
    const res = await request.get('/sales-report/stats', {
      params: { period: period.value }
    })
    stats.value = res
  } catch (error) {
    console.error('获取销售统计失败:', error)
  }
}

const fetchTopProducts = async () => {
  topProductsLoading.value = true
  try {
    const res = await request.get('/sales-report/top-products', {
      params: { limit: 10 }
    })
    topProducts.value = res
  } catch (error) {
    console.error('获取热销商品失败:', error)
  } finally {
    topProductsLoading.value = false
  }
}

const fetchOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await request.get('/sales-report/export', {
      params: { period: period.value }
    })
    orders.value = res
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    ordersLoading.value = false
  }
}

const fetchTrendData = async () => {
  try {
    const res = await request.get('/sales-report/trend', {
      params: { period: trendPeriod.value }
    })
    renderTrendChart(res)
  } catch (error) {
    console.error('获取趋势数据失败:', error)
  }
}

const fetchData = () => {
  fetchStats()
  fetchOrders()
}

const renderTrendChart = (data) => {
  if (!trendChartRef.value) return
  
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['销售额', '订单数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.labels || []
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLabel: {
          formatter: '¥{value}'
        }
      },
      {
        type: 'value',
        name: '订单数'
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        yAxisIndex: 0,
        itemStyle: {
          color: '#409eff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        data: data.sales || []
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        itemStyle: {
          color: '#67c23a'
        },
        data: data.orders || []
      }
    ]
  }
  
  trendChart.setOption(option)
}

const getRankTag = (rank) => {
  if (rank === 1) return 'danger'
  if (rank === 2) return 'warning'
  if (rank === 3) return ''
  return 'info'
}

const getPaymentLabel = (method) => {
  const labels = {
    'CASH': '现金',
    'ALIPAY': '支付宝',
    'WECHAT': '微信',
    'CARD': '银行卡'
  }
  return labels[method] || method
}

const getOrderStatusLabel = (status) => {
  const labels = {
    'PENDING': '待支付',
    'PAID': '已支付',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REFUNDED': '已退款'
  }
  return labels[status] || status
}

const getOrderStatusTag = (status) => {
  const tags = {
    'PENDING': 'warning',
    'PAID': 'success',
    'COMPLETED': 'success',
    'CANCELLED': 'info',
    'REFUNDED': 'danger'
  }
  return tags[status] || 'info'
}

const exportData = () => {
  if (orders.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  
  const exportData = orders.value.map((order, index) => ({
    '序号': index + 1,
    '订单号': order.orderNo,
    '会员': order.member?.name || '散客',
    '商品数量': order.items?.length || 0,
    '订单金额': order.totalAmount?.toFixed(2),
    '折扣金额': order.discountAmount?.toFixed(2) || '0.00',
    '实付金额': order.actualPaid?.toFixed(2),
    '支付方式': getPaymentLabel(order.paymentMethod),
    '状态': getOrderStatusLabel(order.status),
    '下单时间': order.createdAt
  }))
  
  const worksheet = XLSX.utils.json_to_sheet(exportData)
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, '订单明细')
  
  const periodLabel = {
    'day': '今日',
    'week': '本周',
    'month': '本月'
  }
  
  const fileName = `订单明细_${periodLabel[period.value]}_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.xlsx`
  XLSX.writeFile(workbook, fileName)
  ElMessage.success('导出成功')
}

const exportTopProducts = () => {
  if (topProducts.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }
  
  const exportData = topProducts.value.map((product, index) => ({
    '排名': index + 1,
    '商品名称': product.productName,
    '销量': product.quantity,
    '销售额': product.revenue?.toFixed(2) || '0.00'
  }))
  
  const worksheet = XLSX.utils.json_to_sheet(exportData)
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, '热销商品TOP10')
  
  const fileName = `热销商品TOP10_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.xlsx`
  XLSX.writeFile(workbook, fileName)
  ElMessage.success('导出成功')
}

const handleResize = () => {
  if (trendChart) {
    trendChart.resize()
  }
}

onMounted(() => {
  fetchData()
  fetchTopProducts()
  nextTick(() => {
    fetchTrendData()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose()
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.sales-report {
  padding: 0;
}

.period-card {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-right: 20px;
}

.stat-icon.sales {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon.orders {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon.avg {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  width: 100%;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.orders-card {
  margin-bottom: 20px;
}

.table-header {
  font-weight: bold;
}

.quantity {
  color: #409eff;
  font-weight: bold;
}

.revenue {
  color: #f56c6c;
  font-weight: bold;
}

.discount {
  color: #67c23a;
}

.paid {
  color: #303133;
  font-weight: bold;
}
</style>
