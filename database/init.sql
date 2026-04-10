-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ecommerce;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码（加密）',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `role` varchar(20) NOT NULL DEFAULT 'USER' COMMENT '角色',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品表
CREATE TABLE IF NOT EXISTS `product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(200) NOT NULL COMMENT '商品名称',
  `price` decimal(10,2) NOT NULL COMMENT '商品价格',
  `stock` int(11) NOT NULL DEFAULT '0' COMMENT '库存数量',
  `status` varchar(20) NOT NULL DEFAULT 'ON_SHELF' COMMENT '商品状态',
  `description` text COMMENT '商品描述',
  `image_url` varchar(500) DEFAULT NULL COMMENT '商品图片URL',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order_table` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `status` varchar(30) NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
  `receiver_name` varchar(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) NOT NULL COMMENT '收货人电话',
  `receiver_address` varchar(200) NOT NULL COMMENT '收货地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单项表
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(200) NOT NULL COMMENT '商品名称快照',
  `product_price` decimal(10,2) NOT NULL COMMENT '商品价格快照',
  `quantity` int(11) NOT NULL COMMENT '购买数量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '小计金额',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 支付流水表
CREATE TABLE IF NOT EXISTS `payment_transaction` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `transaction_no` varchar(50) NOT NULL COMMENT '交易流水号',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金额',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '支付状态',
  `payment_method` varchar(20) NOT NULL COMMENT '支付方式',
  `callback_time` datetime DEFAULT NULL COMMENT '回调时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transaction_no` (`transaction_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付流水表';

-- 插入测试数据
-- 插入用户
INSERT INTO `user` (`username`, `password`, `phone`, `email`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '13800138000', 'admin@example.com', 'ADMIN'),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '13800138001', 'user@example.com', 'USER');

-- 插入商品
INSERT INTO `product` (`name`, `price`, `stock`, `status`, `description`, `image_url`) VALUES
('iPhone 15 Pro', 7999.00, 100, 'ON_SHELF', 'Apple iPhone 15 Pro，A17 Pro芯片，钛金属设计', 'https://via.placeholder.com/300x200?text=iPhone+15+Pro'),
('MacBook Pro 14', 14999.00, 50, 'ON_SHELF', 'Apple MacBook Pro 14英寸，M3 Pro芯片', 'https://via.placeholder.com/300x200?text=MacBook+Pro'),
('iPad Pro 12.9', 8999.00, 80, 'ON_SHELF', 'Apple iPad Pro 12.9英寸，M2芯片', 'https://via.placeholder.com/300x200?text=iPad+Pro'),
('AirPods Pro 2', 1899.00, 200, 'ON_SHELF', 'Apple AirPods Pro 第二代，主动降噪', 'https://via.placeholder.com/300x200?text=AirPods+Pro'),
('Apple Watch Ultra', 6299.00, 60, 'ON_SHELF', 'Apple Watch Ultra，钛金属表壳', 'https://via.placeholder.com/300x200?text=Apple+Watch'),
('Magic Keyboard', 2399.00, 150, 'ON_SHELF', 'Apple Magic Keyboard，带触控ID', 'https://via.placeholder.com/300x200?text=Magic+Keyboard'),
('Studio Display', 11499.00, 30, 'ON_SHELF', 'Apple Studio Display，27英寸5K显示器', 'https://via.placeholder.com/300x200?text=Studio+Display'),
('HomePod', 2299.00, 100, 'ON_SHELF', 'Apple HomePod，智能音箱', 'https://via.placeholder.com/300x200?text=HomePod');
