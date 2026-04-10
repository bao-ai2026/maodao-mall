import { getCart, addToCart, updateCartItem, removeFromCart, clearCart } from '@/api/cart'

export default {
  namespaced: true,
  state: {
    cart: {
      items: [],
      totalAmount: 0,
      totalCount: 0
    },
    loading: false
  },
  mutations: {
    SET_CART(state, cart) {
      state.cart = cart
    },
    SET_LOADING(state, loading) {
      state.loading = loading
    }
  },
  actions: {
    async fetchCart({ commit }) {
      commit('SET_LOADING', true)
      try {
        const response = await getCart()
        commit('SET_CART', response.data)
      } catch (error) {
        console.error('获取购物车失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async addToCart({ commit, dispatch }, { productId, quantity }) {
      commit('SET_LOADING', true)
      try {
        const response = await addToCart(productId, quantity)
        commit('SET_CART', response.data)
        return response
      } catch (error) {
        console.error('添加到购物车失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async updateCartItem({ commit }, { productId, quantity }) {
      commit('SET_LOADING', true)
      try {
        const response = await updateCartItem(productId, quantity)
        commit('SET_CART', response.data)
        return response
      } catch (error) {
        console.error('更新购物车失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async removeFromCart({ commit }, productId) {
      commit('SET_LOADING', true)
      try {
        const response = await removeFromCart(productId)
        commit('SET_CART', response.data)
        return response
      } catch (error) {
        console.error('删除购物车商品失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async clearCart({ commit }) {
      commit('SET_LOADING', true)
      try {
        await clearCart()
        commit('SET_CART', {
          items: [],
          totalAmount: 0,
          totalCount: 0
        })
      } catch (error) {
        console.error('清空购物车失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    }
  },
  getters: {
    cartItemCount: state => state.cart.totalCount
  }
}
