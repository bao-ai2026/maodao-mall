<template>
  <div class="product-list">
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索商品"
        @keyup.enter="searchProducts"
        style="width: 300px"
      >
        <template #append>
          <el-button icon="Search" @click="searchProducts" />
        </template>
      </el-input>
    </div>

    <div v-loading="loading" class="products">
      <el-row :gutter="20">
        <el-col v-for="product in products" :key="product.id" :span="6">
          <ProductCard :product="product" />
        </el-col>
      </el-row>
    </div>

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
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useStore } from 'vuex'
import ProductCard from '@/components/ProductCard.vue'

export default {
  name: 'ProductList',
  components: {
    ProductCard
  },
  setup() {
    const store = useStore()
    const keyword = ref('')
    const currentPage = ref(1)
    const pageSize = ref(12)

    const products = computed(() => store.state.product.products)
    const total = computed(() => store.state.product.total)
    const loading = computed(() => store.state.product.loading)

    const fetchProducts = () => {
      store.dispatch('product/fetchProducts', {
        page: currentPage.value,
        size: pageSize.value,
        keyword: keyword.value
      })
    }

    const searchProducts = () => {
      currentPage.value = 1
      fetchProducts()
    }

    const handlePageChange = (page) => {
      currentPage.value = page
      fetchProducts()
    }

    onMounted(() => {
      fetchProducts()
    })

    return {
      keyword,
      currentPage,
      pageSize,
      products,
      total,
      loading,
      searchProducts,
      handlePageChange
    }
  }
}
</script>

<style scoped>
.product-list {
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
  text-align: center;
}

.products {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
