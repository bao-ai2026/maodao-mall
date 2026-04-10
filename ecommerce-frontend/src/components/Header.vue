<template>
  <div class="header">
    <div class="header-content">
      <div class="logo" @click="$router.push('/')">
        <el-icon><Shop /></el-icon>
        <span>电子商城</span>
      </div>
      <div class="nav-menu">
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          background-color="#409EFF"
          text-color="#fff"
          active-text-color="#ffd04b"
          router
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/products">商品列表</el-menu-item>
          <el-menu-item index="/orders">我的订单</el-menu-item>
        </el-menu>
      </div>
      <div class="cart-icon" @click="$router.push('/cart')">
        <el-badge :value="cartCount" :hidden="cartCount === 0">
          <el-icon :size="24"><ShoppingCart /></el-icon>
        </el-badge>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { useRoute } from 'vue-router'

export default {
  name: 'Header',
  setup() {
    const store = useStore()
    const route = useRoute()

    const activeMenu = computed(() => route.path)
    const cartCount = computed(() => store.getters['cart/cartItemCount'])

    // 获取购物车数量
    store.dispatch('cart/fetchCart')

    return {
      activeMenu,
      cartCount
    }
  }
}
</script>

<style scoped>
.header {
  width: 100%;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
}

.logo .el-icon {
  margin-right: 8px;
}

.nav-menu {
  flex: 1;
  display: flex;
  justify-content: center;
}

.cart-icon {
  cursor: pointer;
  padding: 0 20px;
}
</style>
