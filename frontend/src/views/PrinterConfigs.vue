<template>
  <div class="printer-configs">
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <span>打印机配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增打印机
          </el-button>
        </div>
      </template>
      
      <el-table :data="configs" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="打印机名称" />
        <el-table-column label="类型" width="120">
          <template #default="scope">
            <el-tag :type="getTypeType(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="连接信息" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.type === 'NETWORK'">
              <span>网络：{{ scope.row.ipAddress || '-' }}:{{ scope.row.port || 9100 }}</span>
            </div>
            <div v-else-if="scope.row.type === 'SERIAL'">
              <span>串口：{{ scope.row.serialPort || '-' }} ({{ scope.row.baudRate || 9600 }}bps)</span>
            </div>
            <div v-else-if="scope.row.type === 'USB'">
              <span>USB：{{ scope.row.usbPath || '-' }}</span>
            </div>
            <div v-else>-</div>
          </template>
        </el-table-column>
        <el-table-column label="纸张配置" width="150">
          <template #default="scope">
            <span>宽度：{{ scope.row.paperWidth || 80 }}mm</span>
          </template>
        </el-table-column>
        <el-table-column label="打印选项" width="200">
          <template #default="scope">
            <div class="print-options">
              <el-tag v-if="scope.row.autoCut" size="small" type="success">自动切纸</el-tag>
              <el-tag v-if="scope.row.openCashDrawer" size="small" type="warning">开钱箱</el-tag>
              <el-tag v-if="scope.row.beepAfterPrint" size="small" type="info">打印后蜂鸣</el-tag>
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
            <el-button type="info" link @click="handleTestPrint(scope.row)">
              测试打印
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="打印机名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入打印机名称" />
        </el-form-item>
        <el-form-item label="打印机类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="NETWORK">网络打印机</el-radio>
            <el-radio value="SERIAL">串口打印机</el-radio>
            <el-radio value="USB">USB打印机</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <template v-if="form.type === 'NETWORK'">
          <el-form-item label="IP地址" prop="ipAddress">
            <el-input v-model="form.ipAddress" placeholder="请输入IP地址，如：192.168.1.100" />
          </el-form-item>
          <el-form-item label="端口">
            <el-input-number v-model="form.port" :min="1" :max="65535" />
          </el-form-item>
        </template>
        
        <template v-if="form.type === 'SERIAL'">
          <el-form-item label="串口">
            <el-select v-model="form.serialPort" placeholder="选择串口" filterable allow-create style="width: 100%">
              <el-option label="COM1" value="COM1" />
              <el-option label="COM2" value="COM2" />
              <el-option label="COM3" value="COM3" />
              <el-option label="COM4" value="COM4" />
              <el-option label="/dev/ttyUSB0" value="/dev/ttyUSB0" />
              <el-option label="/dev/ttyUSB1" value="/dev/ttyUSB1" />
            </el-select>
          </el-form-item>
          <el-form-item label="波特率">
            <el-select v-model="form.baudRate" placeholder="选择波特率" style="width: 100%">
              <el-option :value="9600" label="9600 bps" />
              <el-option :value="19200" label="19200 bps" />
              <el-option :value="38400" label="38400 bps" />
              <el-option :value="57600" label="57600 bps" />
              <el-option :value="115200" label="115200 bps" />
            </el-select>
          </el-form-item>
        </template>
        
        <template v-if="form.type === 'USB'">
          <el-form-item label="USB路径">
            <el-input v-model="form.usbPath" placeholder="请输入USB路径，如：/dev/usb/lp0" />
          </el-form-item>
        </template>
        
        <el-divider content-position="left">纸张设置</el-divider>
        
        <el-form-item label="纸张宽度">
          <el-select v-model="form.paperWidth" placeholder="选择纸张宽度" style="width: 100%">
            <el-option :value="58" label="58mm (小票纸)" />
            <el-option :value="80" label="80mm (小票纸)" />
            <el-option :value="76" label="76mm (针式小票)" />
            <el-option :value="110" label="110mm (宽幅)" />
          </el-select>
        </el-form-item>
        <el-form-item label="每页行数">
          <el-input-number v-model="form.linesPerPage" :min="20" :max="200" />
        </el-form-item>
        
        <el-divider content-position="left">打印选项</el-divider>
        
        <el-form-item label="打印选项">
          <el-checkbox v-model="form.autoCut">自动切纸</el-checkbox>
          <el-checkbox v-model="form.openCashDrawer" style="margin-left: 20px;">开钱箱</el-checkbox>
          <el-checkbox v-model="form.beepAfterPrint" style="margin-left: 20px;">打印后蜂鸣</el-checkbox>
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
    
    <el-dialog v-model="testPrintDialogVisible" title="测试打印" width="500px">
      <div class="test-print-preview">
        <h4>测试打印内容预览</h4>
        <div class="receipt-preview">
          <div class="receipt-title">商店管理系统</div>
          <div class="receipt-divider">--------------------------------</div>
          <div class="receipt-info">
            <div>测试打印</div>
            <div>时间：{{ currentDateTime }}</div>
          </div>
          <div class="receipt-divider">--------------------------------</div>
          <div class="receipt-items">
            <div class="receipt-item">
              <div class="item-name">测试商品A</div>
              <div class="item-price">10.00 × 2 = 20.00</div>
            </div>
            <div class="receipt-item">
              <div class="item-name">测试商品B</div>
              <div class="item-price">15.50 × 1 = 15.50</div>
            </div>
          </div>
          <div class="receipt-divider">--------------------------------</div>
          <div class="receipt-total">
            <div class="total-row grand-total">
              <span>总计：</span>
              <span>¥35.50</span>
            </div>
          </div>
          <div class="receipt-divider">--------------------------------</div>
          <div class="receipt-footer">测试打印成功！</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="testPrintDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="testPrinting" @click="handleConfirmTestPrint">
          开始打印
        </el-button>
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
const configs = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增打印机')
const isEdit = ref(false)
const formRef = ref(null)
const testPrintDialogVisible = ref(false)
const testPrinting = ref(false)
const currentTestConfigId = ref(null)

const form = reactive({
  id: null,
  name: '',
  type: 'NETWORK',
  ipAddress: '',
  port: 9100,
  serialPort: '',
  baudRate: 9600,
  usbPath: '',
  paperWidth: 80,
  linesPerPage: 60,
  autoCut: true,
  openCashDrawer: false,
  beepAfterPrint: false,
  enabled: true
})

const currentDateTime = computed(() => {
  return new Date().toLocaleString('zh-CN')
})

const rules = {
  name: [{ required: true, message: '请输入打印机名称', trigger: 'blur' }]
}

const typeMap = {
  'NETWORK': { text: '网络', type: 'primary' },
  'SERIAL': { text: '串口', type: 'success' },
  'USB': { text: 'USB', type: 'warning' }
}

const getTypeText = (type) => typeMap[type]?.text || type
const getTypeType = (type) => typeMap[type]?.type || 'info'

const fetchConfigs = async () => {
  loading.value = true
  try {
    const res = await request.get('/printer-configs')
    configs.value = res
  } catch (error) {
    console.error('获取打印机配置列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增打印机'
  form.id = null
  form.name = ''
  form.type = 'NETWORK'
  form.ipAddress = ''
  form.port = 9100
  form.serialPort = ''
  form.baudRate = 9600
  form.usbPath = ''
  form.paperWidth = 80
  form.linesPerPage = 60
  form.autoCut = true
  form.openCashDrawer = false
  form.beepAfterPrint = false
  form.enabled = true
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑打印机'
  form.id = row.id
  form.name = row.name
  form.type = row.type || 'NETWORK'
  form.ipAddress = row.ipAddress || ''
  form.port = row.port || 9100
  form.serialPort = row.serialPort || ''
  form.baudRate = row.baudRate || 9600
  form.usbPath = row.usbPath || ''
  form.paperWidth = row.paperWidth || 80
  form.linesPerPage = row.linesPerPage || 60
  form.autoCut = row.autoCut ?? true
  form.openCashDrawer = row.openCashDrawer ?? false
  form.beepAfterPrint = row.beepAfterPrint ?? false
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
          ipAddress: form.ipAddress,
          port: form.port,
          serialPort: form.serialPort,
          baudRate: form.baudRate,
          usbPath: form.usbPath,
          paperWidth: form.paperWidth,
          linesPerPage: form.linesPerPage,
          autoCut: form.autoCut,
          openCashDrawer: form.openCashDrawer,
          beepAfterPrint: form.beepAfterPrint,
          enabled: form.enabled
        }
        
        if (isEdit.value) {
          await request.put(`/printer-configs/${form.id}`, data)
          ElMessage.success('更新成功')
        } else {
          await request.post('/printer-configs', data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchConfigs()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleTestPrint = (row) => {
  currentTestConfigId.value = row.id
  testPrintDialogVisible.value = true
}

const handleConfirmTestPrint = async () => {
  testPrinting.value = true
  try {
    const params = currentTestConfigId.value ? { printerConfigId: currentTestConfigId.value } : {}
    await request.post('/print/test', null, { params })
    ElMessage.success('测试打印成功')
    testPrintDialogVisible.value = false
  } catch (error) {
    console.error('测试打印失败:', error)
    ElMessage.error(error.response?.data?.message || '测试打印失败')
  } finally {
    testPrinting.value = false
  }
}

const handleSetDefault = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该打印机设为默认吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.put(`/printer-configs/${row.id}/set-default`)
    ElMessage.success('设置成功')
    fetchConfigs()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('设置失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

onMounted(() => {
  fetchConfigs()
})
</script>

<style scoped>
.printer-configs {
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

.print-options {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.test-print-preview {
  padding: 10px;
}

.test-print-preview h4 {
  margin-bottom: 16px;
  color: #606266;
}

.receipt-preview {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  padding: 20px;
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.receipt-title {
  text-align: center;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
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
