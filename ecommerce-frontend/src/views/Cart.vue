<template>
  <div v-loading="loading" class="cart">
    <h2>购物车</h2>

    <div v-if="cart.items.length === 0" class="empty-cart">
      <el-empty description="购物车为空">
        <el-button type="primary" @click="$router.push('/products')">去购物</el-button>
      </el-empty>
    </div>

    <div v-else>
      <el-table :data="cart.items" style="width: 100%">
        <el-table-column label="商品" width="400">
          <template #default="{ row }">
            <div class="product-cell">
              <img :src="row.productImage || defaultImage" class="product-image" />
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">
            ¥{{ row.productPrice }}
          </template>
        </el-table-column>
        <el-table-column label="数量" width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.quantity"
              :min="1"
              @change="handleQuantityChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleRemove(row.productId)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <div class="total">
          <span>总计: </span>
          <span class="total-amount">¥{{ cart.totalAmount }}</span>
        </div>
        <div class="actions">
          <el-button @click="handleClearCart">清空购物车</el-button>
          <el-button type="primary" @click="handleCheckout">结算</el-button>
        </div>
      </div>
    </div>

    <!-- 结算对话框 -->
    <el-dialog v-model="checkoutDialogVisible" title="确认订单" width="500px">
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="收货人">
          <el-input v-model="orderForm.receiverName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="orderForm.receiverPhone" />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="orderForm.receiverAddress" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateOrder">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Cart',
  setup() {
    const store = useStore()
    const router = useRouter()
    const checkoutDialogVisible = ref(false)
    const defaultImage = 'https://via.placeholder.com/100x100?text=No+Image'

    const orderForm = ref({
      receiverName: '',
      receiverPhone: '',
      receiverAddress: ''
    })

    const cart = computed(() => store.state.cart.cart)
    const loading = computed(() => store.state.cart.loading)

    const fetchCart = () => {
      store.dispatch('cart/fetchCart')
    }

    const handleQuantityChange = (row) => {
      store.dispatch('cart/updateCartItem', {
        productId: row.productId,
        quantity: row.quantity
      })
    }

    const handleRemove = (productId) => {
      ElMessageBox.confirm('确定要删除该商品吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        store.dispatch('cart/removeFromCart', productId)
        ElMessage.success('删除成功')
      }).catch(() => {})
    }

    const handleClearCart = () => {
      ElMessageBox.confirm('确定要清空购物车吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        store.dispatch('cart/clearCart')
        ElMessage.success('购物车已清空')
      }).catch(() => {})
    }

    const handleCheckout = () => {
      checkoutDialogVisible.value = true
    }

    const handleCreateOrder = async () => {
      try {
        const result = await store.dispatch('order/createOrder', orderForm.value)
        ElMessage.success('订单创建成功')
        checkoutDialogVisible.value = false
        router.push(`/orders/${result.orderId}`)
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      fetchCart()
    })

    return {
      checkoutDialogVisible,
      defaultImage,
      orderForm,
      cart,
      loading,
      handleQuantityChange,
      handleRemove,
      handleClearCart,
      handleCheckout,
      handleCreateOrder
    }
  }
}
</script>

<style scoped>
.cart {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.cart h2 {
  margin-bottom: 20px;
}

.empty-cart {
  text-align: center;
  padding: 40px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.cart-footer {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.total-amount {
  font-size: 24px;
  color: #f56c6c;
  font-weight: bold;
}

.actions {
  display: flex;
  gap: 10px;
}
</style>
