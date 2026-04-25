import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘', permission: 'dashboard:view' }
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('../views/Products.vue'),
        meta: { title: '商品管理', permission: 'product:view' }
      },
      {
        path: 'products/add',
        name: 'ProductAdd',
        component: () => import('../views/ProductForm.vue'),
        meta: { title: '新增商品', permission: 'product:add' }
      },
      {
        path: 'products/edit/:id',
        name: 'ProductEdit',
        component: () => import('../views/ProductForm.vue'),
        meta: { title: '编辑商品', permission: 'product:edit' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('../views/Orders.vue'),
        meta: { title: '订单管理', permission: 'order:view' }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('../views/Categories.vue'),
        meta: { title: '分类管理', permission: 'category:view' }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('../views/Inventory.vue'),
        meta: { title: '库存管理', permission: 'inventory:view' }
      },
      {
        path: 'members',
        name: 'Members',
        component: () => import('../views/Members.vue'),
        meta: { title: '会员管理', permission: 'member:view' }
      },
      {
        path: 'checkout',
        name: 'Checkout',
        component: () => import('../views/Checkout.vue'),
        meta: { title: '收银台', permission: 'checkout:view' }
      },
      {
        path: 'sales-report',
        name: 'SalesReport',
        component: () => import('../views/SalesReport.vue'),
        meta: { title: '销售报表', permission: 'report:view' }
      },
      {
        path: 'suppliers',
        name: 'Suppliers',
        component: () => import('../views/Suppliers.vue'),
        meta: { title: '供应商管理', permission: 'supplier:view' }
      },
      {
        path: 'purchase-orders',
        name: 'PurchaseOrders',
        component: () => import('../views/PurchaseOrders.vue'),
        meta: { title: '采购管理', permission: 'purchase:view' }
      },
      {
        path: 'promotions',
        name: 'Promotions',
        component: () => import('../views/Promotions.vue'),
        meta: { title: '促销活动', permission: 'promotion:view' }
      },
      {
        path: 'coupons',
        name: 'Coupons',
        component: () => import('../views/Coupons.vue'),
        meta: { title: '优惠券管理', permission: 'coupon:view' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/Users.vue'),
        meta: { title: '用户管理', permission: 'user:view' }
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('../views/Roles.vue'),
        meta: { title: '角色管理', permission: 'role:view' }
      },
      {
        path: 'menus',
        name: 'Menus',
        component: () => import('../views/Menus.vue'),
        meta: { title: '菜单管理', permission: 'menu:view' }
      },
      {
        path: 'operation-logs',
        name: 'OperationLogs',
        component: () => import('../views/OperationLogs.vue'),
        meta: { title: '操作日志', permission: 'log:view' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('../views/Notifications.vue'),
        meta: { title: '消息通知', permission: 'notification:view' }
      },
      {
        path: 'receipt-templates',
        name: 'ReceiptTemplates',
        component: () => import('../views/ReceiptTemplates.vue'),
        meta: { title: '小票模板', permission: 'receipt:view' }
      },
      {
        path: 'printer-configs',
        name: 'PrinterConfigs',
        component: () => import('../views/PrinterConfigs.vue'),
        meta: { title: '打印机配置', permission: 'printer:view' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 商店管理系统` : '商店管理系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else if (to.meta.requiresAuth && token) {
    if (to.meta.permission) {
      if (userStore.hasPermission(to.meta.permission)) {
        next()
      } else {
        next('/dashboard')
      }
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
