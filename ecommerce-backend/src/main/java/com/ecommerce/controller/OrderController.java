package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 订单控制器
 */
@Slf4j
@Api(tags = "订单管理")
@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 模拟用户ID（实际项目中应该从JWT Token中获取）
    private static final Long MOCK_USER_ID = 1L;

    /**
     * 创建订单
     */
    @ApiOperation("创建订单")
    @PostMapping
    public ApiResponse<OrderDTO.CreateOrderResponseDTO> createOrder(
            @Valid @RequestBody OrderDTO orderDTO) {
        OrderDTO.CreateOrderResponseDTO response = orderService.createOrder(MOCK_USER_ID, orderDTO);
        return ApiResponse.success("订单创建成功", response);
    }

    /**
     * 查询订单列表
     */
    @ApiOperation("查询订单列表")
    @GetMapping
    public ApiResponse<Page<OrderDTO.OrderDetailDTO>> getOrderList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Page<OrderDTO.OrderDetailDTO> orderPage = orderService.getOrderList(MOCK_USER_ID, page, size, status);
        return ApiResponse.success(orderPage);
    }

    /**
     * 查询订单详情
     */
    @ApiOperation("查询订单详情")
    @GetMapping("/{id}")
    public ApiResponse<OrderDTO.OrderDetailDTO> getOrderById(@PathVariable Long id) {
        OrderDTO.OrderDetailDTO order = orderService.getOrderById(MOCK_USER_ID, id);
        return ApiResponse.success(order);
    }

    /**
     * 取消订单
     */
    @ApiOperation("取消订单")
    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(MOCK_USER_ID, id);
        return ApiResponse.success("订单已取消", null);
    }

    /**
     * 支付订单
     */
    @ApiOperation("支付订单")
    @PostMapping("/{id}/pay")
    public ApiResponse<OrderDTO.PaymentResponseDTO> payOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderDTO.PaymentRequestDTO requestDTO) {
        OrderDTO.PaymentResponseDTO response = orderService.payOrder(MOCK_USER_ID, id, requestDTO);
        return ApiResponse.success("支付成功", response);
    }
}
