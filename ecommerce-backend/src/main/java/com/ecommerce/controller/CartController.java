package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.CartDTO;
import com.ecommerce.service.CartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 购物车控制器
 */
@Slf4j
@Api(tags = "购物车管理")
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // 模拟用户ID（实际项目中应该从JWT Token中获取）
    private static final Long MOCK_USER_ID = 1L;

    /**
     * 查询购物车
     */
    @ApiOperation("查询购物车")
    @GetMapping
    public ApiResponse<CartDTO.CartResponseDTO> getCart() {
        CartDTO.CartResponseDTO cart = cartService.getCart(MOCK_USER_ID);
        return ApiResponse.success(cart);
    }

    /**
     * 添加商品到购物车
     */
    @ApiOperation("添加商品到购物车")
    @PostMapping("/items")
    public ApiResponse<CartDTO.CartResponseDTO> addToCart(@Valid @RequestBody CartDTO cartDTO) {
        CartDTO.CartResponseDTO cart = cartService.addToCart(
                MOCK_USER_ID, cartDTO.getProductId(), cartDTO.getQuantity());
        return ApiResponse.success("添加成功", cart);
    }

    /**
     * 修改购物车商品数量
     */
    @ApiOperation("修改购物车商品数量")
    @PutMapping("/items/{productId}")
    public ApiResponse<CartDTO.CartResponseDTO> updateCartItemQuantity(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        CartDTO.CartResponseDTO cart = cartService.updateCartItemQuantity(MOCK_USER_ID, productId, quantity);
        return ApiResponse.success("修改成功", cart);
    }

    /**
     * 删除购物车商品
     */
    @ApiOperation("删除购物车商品")
    @DeleteMapping("/items/{productId}")
    public ApiResponse<CartDTO.CartResponseDTO> removeFromCart(@PathVariable Long productId) {
        CartDTO.CartResponseDTO cart = cartService.removeFromCart(MOCK_USER_ID, productId);
        return ApiResponse.success("删除成功", cart);
    }

    /**
     * 清空购物车
     */
    @ApiOperation("清空购物车")
    @DeleteMapping
    public ApiResponse<Void> clearCart() {
        cartService.clearCart(MOCK_USER_ID);
        return ApiResponse.success("购物车已清空", null);
    }
}
