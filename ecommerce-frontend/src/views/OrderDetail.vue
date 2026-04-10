<template>
  <div v-loading="loading" class="order-detail">
    <h2>订单详情</h2>

    <div v-if="order" class="order-info">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>订单信息</span>
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="order-items-card">
        <template #header>
          <span>商品清单</span>
        </template>

        <el-table :data="order.orderItems" style="width: 100%">
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column label="单价">
            <template #default="{ row }">
              ¥{{ row.productPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" />
          <el-table-column label="小计">
            <template #default="{ row }">
              ¥{{ row.totalAmount }}
            </template>
          </el-table-column>
        </el-table>

        <div class="order-total">
          <span>订单总额: </span>
          <span class="total-amount">¥{{ order.totalAmount }}</span>
        </div>
      </el-card>

      <div class="actions">
        <el-button @click="$router.push('/orders')">返回订单列表</el-button>
        <el-button
          v-if="order.status === 'PENDING_PAYMENT'"
          type="primary"
          @click="handlePay"
        >
          立即支付
        </el-button>
        <el-button
          v-if="order.status === 'PENDING_PAYMENT'"
          type="danger"
          @click="handleCancel"
        >
          取消订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'OrderDetail',
  setup() {
    const store = useStore()
    const route = useRoute()
    const router = useRouter()

    const order = computed(() => store.state.order.currentOrder)
    const loading = computed(() => store.state.order.loading)

    const fetchOrder = () => {
      const id = route.params.id
      store.dispatch('order/fetchOrderById', id)
    }

    const handlePay = async () => {
      try {
        await store.dispatch('order/payOrder', {
          orderId: order.value.id,
          paymentMethod: 'ALIPAY'
        })
        ElMessage.success('支付成功')
        fetchOrder()
      } catch (error) {
        console.error(error)
      }
    }

    const handleCancel = () => {
      ElMessageBox.confirm('确定要取消该订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await store.dispatch('order/cancelOrder', order.value.id)
          ElMessage.success('订单已取消')
          router.push('/orders')
        } catch (error) {
          console.error(error)
        }
      }).catch(() => {})
    }

    const getStatusType = (status) => {
      const types = {
        PENDING_PAYMENT: 'warning',
        PAID: 'success',
        PENDING_SHIPMENT: 'info',
        SHIPPED: 'primary',
        COMPLETED: 'success',
        CANCELLED: 'danger'
      }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = {
        PENDING_PAYMENT: '待支付',
        PAID: '已支付',
        PENDING_SHIPMENT: '待发货',
        SHIPPED: '已发货',
        COMPLETED: '已完成',
        CANCELLED: '已取消'
      }
      return texts[status] || status
    }

    onMounted(() => {
      fetchOrder()
    })

    return {
      order,
      loading,
      handlePay,
      handleCancel,
      getStatusType,
      getStatusText
    }
  }
}
</script>

<style scoped>
.order-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.order-detail h2 {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-items-card {
  margin-top: 20px;
}

.order-total {
  margin-top: 20px;
  text-align: right;
}

.total-amount {
  font-size: 24px;
  color: #f56c6c;
  font-weight: bold;
}

.actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>
