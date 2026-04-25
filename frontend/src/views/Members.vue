<template>
  <div class="members">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="姓名/手机号"
            clearable
            @keyup.enter="handleSearch"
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
          <span>会员列表</span>
          <el-button type="primary" @click="openAddDialog">
            <el-icon><Plus /></el-icon>
            注册会员
          </el-button>
        </div>
      </template>
      
      <el-table :data="members" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="level" label="等级" width="100">
          <template #default="scope">
            <el-tag :type="getLevelTag(scope.row.level)">
              {{ getLevelLabel(scope.row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="120">
          <template #default="scope">
            <span class="points">{{ scope.row.points }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180" />
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="openEditDialog(scope.row)">
              编辑
            </el-button>
            <el-button type="warning" link @click="openPointsDialog(scope.row)">
              积分调整
            </el-button>
            <el-button type="info" link @click="viewPointsHistory(scope.row)">
              积分历史
            </el-button>
            <el-button type="success" link @click="viewOrders(scope.row)">
              消费历史
            </el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">
              删除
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

    <el-dialog
      v-model="addDialogVisible"
      title="注册会员"
      width="500px"
    >
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitting">
          确认注册
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="editDialogVisible"
      title="编辑会员"
      width="500px"
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="等级">
          <el-select v-model="editForm.level" style="width: 100%">
            <el-option label="普通会员" :value="1" />
            <el-option label="银卡会员" :value="2" />
            <el-option label="金卡会员" :value="3" />
            <el-option label="钻石会员" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">
          确认修改
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="pointsDialogVisible"
      title="积分调整"
      width="550px"
    >
      <el-card class="points-info-card" shadow="never">
        <div class="points-info-row">
          <div class="points-info-item">
            <div class="points-info-label">会员姓名</div>
            <div class="points-info-value">{{ currentMember?.name }}</div>
          </div>
          <div class="points-info-item">
            <div class="points-info-label">当前积分</div>
            <div class="points-info-value current">{{ currentMember?.points || 0 }}</div>
          </div>
        </div>
        <div class="points-info-row adjust-row">
          <div class="points-info-item">
            <div class="points-info-label">调整积分</div>
            <div class="points-info-value" :class="pointsForm.points >= 0 ? 'add' : 'sub'">
              {{ pointsForm.points >= 0 ? '+' : '' }}{{ pointsForm.points }}
            </div>
          </div>
          <div class="points-info-item">
            <div class="points-info-label">调整后积分</div>
            <div class="points-info-value after">{{ adjustedPoints }}</div>
          </div>
        </div>
      </el-card>

      <el-form :model="pointsForm" label-width="100px" style="margin-top: 20px">
        <el-form-item label="调整积分">
          <div class="points-adjust-input">
            <el-input-number 
              v-model="pointsForm.points" 
              :min="-99999" 
              :max="99999"
              size="large"
              controls-position="right"
            />
          </div>
          <div class="quick-buttons">
            <span class="quick-label">快速调整：</span>
            <div class="quick-add">
              <el-button size="small" @click="quickAddPoints(10)">+10</el-button>
              <el-button size="small" @click="quickAddPoints(50)">+50</el-button>
              <el-button size="small" @click="quickAddPoints(100)">+100</el-button>
              <el-button size="small" @click="quickAddPoints(500)">+500</el-button>
              <el-button size="small" @click="quickAddPoints(1000)">+1000</el-button>
            </div>
            <div class="quick-sub" style="margin-top: 8px">
              <el-button size="small" @click="quickSubPoints(10)">-10</el-button>
              <el-button size="small" @click="quickSubPoints(50)">-50</el-button>
              <el-button size="small" @click="quickSubPoints(100)">-100</el-button>
              <el-button size="small" @click="quickSubPoints(500)">-500</el-button>
              <el-button size="small" @click="quickSubPoints(1000)">-1000</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="调整原因">
          <el-select v-model="pointsForm.reason" placeholder="请选择或输入调整原因" style="width: 300px">
            <el-option label="消费获得" value="消费获得" />
            <el-option label="积分兑换" value="积分兑换" />
            <el-option label="积分抵扣" value="积分抵扣" />
            <el-option label="活动赠送" value="活动赠送" />
            <el-option label="手动调整" value="手动调整" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注说明">
          <el-input
            v-model="pointsForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注说明（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPointsAdjust" :loading="submitting">
          确认调整
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="ordersDialogVisible"
      :title="`${currentMember?.name} - 消费历史`"
      width="800px"
    >
      <el-table :data="memberOrders" v-loading="ordersLoading">
        <el-table-column prop="orderNo" label="订单号" width="220" />
        <el-table-column label="商品数量" width="100">
          <template #default="scope">
            {{ scope.row.items?.length || 0 }} 件
          </template>
        </el-table-column>
        <el-table-column label="订单金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount?.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.actualPaid?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="支付方式" width="100">
          <template #default="scope">
            {{ getPaymentLabel(scope.row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getOrderStatusTag(scope.row.status)">
              {{ getOrderStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
      </el-table>
    </el-dialog>

    <el-dialog
      v-model="pointsHistoryDialogVisible"
      :title="`${currentMember?.name} - 积分历史`"
      width="700px"
    >
      <el-table :data="pointsHistory" v-loading="pointsHistoryLoading">
        <el-table-column prop="points" label="积分变动" width="120">
          <template #default="scope">
            <span :class="scope.row.points > 0 ? 'points-add' : 'points-sub'">
              {{ scope.row.points > 0 ? '+' : '' }}{{ scope.row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="变动原因" />
        <el-table-column label="操作员" width="120">
          <template #default="scope">
            {{ scope.row.user?.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()

const loading = ref(false)
const members = ref([])

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  name: '',
  phone: ''
})
const addRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const editDialogVisible = ref(false)
const editFormRef = ref(null)
const currentMember = ref(null)
const editForm = reactive({
  id: null,
  name: '',
  phone: '',
  level: 1
})
const editRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const pointsDialogVisible = ref(false)
const pointsForm = reactive({
  points: 0,
  reason: '',
  remark: ''
})

const adjustedPoints = computed(() => {
  if (!currentMember.value) return 0
  return currentMember.value.points + pointsForm.points
})

const ordersDialogVisible = ref(false)
const memberOrders = ref([])
const ordersLoading = ref(false)

const pointsHistoryDialogVisible = ref(false)
const pointsHistory = ref([])
const pointsHistoryLoading = ref(false)

const submitting = ref(false)

const fetchMembers = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1,
      size: pagination.size
    }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    
    const res = await request.get('/members', { params })
    members.value = res.list || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取会员列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchMembers()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  fetchMembers()
}

const handleSearch = () => {
  pagination.page = 1
  fetchMembers()
}

const resetSearch = () => {
  searchForm.keyword = ''
  pagination.page = 1
  fetchMembers()
}

const getLevelLabel = (level) => {
  const labels = {
    1: '普通会员',
    2: '银卡会员',
    3: '金卡会员',
    4: '钻石会员'
  }
  return labels[level] || '普通会员'
}

const getLevelTag = (level) => {
  const tags = {
    1: 'info',
    2: '',
    3: 'warning',
    4: 'danger'
  }
  return tags[level] || 'info'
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
    'REFUNDED': '已退款',
    'PARTIALLY_REFUNDED': '部分退款'
  }
  return labels[status] || status
}

const getOrderStatusTag = (status) => {
  const tags = {
    'PENDING': 'warning',
    'PAID': 'success',
    'COMPLETED': 'success',
    'CANCELLED': 'info',
    'REFUNDED': 'danger',
    'PARTIALLY_REFUNDED': 'warning'
  }
  return tags[status] || 'info'
}

const openAddDialog = () => {
  addForm.name = ''
  addForm.phone = ''
  addDialogVisible.value = true
}

const submitAdd = async () => {
  await addFormRef.value.validate()
  submitting.value = true
  try {
    await request.post('/members', addForm)
    ElMessage.success('会员注册成功')
    addDialogVisible.value = false
    fetchMembers()
  } catch (error) {
    console.error('注册会员失败:', error)
  } finally {
    submitting.value = false
  }
}

const openEditDialog = (member) => {
  currentMember.value = member
  editForm.id = member.id
  editForm.name = member.name
  editForm.phone = member.phone
  editForm.level = member.level
  editDialogVisible.value = true
}

const submitEdit = async () => {
  await editFormRef.value.validate()
  submitting.value = true
  try {
    await request.put(`/members/${editForm.id}`, editForm)
    ElMessage.success('会员信息修改成功')
    editDialogVisible.value = false
    fetchMembers()
  } catch (error) {
    console.error('修改会员信息失败:', error)
  } finally {
    submitting.value = false
  }
}

const openPointsDialog = (member) => {
  currentMember.value = member
  pointsForm.points = 0
  pointsForm.reason = ''
  pointsForm.remark = ''
  pointsDialogVisible.value = true
}

const quickAddPoints = (amount) => {
  pointsForm.points += amount
}

const quickSubPoints = (amount) => {
  pointsForm.points -= amount
}

const viewPointsHistory = async (member) => {
  currentMember.value = member
  pointsHistoryDialogVisible.value = true
  pointsHistoryLoading.value = true
  try {
    const res = await request.get(`/members/${member.id}/points-history`)
    pointsHistory.value = res
  } catch (error) {
    console.error('获取积分历史失败:', error)
  } finally {
    pointsHistoryLoading.value = false
  }
}

const submitPointsAdjust = async () => {
  if (!pointsForm.reason) {
    ElMessage.warning('请输入调整原因')
    return
  }
  submitting.value = true
  try {
    await request.post('/members/adjust-points', {
      memberId: currentMember.value.id,
      points: pointsForm.points,
      reason: pointsForm.reason
    })
    ElMessage.success('积分调整成功')
    pointsDialogVisible.value = false
    fetchMembers()
  } catch (error) {
    console.error('积分调整失败:', error)
  } finally {
    submitting.value = false
  }
}

const viewOrders = async (member) => {
  currentMember.value = member
  ordersDialogVisible.value = true
  ordersLoading.value = true
  try {
    const res = await request.get(`/members/${member.id}/orders`)
    memberOrders.value = res
  } catch (error) {
    console.error('获取消费历史失败:', error)
  } finally {
    ordersLoading.value = false
  }
}

const handleDelete = async (member) => {
  try {
    await ElMessageBox.confirm('确定要删除该会员吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/members/${member.id}`)
    ElMessage.success('删除成功')
    fetchMembers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除会员失败:', error)
    }
  }
}

onMounted(() => {
  fetchMembers()
})
</script>

<style scoped>
.members {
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

.points {
  color: #409eff;
  font-weight: bold;
}

.points-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
}

.points-add {
  color: #67c23a;
  font-weight: bold;
}

.points-sub {
  color: #f56c6c;
  font-weight: bold;
}

.points-info-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  padding: 20px;
}

.points-info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.points-info-row:last-child {
  margin-bottom: 0;
}

.points-info-row.adjust-row {
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.points-info-item {
  text-align: center;
  flex: 1;
}

.points-info-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 8px;
}

.points-info-value {
  font-size: 24px;
  font-weight: bold;
  color: white;
}

.points-info-value.current {
  font-size: 28px;
}

.points-info-value.add {
  color: #67c23a;
}

.points-info-value.sub {
  color: #f56c6c;
}

.points-info-value.after {
  color: #f9c851;
  font-size: 28px;
}

.points-adjust-input {
  margin-bottom: 12px;
}

.quick-buttons {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
}

.quick-label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 12px;
  display: block;
}

.quick-add,
.quick-sub {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-add .el-button {
  background-color: #e1f3d8;
  border-color: #e1f3d8;
  color: #67c23a;
}

.quick-add .el-button:hover {
  background-color: #67c23a;
  border-color: #67c23a;
  color: white;
}

.quick-sub .el-button {
  background-color: #fde2e2;
  border-color: #fde2e2;
  color: #f56c6c;
}

.quick-sub .el-button:hover {
  background-color: #f56c6c;
  border-color: #f56c6c;
  color: white;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
