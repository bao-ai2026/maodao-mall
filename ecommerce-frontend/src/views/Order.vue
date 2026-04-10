<template>
  <div v-loading="loading" class="order">
    <h2>我的订单</h2>

    <div class="filter">
      <el-select v-model="status" placeholder="订单状态" @change="handleStatusChange">
        <el-option label="全部" value="" />
        <el-option label="待支付" value="PENDING_PAYMENT" />
        <el-option label="已支付" value="PAID" />
        <el-option label="待发货" value="PENDING_SHIPMENT" />
        <el-option label="已发货" value="SHIPPED" />
        <el-option label="已完成" value="COMPLETED" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
    </div>

    <div v-if="orders.length === 0" class="empty-orders">
      <el-empty description="暂无订单" />
    </div>

    <div v-else>
      <el-card v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span>订单编号: {{ order.orderNo }}</span>
          <span>{{ order.createTime }}</span>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        <div class="order-items">
          <div v-for="item in order.orderItems" :key="item.productId" class="order-item">
            <span>{{ item.productName }}</span>
            <span>¥{{ item.productPrice }} x {{ item.quantity }}</span>
          </div>
        </div>
        <div class="order-footer">
          <span class="total-amount">总计: ¥{{ order.totalAmount }}</span>
          <div class="actions">
            <el-button size="small" @click="viewOrder(order.id)">查看详情</el-button>
            <el-button
              v-if="order.status === 'PENDING_PAYMENT'"
              type="primary"
              size="small"
              @click="payOrder(order.id)"
            >
              去支付
            </el-button>
            <el-button
              v-if="order.status === 'PENDING_PAYMENT'"
              type="danger"
              size="small"
              @click="cancelOrder(order.id)"
            >
              取消订单
            </el-button>
          </div>
        </div>
      </el-card>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Order',
  setup() {
    const store = useStore()
    const router = useRouter()
    const status = ref('')
    const currentPage = ref(1)
    const pageSize = ref(10)

    const orders = computed(() => store.state.order.orders)
    const total = computed(() => store.state.order.total)
    const loading = computed(() => store.state.order.loading)

    const fetchOrders = () => {
      store.dispatch('order/fetchOrders', {
        page: currentPage.value,
        size: pageSize.value,
        status: status.value
      })
    }

    const handleStatusChange = () => {
      currentPage.value = 1
      fetchOrders()
    }

    const handlePageChange = (page) => {
      currentPage.value = page
      fetchOrders()
    }

    const viewOrder = (id) => {
      router.push(`/orders/${id}`)
    }

    const payOrder = async (id) => {
      try {
        await store.dispatch('order/payOrder', {
          orderId: id,
          paymentMethod: 'ALIPAY'
        })
        ElMessage.success('支付成功')
        fetchOrders()
      } catch (error) {
        console.error(error)
      }
    }

    const cancelOrder = (id) => {
      ElMessageBox.confirm('确定要取消该订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await store.dispatch('order/cancelOrder', id)
          ElMessage.success('订单已取消')
          fetchOrders()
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
      fetchOrders()
    })

    return {
      status,
      currentPage,
      pageSize,
      orders,
      total,
      loading,
      handleStatusChange,
      handlePageChange,
      viewOrder,
      payOrder,
      cancelOrder,
      getStatusType,
      getStatusText
    }
  }
}
</script>

<style scoped>
.order {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.order h2 {
  margin-bottom: 20px;
}

.filter {
  margin-bottom: 20px;
}

.empty-orders {
  text-align: center;
  padding: 40px;
}

.order-card {
  margin-bottom: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.order-items {
  padding: 10px 0;
}

.order-item {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

.total-amount {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
