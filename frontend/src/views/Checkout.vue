<template>
  <div class="checkout" @keydown="handleKeyDown" tabindex="0" ref="checkoutRef">
    <el-dialog v-model="helpDialogVisible" title="收银台快捷键帮助" width="500px">
      <el-table :data="shortcutList" style="width: 100%">
        <el-table-column prop="key" label="按键" width="180" />
        <el-table-column prop="description" label="功能" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="paymentDialogVisible" title="收银付款" width="500px" @open="focusCashInput">
      <div class="payment-dialog">
        <div class="payment-amounts">
          <div class="amount-row">
            <span class="amount-label">应付金额</span>
            <span class="amount-value payable">¥{{ payableAmount.toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="amount-row">
            <span class="amount-label">支付方式</span>
            <div class="payment-method-select">
              <el-radio-group v-model="paymentMethod">
                <el-radio-button label="CASH">现金</el-radio-button>
                <el-radio-button label="ALIPAY">支付宝</el-radio-button>
                <el-radio-button label="WECHAT">微信</el-radio-button>
                <el-radio-button label="CARD">银行卡</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="amount-row" v-if="paymentMethod === 'CASH'">
            <span class="amount-label">实收金额</span>
            <el-input-number
              ref="cashInputRef"
              v-model="cashReceived"
              :min="0"
              :precision="2"
              :step="10"
              size="large"
              style="width: 200px"
              @change="calculateChange"
            />
          </div>
          <div class="amount-row" v-if="paymentMethod === 'CASH' && cashReceived > 0">
            <span class="amount-label">找零金额</span>
            <span class="amount-value change" :class="{ 'negative': changeAmount < 0 }">
              ¥{{ changeAmount.toFixed(2) }}
            </span>
          </div>
          <el-alert
            v-if="paymentMethod === 'CASH' && cashReceived >= 1000"
            title="大额现金提醒"
            type="warning"
            :closable="false"
            show-icon
          >
            <template #default>
              当前现金金额 ¥{{ cashReceived.toFixed(2) }} 超过1000元，请确认现金真伪
            </template>
          </el-alert>
        </div>
      </div>
      <template #footer>
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="paymentMethod === 'CASH' && cashReceived < payableAmount"
          @click="confirmPayment"
        >
          确认付款
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="holdOrderDialogVisible" title="挂单列表" width="600px">
      <el-empty v-if="holdOrders.length === 0" description="暂无挂单" />
      <el-table v-else :data="holdOrders" style="width: 100%">
        <el-table-column prop="holdTime" label="挂单时间" width="180">
          <template #default="scope">
            {{ formatHoldTime(scope.row.holdTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="summary" label="商品摘要">
          <template #default="scope">
            <div v-if="scope.row.items.length > 0">
              {{ scope.row.items[0].productName }}
              <span v-if="scope.row.items.length > 1">
                等{{ scope.row.items.length }}件商品
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" link @click="retrieveOrder(scope.$index)">
              取单
            </el-button>
            <el-button type="danger" link @click="deleteHoldOrder(scope.$index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="holdOrderDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="refundDialogVisible" title="退款处理" width="800px">
      <div class="refund-section">
        <div class="search-section">
          <el-input
            v-model="refundOrderNo"
            placeholder="请输入订单号或扫描订单条码"
            style="width: 300px"
            @keyup.enter="searchRefundOrder"
          >
            <template #append>
              <el-button @click="searchRefundOrder">搜索</el-button>
            </template>
          </el-input>
        </div>
        <el-divider v-if="refundOrder" />
        <div v-if="refundOrder" class="order-detail">
          <el-descriptions :column="3" border size="small">
            <el-descriptions-item label="订单号">{{ refundOrder.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(refundOrder.status)">
                {{ getOrderStatusLabel(refundOrder.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="订单金额">
              ¥{{ refundOrder.totalAmount?.toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="实付金额">
              ¥{{ refundOrder.actualPaid?.toFixed(2) || '0.00' }}
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">
              {{ getPaymentLabel(refundOrder.paymentMethod) }}
            </el-descriptions-item>
            <el-descriptions-item label="下单时间">
              {{ formatDate(refundOrder.createdAt) }}
            </el-descriptions-item>
          </el-descriptions>
          <h4 style="margin: 16px 0 8px;">退款商品选择</h4>
          <el-table :data="refundOrder.items" style="width: 100%" @selection-change="handleRefundSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="product.name" label="商品名称" />
            <el-table-column label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.unitPrice?.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="小计" width="120">
              <template #default="scope">
                ¥{{ scope.row.totalPrice?.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
          <div class="refund-summary">
            <span>已选退款金额：</span>
            <span class="refund-amount">¥{{ refundAmount.toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="refund-reason">
            <el-form label-width="80px">
              <el-form-item label="退款原因">
                <el-select v-model="refundReason" placeholder="请选择退款原因" style="width: 300px">
                  <el-option label="商品质量问题" value="商品质量问题" />
                  <el-option label="顾客反悔" value="顾客反悔" />
                  <el-option label="商品过期" value="商品过期" />
                  <el-option label="其他原因" value="其他原因" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button
          type="danger"
          :disabled="!refundOrder || selectedRefundItems.length === 0 || !refundReason"
          @click="confirmRefund"
        >
          确认退款
        </el-button>
      </template>
    </el-dialog>

    <div class="checkout-left">
      <el-card class="product-section">
        <template #header>
          <div class="section-header">
            <span>商品扫描/选择商品</span>
            <span class="shortcut-hint">Enter: 确认扫码</span>
          </div>
        </template>
        
        <div class="barcode-input">
          <el-input
            v-model="barcode"
            placeholder="请扫描条码或输入商品ID (Enter确认)"
            size="large"
            @keyup.enter="addProductByBarcode"
            ref="barcodeInputRef"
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
            <span>购物车 ({{ cartItems }} 件商品)</span>
            <span class="shortcut-hint">Del/Backspace: 删除选中</span>
          </div>
        </template>
        
        <div class="cart-list" v-loading="cartLoading">
          <div
            v-for="(item, index) in cart"
            :key="item.productId"
            class="cart-item"
            :class="{ 'selected': selectedCartIndex === index }"
            @click="selectCartItem(index)"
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
            <el-icon><Delete /></el-icon>
            清空 (F5)
          </el-button>
          <el-button size="large" @click="holdOrder">
            <el-icon><Document /></el-icon>
            挂单 (F3)
          </el-button>
          <el-button size="large" @click="openHoldOrderDialog">
            <el-icon><FolderOpened /></el-icon>
            取单 (F4)
          </el-button>
        </div>
        <div class="action-buttons" style="margin-top: 12px;">
          <el-button type="info" size="large" @click="openHelpDialog">
            <el-icon><QuestionFilled /></el-icon>
            帮助 (F1)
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
            @click="openPaymentDialog"
          >
            <el-icon><Check /></el-icon>
            付款 (F2)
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
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Money, Wallet, ChatDotRound, CreditCard, Check, Printer,
  Delete, Document, FolderOpened, QuestionFilled
} from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()

const checkoutRef = ref(null)
const barcodeInputRef = ref(null)
const cashInputRef = ref(null)

const helpDialogVisible = ref(false)
const paymentDialogVisible = ref(false)
const holdOrderDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const previewDialogVisible = ref(false)

const barcode = ref('')
const cartLoading = ref(false)
const checkoutLoading = ref(false)
const lastOrderId = ref(null)

const quickProducts = ref([])
const cart = ref([])
const selectedCartIndex = ref(-1)

const memberPhone = ref('')
const selectedMember = ref(null)
const usePoints = ref(false)
const pointsToUse = ref(0)

const paymentMethod = ref('CASH')
const cashReceived = ref(0)
const currentUser = ref('店员')

const holdOrders = ref([])
const HOLD_ORDERS_KEY = 'checkout_hold_orders'
const MAX_HOLD_ORDERS = 5

const refundOrderNo = ref('')
const refundOrder = ref(null)
const selectedRefundItems = ref([])
const refundReason = ref('')

const shortcutList = ref([
  { key: 'F1', description: '打开帮助窗口' },
  { key: 'F2', description: '打开付款窗口' },
  { key: 'F3', description: '挂单（保存当前购物车）' },
  { key: 'F4', description: '打开取单窗口' },
  { key: 'F5', description: '清空购物车' },
  { key: 'F12', description: '返回桌面模式' },
  { key: 'Enter', description: '确认扫码添加商品' },
  { key: 'Esc', description: '关闭弹窗' },
  { key: 'Delete / Backspace', description: '删除选中商品行' }
])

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

const changeAmount = computed(() => {
  return cashReceived.value - payableAmount.value
})

const refundAmount = computed(() => {
  return selectedRefundItems.value.reduce((sum, item) => sum + (item.totalPrice || 0), 0)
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

const loadHoldOrders = () => {
  try {
    const saved = localStorage.getItem(HOLD_ORDERS_KEY)
    if (saved) {
      holdOrders.value = JSON.parse(saved)
    }
  } catch (e) {
    holdOrders.value = []
  }
}

const saveHoldOrders = () => {
  localStorage.setItem(HOLD_ORDERS_KEY, JSON.stringify(holdOrders.value))
}

const fetchQuickProducts = async () => {
  try {
    const res = await request.get('/products/all', { params: { status: 'ACTIVE' } })
    quickProducts.value = res.slice(0, 12)
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const focusCashInput = () => {
  nextTick(() => {
    if (cashInputRef.value) {
      cashInputRef.value.focus()
    }
  })
}

const calculateChange = () => {
  // computed automatically
}

const selectCartItem = (index) => {
  selectedCartIndex.value = selectedCartIndex.value === index ? -1 : index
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
    nextTick(() => {
      if (barcodeInputRef.value) {
        barcodeInputRef.value.focus()
      }
    })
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
  ElMessage.success('商品已添加')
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
  if (selectedCartIndex.value === index) {
    selectedCartIndex.value = -1
  } else if (selectedCartIndex.value > index) {
    selectedCartIndex.value--
  }
}

const clearCart = () => {
  if (cart.value.length === 0) return
  
  ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cart.value = []
    selectedMember.value = null
    memberPhone.value = ''
    usePoints.value = false
    pointsToUse.value = 0
    selectedCartIndex.value = -1
    ElMessage.success('购物车已清空')
  }).catch(() => {})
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

const openHelpDialog = () => {
  helpDialogVisible.value = true
}

const openPaymentDialog = () => {
  if (cart.value.length === 0) {
    ElMessage.warning('请先添加商品')
    return
  }
  cashReceived.value = payableAmount.value
  paymentDialogVisible.value = true
}

const openHoldOrderDialog = () => {
  loadHoldOrders()
  holdOrderDialogVisible.value = true
}

const openRefundDialog = () => {
  refundOrderNo.value = ''
  refundOrder.value = null
  selectedRefundItems.value = []
  refundReason.value = ''
  refundDialogVisible.value = true
}

const holdOrder = () => {
  if (cart.value.length === 0) {
    ElMessage.warning('购物车为空，无法挂单')
    return
  }
  
  loadHoldOrders()
  
  if (holdOrders.value.length >= MAX_HOLD_ORDERS) {
    ElMessage.warning(`挂单数量已达上限（${MAX_HOLD_ORDERS}单），请先处理已挂订单`)
    return
  }
  
  const holdItem = {
    holdTime: Date.now(),
    items: JSON.parse(JSON.stringify(cart.value)),
    totalAmount: totalAmount.value,
    memberId: selectedMember.value?.id || null,
    member: selectedMember.value ? JSON.parse(JSON.stringify(selectedMember.value)) : null,
    usePoints: usePoints.value,
    pointsToUse: pointsToUse.value,
    paymentMethod: paymentMethod.value
  }
  
  holdOrders.value.push(holdItem)
  saveHoldOrders()
  
  ElMessage.success(`挂单成功，当前挂单数：${holdOrders.value.length}`)
  clearCartWithoutConfirm()
}

const clearCartWithoutConfirm = () => {
  cart.value = []
  selectedMember.value = null
  memberPhone.value = ''
  usePoints.value = false
  pointsToUse.value = 0
  selectedCartIndex.value = -1
}

const retrieveOrder = (index) => {
  if (cart.value.length > 0) {
    ElMessageBox.confirm(
      '当前购物车有商品，取单将覆盖当前购物车，是否继续？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      doRetrieveOrder(index)
    }).catch(() => {})
  } else {
    doRetrieveOrder(index)
  }
}

const doRetrieveOrder = (index) => {
  const holdItem = holdOrders.value[index]
  
  cart.value = JSON.parse(JSON.stringify(holdItem.items))
  
  if (holdItem.member) {
    selectedMember.value = JSON.parse(JSON.stringify(holdItem.member))
    memberPhone.value = holdItem.member.phone
    usePoints.value = holdItem.usePoints
    pointsToUse.value = holdItem.pointsToUse
  }
  
  paymentMethod.value = holdItem.paymentMethod
  
  holdOrders.value.splice(index, 1)
  saveHoldOrders()
  
  holdOrderDialogVisible.value = false
  ElMessage.success('取单成功')
}

const deleteHoldOrder = (index) => {
  ElMessageBox.confirm('确定要删除该挂单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    holdOrders.value.splice(index, 1)
    saveHoldOrders()
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const formatHoldTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

const confirmPayment = async () => {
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
    
    paymentDialogVisible.value = false
    ElMessage.success('结账成功')
    
    try {
      await request.post(`/print/order/${order.id}`)
      ElMessage.success('小票打印成功')
    } catch (printError) {
      ElMessage.error('小票打印失败：' + (printError.message || '未知错误'))
    }
    
    clearCartWithoutConfirm()
  } catch (error) {
    console.error('结账失败:', error)
  } finally {
    checkoutLoading.value = false
  }
}

const searchRefundOrder = async () => {
  if (!refundOrderNo.value) {
    ElMessage.warning('请输入订单号')
    return
  }
  
  try {
    const res = await request.get('/orders', {
      params: { keyword: refundOrderNo.value, page: 0, size: 1 }
    })
    
    if (res.list && res.list.length > 0) {
      const order = res.list[0]
      if (order.status !== 'PAID' && order.status !== 'COMPLETED') {
        ElMessage.warning('只有已付款或已完成的订单才能退款')
        return
      }
      
      const fullOrder = await request.get(`/orders/${order.id}`)
      refundOrder.value = fullOrder
      selectedRefundItems.value = []
    } else {
      ElMessage.warning('未找到该订单')
    }
  } catch (error) {
    ElMessage.error('查询订单失败')
  }
}

const handleRefundSelectionChange = (selection) => {
  selectedRefundItems.value = selection
}

const confirmRefund = async () => {
  if (selectedRefundItems.value.length === 0) {
    ElMessage.warning('请选择要退款的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要退款 ¥${refundAmount.toFixed(2)} 吗？`,
      '确认退款',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const itemIds = selectedRefundItems.value.map(item => item.id)
    await request.post(`/orders/${refundOrder.value.id}/refund`, {
      itemIds,
      reason: refundReason.value
    })
    
    ElMessage.success('退款成功')
    refundDialogVisible.value = false
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退款失败:', error)
    }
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

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'PAID': 'primary',
    'COMPLETED': 'success',
    'CANCELLED': 'info',
    'REFUNDED': 'danger',
    'PARTIALLY_REFUNDED': 'warning'
  }
  return types[status] || 'info'
}

const getOrderStatusLabel = (status) => {
  const labels = {
    'PENDING': '待付款',
    'PAID': '已付款',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REFUNDED': '已退款',
    'PARTIALLY_REFUNDED': '部分退款'
  }
  return labels[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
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

const handleKeyDown = (event) => {
  if (helpDialogVisible.value || paymentDialogVisible.value || 
      holdOrderDialogVisible.value || refundDialogVisible.value ||
      previewDialogVisible.value) {
    if (event.key === 'Escape') {
      helpDialogVisible.value = false
      paymentDialogVisible.value = false
      holdOrderDialogVisible.value = false
      refundDialogVisible.value = false
      previewDialogVisible.value = false
    }
    return
  }
  
  switch (event.key) {
    case 'F1':
      event.preventDefault()
      openHelpDialog()
      break
    case 'F2':
      event.preventDefault()
      openPaymentDialog()
      break
    case 'F3':
      event.preventDefault()
      holdOrder()
      break
    case 'F4':
      event.preventDefault()
      openHoldOrderDialog()
      break
    case 'F5':
      event.preventDefault()
      clearCart()
      break
    case 'F12':
      event.preventDefault()
      ElMessageBox.confirm('确定要退出收银台吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        router.push('/dashboard')
      }).catch(() => {})
      break
    case 'Delete':
    case 'Backspace':
      if (selectedCartIndex.value >= 0 && selectedCartIndex.value < cart.value.length) {
        event.preventDefault()
        removeItem(selectedCartIndex.value)
      }
      break
    case 'Enter':
      if (document.activeElement?.tagName !== 'INPUT') {
        event.preventDefault()
        nextTick(() => {
          if (barcodeInputRef.value) {
            barcodeInputRef.value.focus()
          }
        })
      }
      break
  }
}

onMounted(() => {
  fetchQuickProducts()
  loadHoldOrders()
  
  nextTick(() => {
    if (checkoutRef.value) {
      checkoutRef.value.focus()
    }
  })
})

onUnmounted(() => {
  // cleanup
})
</script>

<style scoped>
.checkout {
  display: flex;
  gap: 20px;
  height: calc(100vh - 140px);
  outline: none;
}

.checkout-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.checkout-right {
  width: 480px;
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

.shortcut-hint {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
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
  max-height: 280px;
  overflow-y: auto;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.2s;
}

.cart-item:hover {
  background-color: #f5f7fa;
}

.cart-item.selected {
  background-color: #ecf5ff;
  border-left: 3px solid #409eff;
  padding-left: 9px;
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

.payment-dialog {
  padding: 10px 0;
}

.payment-amounts {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.amount-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.amount-row:last-child {
  margin-bottom: 0;
}

.amount-label {
  font-size: 16px;
  color: #606266;
}

.amount-value {
  font-size: 24px;
  font-weight: bold;
}

.amount-value.payable {
  color: #f56c6c;
}

.amount-value.change {
  color: #67c23a;
}

.amount-value.change.negative {
  color: #f56c6c;
}

.payment-method-select {
  margin-left: 16px;
}

.refund-section {
  padding: 10px 0;
}

.search-section {
  margin-bottom: 16px;
}

.refund-summary {
  margin-top: 16px;
  padding: 12px;
  background-color: #fdf6ec;
  border-radius: 4px;
  text-align: right;
}

.refund-amount {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.refund-reason {
  margin-top: 16px;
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
