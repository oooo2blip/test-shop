<template>
  <div class="notifications">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-radio-group v-model="searchForm.status" @change="handleSearch">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="UNREAD">未读
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="badge" />
            </el-radio-button>
            <el-radio-button value="READ">已读</el-radio-button>
            <el-radio-button value="ARCHIVED">已归档</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.type"
            placeholder="全部类型"
            clearable
            @change="handleSearch"
          >
            <el-option label="库存预警" value="LOW_STOCK" />
            <el-option label="新订单提醒" value="NEW_ORDER" />
            <el-option label="订单完成提醒" value="ORDER_COMPLETED" />
            <el-option label="会员生日提醒" value="MEMBER_BIRTHDAY" />
            <el-option label="促销活动开始" value="PROMOTION_START" />
            <el-option label="系统通知" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="markAllAsRead" :disabled="unreadCount === 0">
            全部标记已读
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card">
      <div v-loading="loading" class="notification-list">
        <div
          v-for="notification in notifications"
          :key="notification.id"
          class="notification-item"
          :class="{ 'is-unread': notification.status === 'UNREAD' }"
          @click="handleRead(notification)"
        >
          <div class="notification-icon" :class="getIconClass(notification.type)">
            <el-icon :size="20">
              <component :is="getIcon(notification.type)" />
            </el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-header">
              <span class="notification-title">{{ notification.title }}</span>
              <span class="notification-time">{{ formatDate(notification.createdAt) }}</span>
            </div>
            <div class="notification-body">{{ notification.content }}</div>
          </div>
          <div class="notification-actions">
            <el-button
              v-if="notification.status === 'UNREAD'"
              type="primary"
              link
              size="small"
              @click.stop="handleMarkAsRead(notification)"
            >
              标记已读
            </el-button>
            <el-button
              type="info"
              link
              size="small"
              @click.stop="handleArchive(notification)"
            >
              归档
            </el-button>
          </div>
        </div>
        
        <el-empty v-if="notifications.length === 0" description="暂无通知" />
      </div>
    </el-card>
    
    <el-dialog v-model="detailDialogVisible" title="通知详情" width="500px">
      <div v-if="currentNotification" class="notification-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="标题">{{ currentNotification.title }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag :type="getTypeClass(currentNotification.type)">
              {{ getTypeText(currentNotification.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusClass(currentNotification.status)">
              {{ getStatusText(currentNotification.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="内容">
            {{ currentNotification.content }}
          </el-descriptions-item>
          <el-descriptions-item label="关联链接">
            <el-link v-if="currentNotification.link" type="primary" @click="handleLinkClick">
              {{ currentNotification.link }}
            </el-link>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="接收时间">
            {{ formatDate(currentNotification.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="阅读时间">
            {{ currentNotification.readAt ? formatDate(currentNotification.readAt) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Warning, ShoppingCart, CircleCheck, BirthdayCake, Discount, Bell
} from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const detailDialogVisible = ref(false)
const currentNotification = ref(null)

const searchForm = reactive({
  status: '',
  type: null
})

const typeMap = {
  'LOW_STOCK': { text: '库存预警', type: 'danger', icon: Warning },
  'NEW_ORDER': { text: '新订单提醒', type: 'success', icon: ShoppingCart },
  'ORDER_COMPLETED': { text: '订单完成提醒', type: 'success', icon: CircleCheck },
  'MEMBER_BIRTHDAY': { text: '会员生日提醒', type: 'primary', icon: BirthdayCake },
  'PROMOTION_START': { text: '促销活动开始', type: 'warning', icon: Discount },
  'SYSTEM': { text: '系统通知', type: 'info', icon: Bell },
  'OTHER': { text: '其他通知', type: 'info', icon: Bell }
}

const statusMap = {
  'UNREAD': { text: '未读', type: 'danger' },
  'READ': { text: '已读', type: 'info' },
  'ARCHIVED': { text: '已归档', type: 'info' }
}

const getTypeText = (type) => typeMap[type]?.text || type
const getTypeClass = (type) => typeMap[type]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || status
const getStatusClass = (status) => statusMap[status]?.type || 'info'

const getIcon = (type) => typeMap[type]?.icon || Bell

const getIconClass = (type) => {
  const typeClass = getTypeClass(type)
  return `icon-${typeClass}`
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const fetchUnreadCount = async () => {
  try {
    const res = await request.get('/notifications/unread-count')
    unreadCount.value = res.count || 0
  } catch (error) {
    console.error('获取未读数量失败:', error)
  }
}

const fetchNotifications = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.type) params.type = searchForm.type
    
    const res = await request.get('/notifications', { params })
    notifications.value = res
  } catch (error) {
    console.error('获取通知列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchNotifications()
}

const handleRead = (notification) => {
  currentNotification.value = notification
  detailDialogVisible.value = true
  
  if (notification.status === 'UNREAD') {
    handleMarkAsRead(notification)
  }
}

const handleMarkAsRead = async (notification) => {
  try {
    await request.put(`/notifications/${notification.id}/read`)
    notification.status = 'READ'
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

const markAllAsRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有未读通知标记为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put('/notifications/read-all')
    ElMessage.success('已全部标记为已读')
    unreadCount.value = 0
    fetchNotifications()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('标记已读失败:', error)
    }
  }
}

const handleArchive = async (notification) => {
  try {
    await ElMessageBox.confirm('确定要归档该通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/notifications/${notification.id}/archive`)
    ElMessage.success('归档成功')
    fetchNotifications()
    fetchUnreadCount()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归档失败:', error)
    }
  }
}

const handleLinkClick = () => {
  if (currentNotification.value?.link) {
    ElMessage.info('链接跳转功能开发中')
  }
}

onMounted(() => {
  fetchUnreadCount()
  fetchNotifications()
})
</script>

<style scoped>
.notifications {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.badge {
  margin-left: 8px;
}

.list-card {
  margin-bottom: 20px;
}

.notification-list {
  min-height: 400px;
}

.notification-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.is-unread {
  background-color: #f0f9eb;
}

.notification-item.is-unread:hover {
  background-color: #e1f3d8;
}

.notification-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.notification-icon.icon-danger {
  background-color: #fef0f0;
  color: #f56c6c;
}

.notification-icon.icon-success {
  background-color: #f0f9eb;
  color: #67c23a;
}

.notification-icon.icon-warning {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.notification-icon.icon-primary {
  background-color: #ecf5ff;
  color: #409eff;
}

.notification-icon.icon-info {
  background-color: #f4f4f5;
  color: #909399;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-body {
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  margin-left: 16px;
  flex-shrink: 0;
}

.notification-detail {
  padding: 10px;
}
</style>
