<template>
  <div class="checkout">
    <div class="checkout-left">
      <el-card class="product-section">
        <template #header>
          <div class="section-header">
            <span>商品扫描/选择商品</span>
          </div>
        </template>
        
        <div class="barcode-input">
          <el-input
            v-model="barcode"
            placeholder="请扫描条码或输入商品ID"
            size="large"
            @keyup.enter="addProductByBarcode"
          >
            <template #append>
              <el-button type="primary" @click="addProductByBarcode">
                <el-icon><Search /></el-icon>
                添加
              </el-button>
            </template>
          </el-input>
        </div>
        
        <div class="product-grid">
          <div
            v-for="product in quickProducts"
            :key="product.id"
            class="product-btn"
            @click="addProductToCart(product)"
          >
            <div class="product-name">{{ product.name }}</div>
            <div class="product-price">¥{{ product.price?.toFixed(2) }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="member-section">
        <template #header>
          <div class="section-header">
            <span>会员信息</span>
          </div>
        </template>
        
        <div class="member-input">
          <el-input
            v-model="memberPhone"
            placeholder="请输入会员手机号"
            @keyup.enter="searchMember"
          >
            <template #append>
              <el-button type="primary" @click="searchMember">
                <el-icon><Search /></el-icon>
                查找
              </el-button>
            </template>
          </el-input>
        </div>
        
        <div v-if="selectedMember" class="member-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="姓名">{{ selectedMember.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ selectedMember.phone }}</el-descriptions-item>
            <el-descriptions-item label="等级">{{ getLevelLabel(selectedMember.level) }}</el-descriptions-item>
            <el-descriptions-item label="积分">
              <span class="points">{{ selectedMember.points }}</span>
              <el-button type="primary" link size="small" @click="togglePointsUse">
                {{ usePoints ? '取消使用' : '使用积分' }}
              </el-button>
            </el-descriptions-item>
          </el-descriptions>
          
          <div v-if="usePoints" class="points-use">
            <div class="points-use-title">使用积分</div>
            <el-input-number
              v-model="pointsToUse"
              :min="0"
              :max="selectedMember.points"
              size="small"
            />
            <span class="points-discount">
              可抵扣 ¥{{ (pointsToUse * 0.01).toFixed(2) }}
            </span>
          </div>
        </div>
      </el-card>
    </div>

    <div class="checkout-right">
      <el-card class="cart-section">
        <template #header>
          <div class="section-header">
            <span>购物车 ({{ cartItems.length }} 件商品)</span>
          </div>
        </template>
        
        <div class="cart-list" v-loading="cartLoading">
          <div
            v-for="(item, index) in cart"
            :key="item.productId"
            class="cart-item"
          >
            <div class="cart-item-info">
              <div class="cart-item-name">{{ item.productName }}</div>
              <div class="cart-item-price">¥{{ item.unitPrice.toFixed(2) }} × {{ item.quantity }}</div>
            </div>
            <div class="cart-item-actions">
              <el-button-group size="small">
                <el-button @click="decreaseQuantity(index)">-</el-button>
                <el-button disabled>{{ item.quantity }}</el-button>
                <el-button @click="increaseQuantity(index)">+</el-button>
              </el-button-group>
              <el-button type="danger" link size="small" @click="removeItem(index)">
                删除
              </el-button>
            </div>
            <div class="cart-item-total">¥{{ (item.unitPrice * item.quantity).toFixed(2) }}</div>
          </div>
          
          <el-empty v-if="cart.length === 0" description="暂无商品" />
        </div>
      </el-card>

      <el-card class="payment-section">
        <div class="summary">
          <div class="summary-row">
            <span class="summary-label">商品合计</span>
            <span class="summary-value">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="summary-row" v-if="pointsDiscount > 0">
            <span class="summary-label">积分抵扣</span>
            <span class="summary-value discount">-¥{{ pointsDiscount.toFixed(2) }}</span>
          </div>
          <div class="summary-row total">
            <span class="summary-label">应付金额</span>
            <span class="summary-value">¥{{ payableAmount.toFixed(2) }}</span>
          </div>
        </div>
        
        <div class="payment-methods">
          <div class="payment-title">支付方式</div>
          <div class="payment-buttons">
            <el-button
              :type="paymentMethod === 'CASH' ? 'primary' : 'default'"
              class="payment-btn"
              @click="paymentMethod = 'CASH'"
            >
              <el-icon><Money /></el-icon>
              现金
            </el-button>
            <el-button
              :type="paymentMethod === 'ALIPAY' ? 'primary' : 'default'"
              class="payment-btn"
              @click="paymentMethod = 'ALIPAY'"
            >
              <el-icon><Wallet /></el-icon>
              支付宝
            </el-button>
            <el-button
              :type="paymentMethod === 'WECHAT' ? 'primary' : 'default'"
              class="payment-btn"
              @click="paymentMethod = 'WECHAT'"
            >
              <el-icon><ChatDotRound /></el-icon>
              微信
            </el-button>
            <el-button
              :type="paymentMethod === 'CARD' ? 'primary' : 'default'"
              class="payment-btn"
              @click="paymentMethod = 'CARD'"
            >
              <el-icon><CreditCard /></el-icon>
              银行卡
            </el-button>
          </div>
        </div>
        
        <div class="action-buttons">
          <el-button size="large" @click="clearCart">
            清空
          </el-button>
          <el-button
            type="primary"
            size="large"
            :disabled="cart.length === 0"
            @click="openPreview"
          >
            小票预览
          </el-button>
          <el-button
            type="success"
            size="large"
            :disabled="cart.length === 0"
            :loading="checkoutLoading"
            @click="handleCheckout"
          >
            <el-icon><Check /></el-icon>
            确认结账
          </el-button>
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="previewDialogVisible"
      title="小票预览"
      width="400px"
    >
      <div class="receipt">
        <div class="receipt-header">
          <div class="receipt-title">商店管理系统</div>
          <div class="receipt-subtitle">销售单据</div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-info">
          <div>日期：{{ currentDate }}</div>
          <div>时间：{{ currentTime }}</div>
          <div>操作员：{{ currentUser }}</div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-items">
          <div
            v-for="item in cart"
            :key="item.productId"
            class="receipt-item"
          >
            <div class="receipt-item-name">{{ item.productName }}</div>
            <div class="receipt-item-price">
              ¥{{ item.unitPrice.toFixed(2) }} × {{ item.quantity }} = ¥{{ (item.unitPrice * item.quantity).toFixed(2) }}
            </div>
          </div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-total">
          <div class="receipt-total-row">
            <span>商品合计：</span>
            <span>¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="receipt-total-row" v-if="pointsDiscount > 0">
            <span>积分抵扣：</span>
            <span>-¥{{ pointsDiscount.toFixed(2) }}</span>
          </div>
          <div class="receipt-total-row grand-total">
            <span>应付金额：</span>
            <span>¥{{ payableAmount.toFixed(2) }}</span>
          </div>
        </div>
        <div class="receipt-divider">--------------------------------</div>
        <div class="receipt-footer">
          <div>支付方式：{{ getPaymentLabel(paymentMethod) }}</div>
          <div v-if="selectedMember">
            会员：{{ selectedMember.name }}
            <span v-if="earnedPoints > 0">（获得积分：{{ earnedPoints }}）</span>
          </div>
        </div>
        <div class="receipt-thanks">谢谢惠顾，欢迎下次光临！</div>
      </div>
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="printReceipt">
          <el-icon><Printer /></el-icon>
          打印
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, Money, Wallet, ChatDotRound, CreditCard, Check, Printer
} from '@element-plus/icons-vue'
import request from '../utils/request'

const barcode = ref('')
const cartLoading = ref(false)
const checkoutLoading = ref(false)
const previewDialogVisible = ref(false)
const lastOrderId = ref(null)
const printDialogVisible = ref(false)
const printPreviewContent = ref('')

const quickProducts = ref([])

const cart = ref([])

const memberPhone = ref('')
const selectedMember = ref(null)
const usePoints = ref(false)
const pointsToUse = ref(0)

const paymentMethod = ref('CASH')

const currentUser = ref('店员')

const cartItems = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.quantity, 0)
})

const totalAmount = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.unitPrice * item.quantity, 0)
})

const pointsDiscount = computed(() => {
  if (!usePoints.value || !selectedMember.value) return 0
  return pointsToUse.value * 0.01
})

const payableAmount = computed(() => {
  return Math.max(0, totalAmount.value - pointsDiscount.value)
})

const earnedPoints = computed(() => {
  if (!selectedMember.value) return 0
  return Math.floor(payableAmount.value)
})

const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN')
})

const currentTime = computed(() => {
  return new Date().toLocaleTimeString('zh-CN')
})

const fetchQuickProducts = async () => {
  try {
    const res = await request.get('/products', { params: { status: 'ACTIVE' } })
    quickProducts.value = res.slice(0, 12)
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const addProductByBarcode = async () => {
  if (!barcode.value) {
    ElMessage.warning('请输入条码或商品ID')
    return
  }
  try {
    const res = await request.get(`/checkout/product/${barcode.value}`)
    addProductToCart(res)
    barcode.value = ''
  } catch (error) {
    ElMessage.error('商品不存在')
  }
}

const addProductToCart = (product) => {
  const existingIndex = cart.value.findIndex(item => item.productId === product.id)
  if (existingIndex > -1) {
    cart.value[existingIndex].quantity++
  } else {
    cart.value.push({
      productId: product.id,
      productName: product.name,
      unitPrice: product.price,
      quantity: 1
    })
  }
}

const increaseQuantity = (index) => {
  cart.value[index].quantity++
}

const decreaseQuantity = (index) => {
  if (cart.value[index].quantity > 1) {
    cart.value[index].quantity--
  }
}

const removeItem = (index) => {
  cart.value.splice(index, 1)
}

const clearCart = () => {
  cart.value = []
  selectedMember.value = null
  memberPhone.value = ''
  usePoints.value = false
  pointsToUse.value = 0
}

const searchMember = async () => {
  if (!memberPhone.value) {
    ElMessage.warning('请输入会员手机号')
    return
  }
  try {
    const res = await request.get(`/members/phone/${memberPhone.value}`)
    selectedMember.value = res
    pointsToUse.value = 0
    usePoints.value = false
  } catch (error) {
    ElMessage.error('会员不存在')
  }
}

const togglePointsUse = () => {
  usePoints.value = !usePoints.value
  if (usePoints.value) {
    pointsToUse.value = Math.min(selectedMember.value.points, Math.floor(totalAmount.value / 0.01))
  }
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

const getPaymentLabel = (method) => {
  const labels = {
    'CASH': '现金',
    'ALIPAY': '支付宝',
    'WECHAT': '微信支付',
    'CARD': '银行卡'
  }
  return labels[method] || method
}

const openPreview = () => {
  previewDialogVisible.value = true
}

const printReceipt = async () => {
  if (!lastOrderId.value) {
    ElMessage.warning('暂无订单可打印')
    return
  }
  
  try {
    await request.post(`/print/order/${lastOrderId.value}`)
    ElMessage.success('打印成功')
  } catch (error) {
    console.error('打印失败:', error)
    ElMessage.error(error.response?.data?.message || '打印失败')
  }
}

const printReceiptByOrderId = async (orderId) => {
  try {
    await request.post(`/print/order/${orderId}`)
    ElMessage.success('打印成功')
  } catch (error) {
    console.error('打印失败:', error)
    ElMessage.error(error.response?.data?.message || '打印失败')
  }
}

const handleCheckout = async () => {
  if (cart.value.length === 0) {
    ElMessage.warning('请先添加商品')
    return
  }
  
  checkoutLoading.value = true
  try {
    const requestData = {
      items: cart.value.map(item => ({
        productId: item.productId,
        quantity: item.quantity
      })),
      paymentMethod: paymentMethod.value,
      discountAmount: pointsDiscount.value > 0 ? pointsDiscount.value : null,
      pointsUsed: usePoints.value ? pointsToUse.value : null
    }
    
    if (selectedMember.value) {
      requestData.memberId = selectedMember.value.id
    }
    
    const order = await request.post('/checkout', requestData)
    lastOrderId.value = order.id
    
    ElMessage.success('结账成功')
    clearCart()
  } catch (error) {
    console.error('结账失败:', error)
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(() => {
  fetchQuickProducts()
})
</script>

<style scoped>
.checkout {
  display: flex;
  gap: 20px;
  height: calc(100vh - 140px);
}

.checkout-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.checkout-right {
  width: 450px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.barcode-input {
  margin-bottom: 20px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.product-btn {
  padding: 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
}

.product-btn:hover {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
  font-weight: 500;
}

.product-price {
  font-size: 16px;
  color: #409eff;
  font-weight: bold;
}

.member-input {
  margin-bottom: 16px;
}

.member-info {
  margin-top: 16px;
}

.points {
  color: #409eff;
  font-weight: bold;
}

.points-use {
  margin-top: 16px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.points-use-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.points-discount {
  margin-left: 12px;
  color: #f56c6c;
}

.cart-list {
  max-height: 300px;
  overflow-y: auto;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item-info {
  flex: 1;
}

.cart-item-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.cart-item-price {
  font-size: 13px;
  color: #909399;
}

.cart-item-actions {
  margin-right: 16px;
}

.cart-item-total {
  font-size: 16px;
  color: #303133;
  font-weight: bold;
  min-width: 80px;
  text-align: right;
}

.summary {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.summary-row:last-child {
  margin-bottom: 0;
}

.summary-row.total {
  padding-top: 8px;
  border-top: 1px solid #dcdfe6;
  margin-top: 8px;
}

.summary-label {
  font-size: 14px;
  color: #606266;
}

.summary-value {
  font-size: 16px;
  color: #303133;
}

.summary-row.total .summary-label {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.summary-row.total .summary-value {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.summary-value.discount {
  color: #f56c6c;
}

.payment-methods {
  margin-bottom: 16px;
}

.payment-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
}

.payment-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.payment-btn {
  width: 100%;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-buttons .el-button {
  flex: 1;
}

.receipt {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  padding: 20px;
  background-color: #fff;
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

.receipt-subtitle {
  font-size: 14px;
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

.receipt-item-name {
  margin-bottom: 4px;
}

.receipt-item-price {
  text-align: right;
}

.receipt-total {
  line-height: 1.8;
}

.receipt-total-row {
  display: flex;
  justify-content: space-between;
}

.receipt-total-row.grand-total {
  font-size: 14px;
  font-weight: bold;
}

.receipt-footer {
  line-height: 1.8;
  margin-top: 10px;
}

.receipt-thanks {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}
</style>
