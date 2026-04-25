<template>
  <div class="dashboard">
    <h2 class="page-title">仪表盘</h2>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-card class="stat-card today-orders">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayOrdersCount }}</div>
              <div class="stat-label">今日订单数</div>
            </div>
            <el-icon class="stat-icon"><List /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card today-sales">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.todaySales?.toFixed(2) || '0.00' }}</div>
              <div class="stat-label">今日销售额</div>
            </div>
            <el-icon class="stat-icon"><Money /></el-icon>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card low-stock">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ stats.lowStockProductsCount }}</div>
              <div class="stat-label">库存预警</div>
            </div>
            <el-icon class="stat-icon"><Warning /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card v-if="stats.lowStockProducts?.length > 0" class="low-stock-table">
      <template #header>
        <span>库存预警商品</span>
      </template>
      <el-table :data="stats.lowStockProducts" style="width: 100%">
        <el-table-column prop="name" label="商品名称" />
        <el-table-column prop="stock" label="当前库存" />
        <el-table-column prop="minStock" label="最低库存" />
        <el-table-column label="状态">
          <template #default="scope">
            <el-tag type="danger">库存不足</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { List, Money, Warning } from '@element-plus/icons-vue'
import request from '../utils/request'

const stats = ref({
  todayOrdersCount: 0,
  todaySales: 0,
  lowStockProductsCount: 0,
  lowStockProducts: []
})

const fetchStats = async () => {
  try {
    const res = await request.get('/dashboard/stats')
    stats.value = res
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  text-align: left;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.stat-icon {
  font-size: 48px;
  color: rgba(255, 255, 255, 0.3);
}

.today-orders {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.today-orders .stat-value,
.today-orders .stat-label {
  color: white;
}

.today-sales {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.today-sales .stat-value,
.today-sales .stat-label {
  color: white;
}

.low-stock {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.low-stock .stat-value,
.low-stock .stat-label {
  color: white;
}

.low-stock-table {
  margin-top: 20px;
}
</style>
