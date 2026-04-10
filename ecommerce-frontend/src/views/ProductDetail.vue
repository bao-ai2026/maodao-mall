<template>
  <div v-loading="loading" class="product-detail">
    <el-row :gutter="20" v-if="product">
      <el-col :span="12">
        <img :src="product.imageUrl || defaultImage" class="product-image" />
      </el-col>
      <el-col :span="12">
        <div class="product-info">
          <h1>{{ product.name }}</h1>
          <div class="price">¥{{ product.price }}</div>
          <div class="stock">库存: {{ product.stock }}</div>
          <div class="description">{{ product.description }}</div>

          <div class="quantity-selector">
            <span>数量:</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock"
              size="large"
            />
          </div>

          <div class="actions">
            <el-button type="primary" size="large" @click="handleAddToCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="success" size="large" @click="handleBuyNow">
              立即购买
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'ProductDetail',
  setup() {
    const store = useStore()
    const route = useRoute()
    const router = useRouter()
    const quantity = ref(1)
    const defaultImage = 'https://via.placeholder.com/600x400?text=No+Image'

    const product = computed(() => store.state.product.currentProduct)
    const loading = computed(() => store.state.product.loading)

    const fetchProduct = () => {
      const id = route.params.id
      store.dispatch('product/fetchProductById', id)
    }

    const handleAddToCart = async () => {
      try {
        await store.dispatch('cart/addToCart', {
          productId: product.value.id,
          quantity: quantity.value
        })
        ElMessage.success('已添加到购物车')
      } catch (error) {
        console.error(error)
      }
    }

    const handleBuyNow = async () => {
      await handleAddToCart()
      router.push('/cart')
    }

    onMounted(() => {
      fetchProduct()
    })

    return {
      quantity,
      defaultImage,
      product,
      loading,
      handleAddToCart,
      handleBuyNow
    }
  }
}
</script>

<style scoped>
.product-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.product-image {
  width: 100%;
  border-radius: 8px;
}

.product-info h1 {
  font-size: 28px;
  margin-bottom: 20px;
}

.price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 20px;
}

.stock {
  font-size: 16px;
  color: #909399;
  margin-bottom: 20px;
}

.description {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 30px;
}

.quantity-selector {
  margin-bottom: 30px;
}

.quantity-selector span {
  margin-right: 10px;
}

.actions {
  display: flex;
  gap: 10px;
}
</style>
