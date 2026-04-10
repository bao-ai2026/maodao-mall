package com.ecommerce.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ecommerce.dto.CartDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.util.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 购物车服务
 */
@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ProductRepository productRepository;

    private static final String CART_CACHE_PREFIX = "cart:user:";

    /**
     * 获取购物车
     */
    public CartDTO.CartResponseDTO getCart(Long userId) {
        String cacheKey = CART_CACHE_PREFIX + userId;
        String cachedCart = redisUtil.get(cacheKey);

        Map<Long, Integer> cartItems = new ConcurrentHashMap<>();
        if (cachedCart != null) {
            cartItems = JSON.parseObject(cachedCart, new TypeReference<Map<Long, Integer>>() {});
        }

        return buildCartResponse(cartItems);
    }

    /**
     * 添加商品到购物车
     */
    public CartDTO.CartResponseDTO addToCart(Long userId, Long productId, Integer quantity) {
        // 查询商品信息
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        // 检查商品状态
        if (product.getStatus() != Product.ProductStatus.ON_SHELF) {
            throw new BusinessException(400, "商品已下架");
        }

        // 检查库存
        if (product.getStock() < quantity) {
            throw new BusinessException(400, "商品库存不足");
        }

        // 获取购物车
        String cacheKey = CART_CACHE_PREFIX + userId;
        String cachedCart = redisUtil.get(cacheKey);

        Map<Long, Integer> cartItems = new ConcurrentHashMap<>();
        if (cachedCart != null) {
            cartItems = JSON.parseObject(cachedCart, new TypeReference<Map<Long, Integer>>() {});
        }

        // 添加或更新商品数量
        cartItems.merge(productId, quantity, Integer::sum);

        // 保存购物车
        redisUtil.set(cacheKey, JSON.toJSONString(cartItems));

        log.info("添加商品到购物车, 用户ID: {}, 商品ID: {}, 数量: {}", userId, productId, quantity);

        return buildCartResponse(cartItems);
    }

    /**
     * 修改购物车商品数量
     */
    public CartDTO.CartResponseDTO updateCartItemQuantity(Long userId, Long productId, Integer quantity) {
        // 获取购物车
        String cacheKey = CART_CACHE_PREFIX + userId;
        String cachedCart = redisUtil.get(cacheKey);

        if (cachedCart == null) {
            throw new BusinessException(400, "购物车为空");
        }

        Map<Long, Integer> cartItems = JSON.parseObject(cachedCart, new TypeReference<Map<Long, Integer>>() {});

        if (!cartItems.containsKey(productId)) {
            throw new BusinessException(404, "购物车中不存在该商品");
        }

        // 检查库存
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        if (product.getStock() < quantity) {
            throw new BusinessException(400, "商品库存不足");
        }

        // 更新数量
        cartItems.put(productId, quantity);

        // 保存购物车
        redisUtil.set(cacheKey, JSON.toJSONString(cartItems));

        log.info("修改购物车商品数量, 用户ID: {}, 商品ID: {}, 数量: {}", userId, productId, quantity);

        return buildCartResponse(cartItems);
    }

    /**
     * 删除购物车商品
     */
    public CartDTO.CartResponseDTO removeFromCart(Long userId, Long productId) {
        // 获取购物车
        String cacheKey = CART_CACHE_PREFIX + userId;
        String cachedCart = redisUtil.get(cacheKey);

        if (cachedCart == null) {
            throw new BusinessException(400, "购物车为空");
        }

        Map<Long, Integer> cartItems = JSON.parseObject(cachedCart, new TypeReference<Map<Long, Integer>>() {});

        if (!cartItems.containsKey(productId)) {
            throw new BusinessException(404, "购物车中不存在该商品");
        }

        // 删除商品
        cartItems.remove(productId);

        // 保存购物车
        redisUtil.set(cacheKey, JSON.toJSONString(cartItems));

        log.info("删除购物车商品, 用户ID: {}, 商品ID: {}", userId, productId);

        return buildCartResponse(cartItems);
    }

    /**
     * 清空购物车
     */
    public void clearCart(Long userId) {
        String cacheKey = CART_CACHE_PREFIX + userId;
        redisUtil.delete(cacheKey);

        log.info("清空购物车, 用户ID: {}", userId);
    }

    /**
     * 构建购物车响应
     */
    private CartDTO.CartResponseDTO buildCartResponse(Map<Long, Integer> cartItems) {
        CartDTO.CartResponseDTO responseDTO = new CartDTO.CartResponseDTO();

        if (cartItems.isEmpty()) {
            responseDTO.setItems(new ArrayList<>());
            responseDTO.setTotalAmount(BigDecimal.ZERO);
            responseDTO.setTotalCount(0);
            return responseDTO;
        }

        // 查询商品信息
        List<Long> productIds = new ArrayList<>(cartItems.keySet());
        List<Product> products = productRepository.findByIdIn(productIds);

        // 构建购物车项列表
        List<CartDTO.CartItemDTO> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalCount = 0;

        for (Product product : products) {
            Integer quantity = cartItems.get(product.getId());
            if (quantity != null && product.getStatus() == Product.ProductStatus.ON_SHELF) {
                CartDTO.CartItemDTO itemDTO = new CartDTO.CartItemDTO();
                itemDTO.setProductId(product.getId());
                itemDTO.setProductName(product.getName());
                itemDTO.setProductImage(product.getImageUrl());
                itemDTO.setProductPrice(product.getPrice());
                itemDTO.setQuantity(quantity);
                itemDTO.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
                itemDTO.setSelected(true);

                items.add(itemDTO);
                totalAmount = totalAmount.add(itemDTO.getTotalAmount());
                totalCount += quantity;
            }
        }

        responseDTO.setItems(items);
        responseDTO.setTotalAmount(totalAmount);
        responseDTO.setTotalCount(totalCount);

        return responseDTO;
    }
}
