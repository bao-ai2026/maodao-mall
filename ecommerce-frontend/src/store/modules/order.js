import { getOrderList, getOrderById, createOrder, cancelOrder, payOrder } from '@/api/order'

export default {
  namespaced: true,
  state: {
    orders: [],
    currentOrder: null,
    total: 0,
    loading: false
  },
  mutations: {
    SET_ORDERS(state, { orders, total }) {
      state.orders = orders
      state.total = total
    },
    SET_CURRENT_ORDER(state, order) {
      state.currentOrder = order
    },
    SET_LOADING(state, loading) {
      state.loading = loading
    }
  },
  actions: {
    async fetchOrders({ commit }, { page, size, status }) {
      commit('SET_LOADING', true)
      try {
        const response = await getOrderList(page, size, status)
        commit('SET_ORDERS', {
          orders: response.data.content,
          total: response.data.totalElements
        })
      } catch (error) {
        console.error('获取订单列表失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async fetchOrderById({ commit }, id) {
      commit('SET_LOADING', true)
      try {
        const response = await getOrderById(id)
        commit('SET_CURRENT_ORDER', response.data)
      } catch (error) {
        console.error('获取订单详情失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async createOrder({ commit }, orderData) {
      commit('SET_LOADING', true)
      try {
        const response = await createOrder(orderData)
        return response.data
      } catch (error) {
        console.error('创建订单失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async cancelOrder({ commit }, orderId) {
      commit('SET_LOADING', true)
      try {
        await cancelOrder(orderId)
      } catch (error) {
        console.error('取消订单失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async payOrder({ commit }, { orderId, paymentMethod }) {
      commit('SET_LOADING', true)
      try {
        const response = await payOrder(orderId, paymentMethod)
        return response.data
      } catch (error) {
        console.error('支付订单失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    }
  }
}
