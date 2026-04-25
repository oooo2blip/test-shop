<template>
  <div class="product-form">
    <h2 class="page-title">{{ isEdit ? '编辑商品' : '新增商品' }}</h2>
    
    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
          />
        </el-form-item>
        
        <el-form-item label="分类" prop="categoryId">
          <el-select
            v-model="form.categoryId"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="售价" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :precision="2"
            placeholder="请输入售价"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="进价">
          <el-input-number
            v-model="form.purchasePrice"
            :min="0"
            :precision="2"
            placeholder="请输入进价"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="0"
            placeholder="请输入库存"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="最低库存预警">
          <el-input-number
            v-model="form.minStock"
            :min="0"
            placeholder="请输入最低库存预警值"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="ACTIVE">上架</el-radio>
            <el-radio value="INACTIVE">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            保存
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()

const formRef = ref<FormInstance>()
const loading = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null as number | null,
  name: '',
  description: '',
  categoryId: null as number | null,
  price: 0,
  purchasePrice: 0,
  stock: 0,
  minStock: 10,
  status: 'ACTIVE'
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const fetchCategories = async () => {
  try {
    const res = await request.get('/categories')
    categories.value = res
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchProduct = async () => {
  if (!isEdit.value) return
  
  try {
    const res = await request.get(`/products/${route.params.id}`)
    form.id = res.id
    form.name = res.name
    form.description = res.description || ''
    form.categoryId = res.category?.id || null
    form.price = res.price
    form.purchasePrice = res.purchasePrice || 0
    form.stock = res.stock
    form.minStock = res.minStock || 10
    form.status = res.status
  } catch (error) {
    console.error('获取商品详情失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const data = {
          name: form.name,
          description: form.description,
          price: form.price,
          purchasePrice: form.purchasePrice,
          stock: form.stock,
          minStock: form.minStock,
          status: form.status,
          category: form.categoryId ? { id: form.categoryId } : null
        }
        
        if (isEdit.value) {
          await request.put(`/products/${form.id}`, data)
          ElMessage.success('编辑成功')
        } else {
          await request.post('/products', data)
          ElMessage.success('新增成功')
        }
        router.push('/products')
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleCancel = () => {
  router.push('/products')
}

onMounted(() => {
  fetchCategories()
  fetchProduct()
})
</script>

<style scoped>
.product-form {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  color: #303133;
}
</style>
