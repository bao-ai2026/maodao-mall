package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.service.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商品控制器
 */
@Slf4j
@Api(tags = "商品管理")
@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 查询商品列表
     */
    @ApiOperation("查询商品列表")
    @GetMapping
    public ApiResponse<Page<ProductDTO.ProductResponseDTO>> getProductList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<ProductDTO.ProductResponseDTO> productPage = productService.getProductList(page, size, keyword);
        return ApiResponse.success(productPage);
    }

    /**
     * 查询商品详情
     */
    @ApiOperation("查询商品详情")
    @GetMapping("/{id}")
    public ApiResponse<ProductDTO.ProductResponseDTO> getProductById(@PathVariable Long id) {
        ProductDTO.ProductResponseDTO product = productService.getProductById(id);
        return ApiResponse.success(product);
    }

    /**
     * 创建商品（管理员）
     */
    @ApiOperation("创建商品")
    @PostMapping
    public ApiResponse<Long> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        Long productId = productService.createProduct(productDTO);
        return ApiResponse.success("商品创建成功", productId);
    }

    /**
     * 更新商品（管理员）
     */
    @ApiOperation("更新商品")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateProduct(@PathVariable Long id,
                                           @Valid @RequestBody ProductDTO productDTO) {
        productService.updateProduct(id, productDTO);
        return ApiResponse.success("商品更新成功", null);
    }

    /**
     * 删除商品（管理员）
     */
    @ApiOperation("删除商品")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.success("商品删除成功", null);
    }
}
