# 电子商城系统

一个基于Spring Boot + Vue的小型电子商城系统，采用前后端分离架构。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Data JPA
- MySQL 8.0
- Redis 6.x
- RocketMQ 4.9.x
- JWT认证
- Swagger3 API文档

### 前端
- Vue 3.x
- Vue Router 4.x
- Vuex 4.x
- Element Plus
- Axios
- Vite

## 项目结构

```
├── ecommerce-backend/          # 后端项目
│   ├── src/main/java/
│   │   └── com/ecommerce/
│   │       ├── config/         # 配置类
│   │       ├── controller/     # 控制器
│   │       ├── service/        # 业务服务
│   │       ├── repository/     # 数据访问
│   │       ├── entity/         # 实体类
│   │       ├── dto/            # 数据传输对象
│   │       ├── mq/             # 消息队列
│   │       ├── util/           # 工具类
│   │       └── exception/      # 异常处理
│   └── pom.xml
├── ecommerce-frontend/         # 前端项目
│   ├── src/
│   │   ├── router/             # 路由配置
│   │   ├── store/              # Vuex状态管理
│   │   ├── views/              # 页面组件
│   │   ├── components/         # 通用组件
│   │   ├── api/                # API接口
│   │   └── utils/              # 工具函数
│   └── package.json
├── database/                   # 数据库脚本
│   └── init.sql
└── .codeartsdoer/              # SDD文档
    └── specs/
        └── ecommerce_system/
            ├── spec.md         # 规格说明
            └── design.md       # 设计文档
```

## 功能特性

### 商品管理
- 商品列表查询（分页、搜索）
- 商品详情查看
- 商品创建、更新、删除（管理员）

### 购物车管理
- 添加商品到购物车
- 修改商品数量
- 删除购物车商品
- 清空购物车

### 订单管理
- 创建订单
- 订单列表查询
- 订单详情查看
- 取消订单
- 支付订单

## 快速开始

### 环境要求
- JDK 11+
- Node.js 16+
- MySQL 8.0+
- Redis 6.x+
- RocketMQ 4.9.x+
- Maven 3.6+

### 数据库初始化
```bash
# 创建数据库并导入初始数据
mysql -u root -p < database/init.sql
```

### 后端启动
```bash
cd ecommerce-backend

# 安装依赖
mvn clean install

# 启动应用
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/ecommerce-backend-1.0.0.jar
```

后端启动后访问：
- 应用地址: http://localhost:8080/api
- Swagger文档: http://localhost:8080/api/swagger-ui/

### 前端启动
```bash
cd ecommerce-frontend

# 安装依赖
npm install

# 开发模式启动
npm run dev

# 生产构建
npm run build
```

前端启动后访问: http://localhost:3000

## 配置说明

### 后端配置
编辑 `ecommerce-backend/src/main/resources/application.yml`:

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce
    username: root
    password: root

# Redis配置
  redis:
    host: localhost
    port: 6379

# RocketMQ配置
  rocketmq:
    name-server: localhost:9876
```

### 前端配置
编辑 `ecommerce-frontend/vite.config.js`:

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## API文档

启动后端后，访问 Swagger UI 查看完整的API文档：
http://localhost:8080/api/swagger-ui/

### 主要接口

#### 商品接口
- GET /api/products - 查询商品列表
- GET /api/products/{id} - 查询商品详情
- POST /api/products - 创建商品
- PUT /api/products/{id} - 更新商品
- DELETE /api/products/{id} - 删除商品

#### 购物车接口
- GET /api/cart - 查询购物车
- POST /api/cart/items - 添加商品到购物车
- PUT /api/cart/items/{productId} - 修改商品数量
- DELETE /api/cart/items/{productId} - 删除购物车商品
- DELETE /api/cart - 清空购物车

#### 订单接口
- POST /api/orders - 创建订单
- GET /api/orders - 查询订单列表
- GET /api/orders/{id} - 查询订单详情
- PUT /api/orders/{id}/cancel - 取消订单
- POST /api/orders/{id}/pay - 支付订单

## 打包部署

### 后端打包
```bash
cd ecommerce-backend
mvn clean package
```

生成的JAR包位于: `target/ecommerce-backend-1.0.0.jar`

### 前端打包
```bash
cd ecommerce-frontend
npm run build
```

生成的静态文件位于: `dist/` 目录

## 开发说明

### 消息队列
系统使用RocketMQ实现异步处理：
- 库存扣减消息：订单创建时发送
- 库存恢复消息：订单取消时发送
- 支付成功消息：支付完成时发送

### 缓存策略
- 商品信息：Redis缓存1小时
- 购物车数据：Redis永久存储
- 商品列表：Redis缓存5分钟

### 数据库设计
- 用户表：存储用户信息
- 商品表：存储商品信息
- 订单表：存储订单主信息
- 订单项表：存储订单商品明细
- 支付流水表：存储支付记录

## 许可证

MIT License
