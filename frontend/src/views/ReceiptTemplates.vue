<template>
  <div class="receipt-templates">
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span>小票模板列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建模板
          </el-button>
        </div>
      </template>
      
      <el-table :data="templates" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="模板名称" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="店铺信息" width="200">
          <template #default="scope">
            <div v-if="scope.row.shopName">{{ scope.row.shopName }}</div>
            <div v-if="scope.row.shopPhone">电话：{{ scope.row.shopPhone }}</div>
          </template>
        </el-table-column>
        <el-table-column label="显示选项" width="250">
          <template #default="scope">
            <div class="display-options">
              <el-tag v-if="scope.row.showLogo" size="small" type="info">Logo</el-tag>
              <el-tag v-if="scope.row.showDateTime" size="small" type="info">时间</el-tag>
              <el-tag v-if="scope.row.showOrderNo" size="small" type="info">订单号</el-tag>
              <el-tag v-if="scope.row.showCashier" size="small" type="info">收银员</el-tag>
              <el-tag v-if="scope.row.showMember" size="small" type="info">会员</el-tag>
              <el-tag v-if="scope.row.showDiscount" size="small" type="info">优惠</el-tag>
              <el-tag v-if="scope.row.showPoints" size="small" type="info">积分</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'info'">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
            <el-tag v-if="scope.row.isDefault" type="warning" style="margin-left: 4px;">
              默认
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="info" link @click="handlePreview(scope.row)">
              预览
            </el-button>
            <el-button
              v-if="!scope.row.isDefault"
              type="success"
              link
              @click="handleSetDefault(scope.row)"
            >
              设为默认
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="模板类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="销售单据" value="SALES" />
            <el-option label="采购单据" value="PURCHASE" />
            <el-option label="退货单据" value="RETURN" />
          </el-select>
        </el-form-item>
        
        <el-divider content-position="left">店铺信息</el-divider>
        
        <el-form-item label="店铺名称">
          <el-input v-model="form.shopName" placeholder="请输入店铺名称" />
        </el-form-item>
        <el-form-item label="店铺地址">
          <el-input v-model="form.shopAddress" placeholder="请输入店铺地址" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.shopPhone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-divider content-position="left">头部/底部</el-divider>
        
        <el-form-item label="头部内容">
          <el-input v-model="form.header" type="textarea" :rows="3" placeholder="请输入头部内容" />
        </el-form-item>
        <el-form-item label="底部内容">
          <el-input v-model="form.footer" type="textarea" :rows="3" placeholder="请输入底部内容（如：谢谢惠顾，欢迎下次光临！）" />
        </el-form-item>
        
        <el-divider content-position="left">显示选项</el-divider>
        
        <el-form-item label="显示选项">
          <el-checkbox-group v-model="displayOptions">
            <el-checkbox label="showLogo">显示Logo</el-checkbox>
            <el-checkbox label="showDateTime">显示时间</el-checkbox>
            <el-checkbox label="showOrderNo">显示订单号</el-checkbox>
            <el-checkbox label="showCashier">显示收银员</el-checkbox>
            <el-checkbox label="showMember">显示会员</el-checkbox>
            <el-checkbox label="showDiscount">显示优惠</el-checkbox>
            <el-checkbox label="showPoints">显示积分</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-divider content-position="left">模板内容</el-divider>
        
        <el-form-item label="模板内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="自定义模板内容（使用占位符如：{orderNo}, {items}, {total}等）"
          />
          <div style="margin-top: 8px; color: #909399; font-size: 12px;">
            可用占位符：{orderNo} 订单号, {dateTime} 时间, {cashier} 收银员, {member} 会员, 
            {items} 商品列表, {total} 总金额, {discount} 优惠金额, {payable} 应付金额
          </div>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-radio-group v-model="form.enabled">
            <el-radio :value="true">启用</el-radio>
            <el-radio :value="false">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="previewDialogVisible" title="小票预览" width="400px">
      <div class="receipt-preview">
        <div class="receipt-header">
          <div class="receipt-title">{{ previewTemplate.shopName || '商店管理系统' }}</div>
          <div class="receipt-address" v-if="previewTemplate.shopAddress">
            {{ previewTemplate.shopAddress }}
          </div>
          <div class="receipt-phone" v-if="previewTemplate.shopPhone">
            电话：{{ previewTemplate.shopPhone }}
          </div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-info" v-if="previewTemplate.showOrderNo || previewTemplate.showDateTime">
          <div v-if="previewTemplate.showOrderNo">订单号：POS20240101120000</div>
          <div v-if="previewTemplate.showDateTime">时间：{{ currentDateTime }}</div>
          <div v-if="previewTemplate.showCashier">收银员：管理员</div>
          <div v-if="previewTemplate.showMember">会员：测试会员</div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-items">
          <div class="receipt-item">
            <div class="item-name">商品名称A</div>
            <div class="item-price">10.00 × 2 = 20.00</div>
          </div>
          <div class="receipt-item">
            <div class="item-name">商品名称B</div>
            <div class="item-price">15.50 × 1 = 15.50</div>
          </div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-total">
          <div class="total-row">
            <span>商品合计：</span>
            <span>¥35.50</span>
          </div>
          <div class="total-row discount-row" v-if="previewTemplate.showDiscount">
            <span>优惠金额：</span>
            <span>-¥5.00</span>
          </div>
          <div class="total-row grand-total">
            <span>应付金额：</span>
            <span>¥30.50</span>
          </div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-footer">
          <div v-if="previewTemplate.footer">{{ previewTemplate.footer }}</div>
          <div v-else>谢谢惠顾，欢迎下次光临！</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handlePrint">
          <el-icon><Printer /></el-icon>
          打印
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Printer } from '@element-plus/icons-vue'
import request from '../utils/request'

const loading = ref(false)
const templates = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建模板')
const isEdit = ref(false)
const formRef = ref(null)
const previewDialogVisible = ref(false)
const previewTemplate = ref({})

const form = reactive({
  id: null,
  name: '',
  type: 'SALES',
  shopName: '',
  shopAddress: '',
  shopPhone: '',
  header: '',
  footer: '',
  content: '',
  showLogo: false,
  showDateTime: true,
  showOrderNo: true,
  showCashier: true,
  showMember: true,
  showDiscount: true,
  showPoints: true,
  enabled: true
})

const displayOptions = computed({
  get: () => {
    const options = []
    if (form.showLogo) options.push('showLogo')
    if (form.showDateTime) options.push('showDateTime')
    if (form.showOrderNo) options.push('showOrderNo')
    if (form.showCashier) options.push('showCashier')
    if (form.showMember) options.push('showMember')
    if (form.showDiscount) options.push('showDiscount')
    if (form.showPoints) options.push('showPoints')
    return options
  },
  set: (val) => {
    form.showLogo = val.includes('showLogo')
    form.showDateTime = val.includes('showDateTime')
    form.showOrderNo = val.includes('showOrderNo')
    form.showCashier = val.includes('showCashier')
    form.showMember = val.includes('showMember')
    form.showDiscount = val.includes('showDiscount')
    form.showPoints = val.includes('showPoints')
  }
})

const currentDateTime = computed(() => {
  return new Date().toLocaleString('zh-CN')
})

const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }]
}

const typeMap = {
  'SALES': { text: '销售单据', type: 'primary' },
  'PURCHASE': { text: '采购单据', type: 'success' },
  'RETURN': { text: '退货单据', type: 'warning' }
}

const getTypeText = (type) => typeMap[type]?.text || type
const getTypeType = (type) => typeMap[type]?.type || 'info'

const fetchTemplates = async () => {
  loading.value = true
  try {
    const res = await request.get('/receipt-templates')
    templates.value = res
  } catch (error) {
    console.error('获取模板列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新建模板'
  form.id = null
  form.name = ''
  form.type = 'SALES'
  form.shopName = ''
  form.shopAddress = ''
  form.shopPhone = ''
  form.header = ''
  form.footer = ''
  form.content = ''
  form.showLogo = false
  form.showDateTime = true
  form.showOrderNo = true
  form.showCashier = true
  form.showMember = true
  form.showDiscount = true
  form.showPoints = true
  form.enabled = true
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑模板'
  form.id = row.id
  form.name = row.name
  form.type = row.type || 'SALES'
  form.shopName = row.shopName || ''
  form.shopAddress = row.shopAddress || ''
  form.shopPhone = row.shopPhone || ''
  form.header = row.header || ''
  form.footer = row.footer || ''
  form.content = row.content || ''
  form.showLogo = row.showLogo || false
  form.showDateTime = row.showDateTime ?? true
  form.showOrderNo = row.showOrderNo ?? true
  form.showCashier = row.showCashier ?? true
  form.showMember = row.showMember ?? true
  form.showDiscount = row.showDiscount ?? true
  form.showPoints = row.showPoints ?? true
  form.enabled = row.enabled ?? true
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
          shopName: form.shopName,
          shopAddress: form.shopAddress,
          shopPhone: form.shopPhone,
          header: form.header,
          footer: form.footer,
          content: form.content,
          showLogo: form.showLogo,
          showDateTime: form.showDateTime,
          showOrderNo: form.showOrderNo,
          showCashier: form.showCashier,
          showMember: form.showMember,
          showDiscount: form.showDiscount,
          showPoints: form.showPoints,
          enabled: form.enabled
        }
        
        if (isEdit.value) {
          await request.put(`/receipt-templates/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/receipt-templates', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchTemplates()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handlePreview = (row) => {
  previewTemplate.value = row
  previewDialogVisible.value = true
}

const handleSetDefault = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该模板设为默认吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/receipt-templates/${row.id}/set-default`)
    ElMessage.success('设置成功')
    fetchTemplates()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('设置失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

const handlePrint = () => {
  ElMessage.success('打印成功')
}

onMounted(() => {
  fetchTemplates()
})
</script>

<style scoped>
.receipt-templates {
  padding: 0;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.display-options {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.receipt-preview {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  padding: 20px;
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.receipt-header {
  text-align: center;
  margin-bottom: 10px;
}

.receipt-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
}

.receipt-address,
.receipt-phone {
  font-size: 12px;
  color: #606266;
}

.receipt-divider {
  text-align: center;
  margin: 10px 0;
}

.receipt-info {
  line-height: 1.8;
}

.receipt-items {
  margin: 10px 0;
}

.receipt-item {
  margin-bottom: 8px;
}

.item-name {
  margin-bottom: 4px;
}

.item-price {
  text-align: right;
}

.receipt-total {
  line-height: 1.8;
}

.total-row {
  display: flex;
  justify-content: space-between;
}

.total-row.discount-row {
  color: #f56c6c;
}

.total-row.grand-total {
  font-size: 14px;
  font-weight: bold;
}

.receipt-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}
</style>
