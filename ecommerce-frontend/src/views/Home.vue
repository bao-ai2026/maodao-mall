<template>
  <div class="home">
    <el-carousel height="400px" :interval="5000">
      <el-carousel-item v-for="item in 3" :key="item">
        <div class="carousel-content">
          <h1>欢迎来到电子商城</h1>
          <p>优质商品，品质保证</p>
          <el-button type="primary" size="large" @click="$router.push('/products')">
            立即购物
          </el-button>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="features">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card>
            <el-icon :size="40"><Goods /></el-icon>
            <h3>品质保证</h3>
            <p>所有商品经过严格筛选</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <el-icon :size="40"><Truck /></el-icon>
            <h3>快速配送</h3>
            <p>全国配送，快速到达</p>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <el-icon :size="40"><Service /></el-icon>
            <h3>优质服务</h3>
            <p>7x24小时客服支持</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Home'
}
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.carousel-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.carousel-content h1 {
  font-size: 48px;
  margin-bottom: 20px;
}

.carousel-content p {
  font-size: 24px;
  margin-bottom: 30px;
}

.features {
  margin-top: 40px;
}

.features .el-card {
  text-align: center;
  padding: 20px;
}

.features h3 {
  margin: 20px 0 10px;
}

.features p {
  color: #909399;
}
</style>
