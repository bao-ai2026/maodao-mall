import { getProductList, getProductById } from '@/api/product'

export default {
  namespaced: true,
  state: {
    products: [],
    currentProduct: null,
    total: 0,
    loading: false
  },
  mutations: {
    SET_PRODUCTS(state, { products, total }) {
      state.products = products
      state.total = total
    },
    SET_CURRENT_PRODUCT(state, product) {
      state.currentProduct = product
    },
    SET_LOADING(state, loading) {
      state.loading = loading
    }
  },
  actions: {
    async fetchProducts({ commit }, { page, size, keyword }) {
      commit('SET_LOADING', true)
      try {
        const response = await getProductList(page, size, keyword)
        commit('SET_PRODUCTS', {
          products: response.data.content,
          total: response.data.totalElements
        })
      } catch (error) {
        console.error('获取商品列表失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    },
    async fetchProductById({ commit }, id) {
      commit('SET_LOADING', true)
      try {
        const response = await getProductById(id)
        commit('SET_CURRENT_PRODUCT', response.data)
      } catch (error) {
        console.error('获取商品详情失败:', error)
        throw error
      } finally {
        commit('SET_LOADING', false)
      }
    }
  }
}
