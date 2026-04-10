<template>
  <el-card class="product-card" :body-style="{ padding: '0px' }" @click="goToDetail">
    <img :src="product.imageUrl || defaultImage" class="product-image" />
    <div class="product-info">
      <h3 class="product-name">{{ product.name }}</h3>
      <div class="product-price">¥{{ product.price }}</div>
      <div class="product-stock">库存: {{ product.stock }}</div>
    </div>
  </el-card>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'ProductCard',
  props: {
    product: {
      type: Object,
      required: true
    }
  },
  setup(props) {
    const router = useRouter()
    const defaultImage = 'https://via.placeholder.com/300x200?text=No+Image'

    const goToDetail = () => {
      router.push(`/products/${props.product.id}`)
    }

    return {
      defaultImage,
      goToDetail
    }
  }
}
</script>

<style scoped>
.product-card {
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 14px;
}

.product-name {
  font-size: 16px;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 8px;
}

.product-stock {
  font-size: 14px;
  color: #909399;
}
</style>
