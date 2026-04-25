<template>
  <div class="coupons">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="优惠券名称/优惠码"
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
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="已使用" value="USED" />
            <el-option label="已过期" value="EXPIRED" />
            <el-option label="已取消" value="CANCELLED" />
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
          <span>优惠券列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建优惠券
          </el-button>
        </div>
      </template>
      
      <el-table :data="coupons" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="优惠券名称" />
        <el-table-column prop="code" label="优惠码" width="150" />
        <el-table-column label="优惠类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.discountAmount ? 'primary' : 'success'">
              {{ scope.row.discountAmount ? '金额' : '折扣' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠内容" width="150">
          <template #default="scope">
            <span v-if="scope.row.discountAmount">
              减{{ scope.row.discountAmount }}元
            </span>
            <span v-else>
              {{ scope.row.discountPercentage }}折
            </span>
          </template>
        </el-table-column>
        <el-table-column label="使用条件" width="120">
          <template #default="scope">
            <span v-if="scope.row.minAmount">满{{ scope.row.minAmount }}元可用</span>
            <span v-else>无门槛</span>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="280">
          <template #default="scope">
            {{ formatDate(scope.row.startTime) }} ~ {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="使用情况" width="150">
          <template #default="scope">
            {{ scope.row.usedQuantity || 0 }} / {{ scope.row.totalQuantity || '不限' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'AVAILABLE'"
              type="primary"
              link
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="scope.row.status === 'AVAILABLE'"
              type="danger"
              link
              @click="handleDeactivate(scope.row)"
            >
              停用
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠码">
          <el-input v-model="form.code" placeholder="不填则自动生成" clearable />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">（不填则自动生成）</span>
        </el-form-item>
        <el-form-item label="优惠类型">
          <el-radio-group v-model="discountType">
            <el-radio value="amount">金额</el-radio>
            <el-radio value="percentage">折扣</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="discountType === 'amount'" label="优惠金额" prop="discountAmount">
          <el-input-number
            v-model="form.discountAmount"
            :min="0"
            :precision="2"
            placeholder="请输入优惠金额"
          />
          <span style="margin-left: 10px;">元</span>
        </el-form-item>
        
        <el-form-item v-if="discountType === 'percentage'" label="折扣比例" prop="discountPercentage">
          <el-input-number
            v-model="form.discountPercentage"
            :min="0"
            :max="10"
            :precision="1"
            placeholder="请输入折扣（如8.5表示8.5折）"
          />
          <span style="margin-left: 10px;">折（如8.5表示8.5折）</span>
        </el-form-item>
        
        <el-form-item label="最低消费">
          <el-input-number
            v-model="form.minAmount"
            :min="0"
            :precision="2"
            placeholder="0表示无门槛"
          />
          <span style="margin-left: 10px;">元（0表示无门槛）</span>
        </el-form-item>
        <el-form-item label="发行数量">
          <el-input-number
            v-model="form.totalQuantity"
            :min="0"
            placeholder="0表示不限量"
          />
          <span style="margin-left: 10px;">张（0表示不限量）</span>
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number
            v-model="form.perUserLimit"
            :min="0"
            placeholder="0表示不限制"
          />
          <span style="margin-left: 10px;">张（0表示不限制）</span>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="适用商品">
          <el-select
            v-model="form.productIds"
            multiple
            filterable
            placeholder="选择适用商品（不选则全部适用）"
            style="width: 100%"
          >
            <el-option
              v-for="product in products"
              :key="product.id"
              :label="product.name"
              :value="product.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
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
import { Plus } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const coupons = ref([])
const products = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建优惠券')
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  keyword: '',
  status: null
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const discountType = ref('amount')

const form = reactive({
  id: null,
  name: '',
  code: '',
  discountAmount: null,
  discountPercentage: null,
  minAmount: 0,
  totalQuantity: 0,
  perUserLimit: 0,
  startTime: null,
  endTime: null,
  productIds: [],
  remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }]
}

const statusMap = {
  'AVAILABLE': { text: '可用', type: 'success' },
  'USED': { text: '已使用', type: 'info' },
  'EXPIRED': { text: '已过期', type: 'info' },
  'CANCELLED': { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const fetchProducts = async () => {
  try {
    const res = await request.get('/products/all', { params: { status: 'ACTIVE' } })
    products.value = res
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const fetchCoupons = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page - 1,
      size: pagination.size
    }
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.status) params.status = searchForm.status
    
    const res = await request.get('/coupons', { params })
    coupons.value = res.list || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('获取优惠券列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  fetchCoupons()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  fetchCoupons()
}

const handleSearch = () => {
  pagination.page = 1
  fetchCoupons()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = null
  pagination.page = 1
  fetchCoupons()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新建优惠券'
  form.id = null
  form.name = ''
  form.code = ''
  form.discountAmount = null
  form.discountPercentage = null
  form.minAmount = 0
  form.totalQuantity = 0
  form.perUserLimit = 0
  form.startTime = null
  form.endTime = null
  form.productIds = []
  form.remark = ''
  discountType.value = 'amount'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑优惠券'
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.discountAmount = row.discountAmount
  form.discountPercentage = row.discountPercentage
  form.minAmount = row.minAmount || 0
  form.totalQuantity = row.totalQuantity || 0
  form.perUserLimit = row.perUserLimit || 0
  form.startTime = row.startTime ? new Date(row.startTime) : null
  form.endTime = row.endTime ? new Date(row.endTime) : null
  form.productIds = row.products?.map(p => p.id) || []
  form.remark = row.remark
  discountType.value = row.discountAmount ? 'amount' : 'percentage'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (discountType.value === 'amount' && !form.discountAmount) {
        ElMessage.warning('请输入优惠金额')
        return
      }
      if (discountType.value === 'percentage' && !form.discountPercentage) {
        ElMessage.warning('请输入折扣比例')
        return
      }
      
      try {
        const data = {
          name: form.name,
          code: form.code || null,
          discountAmount: discountType.value === 'amount' ? form.discountAmount : null,
          discountPercentage: discountType.value === 'percentage' ? form.discountPercentage : null,
          minAmount: form.minAmount,
          totalQuantity: form.totalQuantity,
          perUserLimit: form.perUserLimit,
          startTime: form.startTime,
          endTime: form.endTime,
          productIds: form.productIds,
          remark: form.remark
        }
        
        if (isEdit.value) {
          await request.put(`/coupons/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/coupons', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchCoupons()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleDeactivate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要停用该优惠券吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/coupons/${row.id}/deactivate`)
    ElMessage.success('停用成功')
    fetchCoupons()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('停用失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchProducts()
  fetchCoupons()
})
</script>

<style scoped>
.coupons {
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

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
