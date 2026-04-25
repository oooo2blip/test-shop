<template>
  <div class="promotions">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="促销名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.type"
            placeholder="全部类型"
            clearable
          >
            <el-option label="满减" value="FULL_REDUCTION" />
            <el-option label="限时特价" value="TIME_LIMITED_SPECIAL" />
            <el-option label="优惠券" value="COUPON" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
          >
            <el-option label="草稿" value="DRAFT" />
            <el-option label="进行中" value="ACTIVE" />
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
          <span>促销活动列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建促销
          </el-button>
        </div>
      </template>
      
      <el-table :data="promotions" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="促销名称" />
        <el-table-column label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠内容" min-width="200">
          <template #default="scope">
            <span v-if="scope.row.type === 'FULL_REDUCTION'">
              满{{ scope.row.minAmount }}元减{{ scope.row.discountAmount }}元
            </span>
            <span v-else-if="scope.row.type === 'TIME_LIMITED_SPECIAL'">
              特价{{ scope.row.specialPrice }}元
            </span>
            <span v-else-if="scope.row.type === 'COUPON'">
              <span v-if="scope.row.discountAmount">减{{ scope.row.discountAmount }}元</span>
              <span v-else>{{ scope.row.discountPercentage }}折</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column label="使用限制" width="150">
          <template #default="scope">
            <span v-if="scope.row.minAmount">满{{ scope.row.minAmount }}元可用</span>
            <span v-else>无限制</span>
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="280">
          <template #default="scope">
            {{ formatDate(scope.row.startTime) }} ~ {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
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
              @click="handleActivate(scope.row)"
            >
              激活
            </el-button>
            <el-button
              v-if="scope.row.status === 'ACTIVE'"
              type="danger"
              link
              @click="handleDeactivate(scope.row)"
            >
              停用
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="促销名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入促销名称" />
        </el-form-item>
        <el-form-item label="促销类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="FULL_REDUCTION">满减</el-radio>
            <el-radio value="TIME_LIMITED_SPECIAL">限时特价</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <template v-if="form.type === 'FULL_REDUCTION'">
          <el-form-item label="满减金额" prop="minAmount">
            <el-input-number
              v-model="form.minAmount"
              :min="0"
              :precision="2"
              placeholder="满X元"
            />
            <span style="margin-left: 10px;">元</span>
          </el-form-item>
          <el-form-item label="优惠金额" prop="discountAmount">
            <el-input-number
              v-model="form.discountAmount"
              :min="0"
              :precision="2"
              placeholder="减Y元"
            />
            <span style="margin-left: 10px;">元</span>
          </el-form-item>
        </template>
        
        <template v-if="form.type === 'TIME_LIMITED_SPECIAL'">
          <el-form-item label="特价" prop="specialPrice">
            <el-input-number
              v-model="form.specialPrice"
              :min="0"
              :precision="2"
              placeholder="请输入特价"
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
        </template>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="最大使用次数">
          <el-input-number
            v-model="form.maxUses"
            :min="0"
            placeholder="0表示不限制"
          />
          <span style="margin-left: 10px;">次（0表示不限制）</span>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const promotions = ref([])
const products = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建促销')
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  keyword: '',
  type: null,
  status: null
})

const form = reactive({
  id: null,
  name: '',
  type: 'FULL_REDUCTION',
  minAmount: null,
  discountAmount: null,
  specialPrice: null,
  startTime: null,
  endTime: null,
  maxUses: 0,
  productIds: [],
  remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入促销名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择促销类型', trigger: 'change' }]
}

const typeMap = {
  'FULL_REDUCTION': { text: '满减', type: 'primary' },
  'TIME_LIMITED_SPECIAL': { text: '限时特价', type: 'success' },
  'COUPON': { text: '优惠券', type: 'warning' }
}

const statusMap = {
  'DRAFT': { text: '草稿', type: 'info' },
  'ACTIVE': { text: '进行中', type: 'success' },
  'EXPIRED': { text: '已过期', type: 'info' },
  'CANCELLED': { text: '已取消', type: 'info' }
}

const getTypeText = (type) => typeMap[type]?.text || type
const getTypeType = (type) => typeMap[type]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const fetchProducts = async () => {
  try {
    const res = await request.get('/products', { params: { status: 'ACTIVE' } })
    products.value = res
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const fetchPromotions = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.type) params.type = searchForm.type
    if (searchForm.status) params.status = searchForm.status
    
    const res = await request.get('/promotions', { params })
    promotions.value = res
  } catch (error) {
    console.error('获取促销活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchPromotions()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = null
  searchForm.status = null
  fetchPromotions()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新建促销'
  form.id = null
  form.name = ''
  form.type = 'FULL_REDUCTION'
  form.minAmount = null
  form.discountAmount = null
  form.specialPrice = null
  form.startTime = null
  form.endTime = null
  form.maxUses = 0
  form.productIds = []
  form.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑促销'
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.minAmount = row.minAmount
  form.discountAmount = row.discountAmount
  form.specialPrice = row.specialPrice
  form.startTime = row.startTime ? new Date(row.startTime) : null
  form.endTime = row.endTime ? new Date(row.endTime) : null
  form.maxUses = row.maxUses || 0
  form.productIds = row.products?.map(p => p.id) || []
  form.remark = row.remark
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          name: form.name,
          type: form.type,
          startTime: form.startTime,
          endTime: form.endTime,
          minAmount: form.minAmount,
          discountAmount: form.discountAmount,
          specialPrice: form.specialPrice,
          maxUses: form.maxUses,
          productIds: form.productIds,
          remark: form.remark
        }
        
        if (isEdit.value) {
          await request.put(`/promotions/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/promotions', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchPromotions()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleActivate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要激活该促销活动吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/promotions/${row.id}/activate`)
    ElMessage.success('激活成功')
    fetchPromotions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('激活失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

const handleDeactivate = async (row) => {
  try {
    await ElMessageBox.confirm('确定要停用该促销活动吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/promotions/${row.id}/deactivate`)
    ElMessage.success('停用成功')
    fetchPromotions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('停用失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchProducts()
  fetchPromotions()
})
</script>

<style scoped>
.promotions {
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
</style>
