<template>
  <div class="operation-logs">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="操作人/模块/描述"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select
            v-model="searchForm.operationType"
            placeholder="全部类型"
            clearable
          >
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
            <el-option label="新增" value="CREATE" />
            <el-option label="修改" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="查询" value="QUERY" />
            <el-option label="导入" value="IMPORT" />
            <el-option label="导出" value="EXPORT" />
            <el-option label="审批" value="APPROVE" />
            <el-option label="拒绝" value="REJECT" />
            <el-option label="取消" value="CANCEL" />
            <el-option label="入库" value="RECEIVE" />
            <el-option label="收银" value="CHECKOUT" />
          </el-select>
        </el-form-item>
        <el-form-item label="模块">
          <el-select
            v-model="searchForm.module"
            placeholder="全部模块"
            clearable
          >
            <el-option label="用户管理" value="user" />
            <el-option label="商品管理" value="product" />
            <el-option label="订单管理" value="order" />
            <el-option label="会员管理" value="member" />
            <el-option label="采购管理" value="purchase" />
            <el-option label="促销管理" value="promotion" />
            <el-option label="系统设置" value="system" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="searchForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="searchForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
          />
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
          <span>操作日志</span>
          <el-button type="primary" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </template>
      
      <el-table :data="logs" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="realName" label="操作人" width="100">
          <template #default="scope">
            {{ scope.row.realName || scope.row.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作类型" width="100">
          <template #default="scope">
            <el-tag :type="getOperationType(scope.row.operationType)">
              {{ getOperationText(scope.row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="请求方法" width="80">
          <template #default="scope">
            <el-tag :type="getRequestType(scope.row.requestMethod)" size="small">
              {{ scope.row.requestMethod || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="150" show-overflow-tooltip />
        <el-table-column label="执行状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.success ? 'success' : 'danger'" size="small">
              {{ scope.row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="执行时间" width="100">
          <template #default="scope">
            <span>{{ scope.row.executionTime ? scope.row.executionTime + 'ms' : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="clientIp" label="客户端IP" width="120" />
        <el-table-column prop="createdAt" label="操作时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleViewDetail(scope.row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="detailDialogVisible" title="日志详情" width="800px">
      <div v-if="currentLog" class="log-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="操作人">
            {{ currentLog.realName || currentLog.username || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationType(currentLog.operationType)">
              {{ getOperationText(currentLog.operationType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="模块">{{ currentLog.module || '-' }}</el-descriptions-item>
          <el-descriptions-item label="描述">{{ currentLog.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">
            <el-tag :type="getRequestType(currentLog.requestMethod)" size="small">
              {{ currentLog.requestMethod || '-' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="请求URL">{{ currentLog.requestUrl || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户端IP">{{ currentLog.clientIp || '-' }}</el-descriptions-item>
          <el-descriptions-item label="浏览器信息">
            {{ currentLog.userAgent || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="执行状态">
            <el-tag :type="currentLog.success ? 'success' : 'danger'">
              {{ currentLog.success ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="执行时间">
            {{ currentLog.executionTime ? currentLog.executionTime + 'ms' : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="操作时间" :span="2">
            {{ formatDate(currentLog.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div v-if="currentLog.requestParams" class="detail-section">
          <h4>请求参数</h4>
          <el-input
            type="textarea"
            :rows="4"
            :model-value="formatJson(currentLog.requestParams)"
            readonly
          />
        </div>
        
        <div v-if="currentLog.responseResult" class="detail-section">
          <h4>响应结果</h4>
          <el-input
            type="textarea"
            :rows="4"
            :model-value="formatJson(currentLog.responseResult)"
            readonly
          />
        </div>
        
        <div v-if="currentLog.errorMessage" class="detail-section">
          <h4>错误信息</h4>
          <el-input
            type="textarea"
            :rows="3"
            :model-value="currentLog.errorMessage"
            readonly
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const logs = ref([])
const detailDialogVisible = ref(false)
const currentLog = ref(null)

const searchForm = reactive({
  keyword: '',
  operationType: null,
  module: null,
  startTime: null,
  endTime: null
})

const operationTypeMap = {
  'LOGIN': { text: '登录', type: 'primary' },
  'LOGOUT': { text: '登出', type: 'info' },
  'CREATE': { text: '新增', type: 'success' },
  'UPDATE': { text: '修改', type: 'warning' },
  'DELETE': { text: '删除', type: 'danger' },
  'QUERY': { text: '查询', type: 'info' },
  'IMPORT': { text: '导入', type: 'primary' },
  'EXPORT': { text: '导出', type: 'primary' },
  'APPROVE': { text: '审批', type: 'success' },
  'REJECT': { text: '拒绝', type: 'danger' },
  'CANCEL': { text: '取消', type: 'info' },
  'RECEIVE': { text: '入库', type: 'success' },
  'CHECKOUT': { text: '收银', type: 'primary' },
  'OTHER': { text: '其他', type: 'info' }
}

const requestMethodMap = {
  'GET': 'info',
  'POST': 'success',
  'PUT': 'warning',
  'DELETE': 'danger',
  'PATCH': 'primary'
}

const getOperationText = (type) => operationTypeMap[type]?.text || type
const getOperationType = (type) => operationTypeMap[type]?.type || 'info'
const getRequestType = (method) => requestMethodMap[method] || 'info'

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const formatJson = (jsonStr) => {
  try {
    return JSON.stringify(JSON.parse(jsonStr), null, 2)
  } catch {
    return jsonStr
  }
}

const fetchLogs = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.operationType) params.operationType = searchForm.operationType
    if (searchForm.module) params.module = searchForm.module
    if (searchForm.startTime) params.startTime = searchForm.startTime.toISOString()
    if (searchForm.endTime) params.endTime = searchForm.endTime.toISOString()
    
    const res = await request.get('/operation-logs', { params })
    logs.value = res
  } catch (error) {
    console.error('获取操作日志列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchLogs()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.operationType = null
  searchForm.module = null
  searchForm.startTime = null
  searchForm.endTime = null
  fetchLogs()
}

const handleViewDetail = (row) => {
  currentLog.value = row
  detailDialogVisible.value = true
}

const handleExport = () => {
  ElMessage.info('导出功能开发中')
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.operation-logs {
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

.log-detail {
  padding: 10px;
}

.detail-section {
  margin-top: 20px;
}

.detail-section h4 {
  margin-bottom: 10px;
  color: #606266;
}
</style>
