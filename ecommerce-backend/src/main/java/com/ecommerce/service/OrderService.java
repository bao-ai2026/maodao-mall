package com.ecommerce.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.PaymentTransaction;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mq.producer.OrderMessageProducer;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentTransactionRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.util.OrderNoGenerator;
import com.ecommerce.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 订单服务
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderMessageProducer orderMessageProducer;

    private static final String CART_CACHE_PREFIX = "cart:user:";
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 创建订单
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO.CreateOrderResponseDTO createOrder(Long userId, OrderDTO orderDTO) {
        // 获取购物车
        String cacheKey = CART_CACHE_PREFIX + userId;
        String cachedCart = redisUtil.get(cacheKey);

        if (cachedCart == null) {
            throw new BusinessException(400, "购物车为空");
        }

        Map<Long, Integer> cartItems = JSON.parseObject(cachedCart, new TypeReference<Map<Long, Integer>>() {});

        if (cartItems.isEmpty()) {
            throw new BusinessException(400, "购物车为空");
        }

        // 查询商品信息
        List<Long> productIds = new ArrayList<>(cartItems.keySet());
        List<Product> products = productRepository.findByIdIn(productIds);

        // 检查商品状态和库存
        for (Product product : products) {
            if (product.getStatus() != Product.ProductStatus.ON_SHELF) {
                throw new BusinessException(400, "商品[" + product.getName() + "]已下架");
            }

            Integer quantity = cartItems.get(product.getId());
            if (product.getStock() < quantity) {
                throw new BusinessException(400, "商品[" + product.getName() + "]库存不足");
            }
        }

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(OrderNoGenerator.generateOrderNo());
        order.setReceiverName(orderDTO.getReceiverName());
        order.setReceiverPhone(orderDTO.getReceiverPhone());
        order.setReceiverAddress(orderDTO.getReceiverAddress());
        order.setStatus(Order.OrderStatus.PENDING_PAYMENT);

        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (Product product : products) {
            Integer quantity = cartItems.get(product.getId());
            BigDecimal itemAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setTotalAmount(itemAmount);

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(itemAmount);
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        // 保存订单
        Order savedOrder = orderRepository.save(order);
        log.info("创建订单成功, 订单ID: {}, 订单编号: {}", savedOrder.getId(), savedOrder.getOrderNo());

        // 发送库存扣减消息
        for (Product product : products) {
            Integer quantity = cartItems.get(product.getId());
            orderMessageProducer.sendInventoryDeductMessage(product.getId(), quantity, savedOrder.getId());
        }

        // 清空购物车
        cartService.clearCart(userId);

        // 返回结果
        OrderDTO.CreateOrderResponseDTO responseDTO = new OrderDTO.CreateOrderResponseDTO();
        responseDTO.setOrderId(savedOrder.getId());
        responseDTO.setOrderNo(savedOrder.getOrderNo());

        return responseDTO;
    }

    /**
     * 查询订单列表
     */
    public Page<OrderDTO.OrderDetailDTO> getOrderList(Long userId, int page, int size, String status) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Order> orderPage;
        if (status != null && !status.trim().isEmpty()) {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status);
            orderPage = orderRepository.findByUserIdAndStatus(userId, orderStatus, pageable);
        } else {
            orderPage = orderRepository.findByUserId(userId, pageable);
        }

        return orderPage.map(this::convertToDetailDTO);
    }

    /**
     * 查询订单详情
     */
    public OrderDTO.OrderDetailDTO getOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该订单");
        }

        return convertToDetailDTO(order);
    }

    /**
     * 取消订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该订单");
        }

        if (order.getStatus() != Order.OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(400, "订单状态不允许取消");
        }

        // 更新订单状态
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        // 发送库存恢复消息
        for (OrderItem orderItem : order.getOrderItems()) {
            orderMessageProducer.sendInventoryRestoreMessage(
                    orderItem.getProductId(), orderItem.getQuantity(), orderId);
        }

        log.info("取消订单成功, 订单ID: {}", orderId);
    }

    /**
     * 支付订单
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO.PaymentResponseDTO payOrder(Long userId, Long orderId, OrderDTO.PaymentRequestDTO requestDTO) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));

        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该订单");
        }

        if (order.getStatus() != Order.OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(400, "订单状态不允许支付");
        }

        // 创建支付流水
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setOrderId(orderId);
        transaction.setTransactionNo(OrderNoGenerator.generateTransactionNo());
        transaction.setAmount(order.getTotalAmount());
        transaction.setPaymentMethod(PaymentTransaction.PaymentMethod.valueOf(requestDTO.getPaymentMethod()));
        transaction.setStatus(PaymentTransaction.PaymentStatus.PENDING);

        paymentTransactionRepository.save(transaction);

        log.info("创建支付流水成功, 流水号: {}", transaction.getTransactionNo());

        // 模拟支付成功（实际项目中应该调用支付网关）
        processPaymentSuccess(transaction.getTransactionNo());

        // 返回结果
        OrderDTO.PaymentResponseDTO responseDTO = new OrderDTO.PaymentResponseDTO();
        responseDTO.setTransactionNo(transaction.getTransactionNo());
        responseDTO.setPaymentUrl("模拟支付URL");

        return responseDTO;
    }

    /**
     * 处理支付成功
     */
    @Transactional(rollbackFor = Exception.class)
    public void processPaymentSuccess(String transactionNo) {
        PaymentTransaction transaction = paymentTransactionRepository.findByTransactionNo(transactionNo)
                .orElseThrow(() -> new BusinessException(404, "支付流水不存在"));

        if (transaction.getStatus() != PaymentTransaction.PaymentStatus.PENDING) {
            log.warn("支付流水状态异常, 流水号: {}, 状态: {}", transactionNo, transaction.getStatus());
            return;
        }

        // 更新支付流水状态
        transaction.setStatus(PaymentTransaction.PaymentStatus.SUCCESS);
        transaction.setCallbackTime(LocalDateTime.now());
        paymentTransactionRepository.save(transaction);

        // 更新订单状态
        Order order = orderRepository.findById(transaction.getOrderId())
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));

        order.setStatus(Order.OrderStatus.PAID);
        orderRepository.save(order);

        // 发送支付成功消息
        orderMessageProducer.sendPaymentSuccessMessage(order.getId());

        log.info("支付成功, 订单ID: {}, 流水号: {}", order.getId(), transactionNo);
    }

    /**
     * 转换为详情DTO
     */
    private OrderDTO.OrderDetailDTO convertToDetailDTO(Order order) {
        OrderDTO.OrderDetailDTO detailDTO = new OrderDTO.OrderDetailDTO();
        BeanUtils.copyProperties(order, detailDTO);
        detailDTO.setCreateTime(order.getCreateTime().format(DATE_TIME_FORMATTER));

        // 转换订单项
        List<OrderDTO.OrderItemDTO> itemDTOs = new ArrayList<>();
        for (OrderItem orderItem : order.getOrderItems()) {
            OrderDTO.OrderItemDTO itemDTO = new OrderDTO.OrderItemDTO();
            BeanUtils.copyProperties(orderItem, itemDTO);
            itemDTOs.add(itemDTO);
        }
        detailDTO.setOrderItems(itemDTOs);

        return detailDTO;
    }
}
