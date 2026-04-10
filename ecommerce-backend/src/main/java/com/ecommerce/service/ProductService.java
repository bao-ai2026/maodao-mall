package com.ecommerce.service;

import com.alibaba.fastjson.JSON;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.ProductRepository;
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

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 商品服务
 */
@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RedisUtil redisUtil;

    private static final String PRODUCT_CACHE_PREFIX = "product:info:";
    private static final String PRODUCT_LIST_CACHE_PREFIX = "product:list:";

    /**
     * 创建商品
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createProduct(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO, product);

        if (productDTO.getStatus() != null) {
            product.setStatus(Product.ProductStatus.valueOf(productDTO.getStatus()));
        }

        Product savedProduct = productRepository.save(product);
        log.info("创建商品成功, 商品ID: {}", savedProduct.getId());

        // 缓存商品信息
        cacheProduct(savedProduct);

        return savedProduct.getId();
    }

    /**
     * 更新商品
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        BeanUtils.copyProperties(productDTO, product);
        if (productDTO.getStatus() != null) {
            product.setStatus(Product.ProductStatus.valueOf(productDTO.getStatus()));
        }

        productRepository.save(product);
        log.info("更新商品成功, 商品ID: {}", id);

        // 更新缓存
        cacheProduct(product);
        // 清除列表缓存
        clearProductListCache();
    }

    /**
     * 删除商品
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        productRepository.delete(product);
        log.info("删除商品成功, 商品ID: {}", id);

        // 删除缓存
        redisUtil.delete(PRODUCT_CACHE_PREFIX + id);
        clearProductListCache();
    }

    /**
     * 查询商品详情
     */
    public ProductDTO.ProductResponseDTO getProductById(Long id) {
        // 先从缓存获取
        String cacheKey = PRODUCT_CACHE_PREFIX + id;
        String cachedProduct = redisUtil.get(cacheKey);

        if (cachedProduct != null) {
            return JSON.parseObject(cachedProduct, ProductDTO.ProductResponseDTO.class);
        }

        // 从数据库查询
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        ProductDTO.ProductResponseDTO responseDTO = convertToResponseDTO(product);

        // 缓存商品信息
        redisUtil.set(cacheKey, JSON.toJSONString(responseDTO), 1, TimeUnit.HOURS);

        return responseDTO;
    }

    /**
     * 查询商品列表（分页）
     */
    public Page<ProductDTO.ProductResponseDTO> getProductList(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<Product> productPage;
        if (keyword != null && !keyword.trim().isEmpty()) {
            productPage = productRepository.searchByNameAndStatus(keyword, Product.ProductStatus.ON_SHELF, pageable);
        } else {
            productPage = productRepository.findAllOnShelf(pageable);
        }

        return productPage.map(this::convertToResponseDTO);
    }

    /**
     * 根据ID列表查询商品
     */
    public List<Product> getProductsByIds(List<Long> ids) {
        return productRepository.findByIdIn(ids);
    }

    /**
     * 扣减库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        if (product.getStock() < quantity) {
            throw new BusinessException(400, "商品库存不足");
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        log.info("扣减库存成功, 商品ID: {}, 扣减数量: {}", productId, quantity);
    }

    /**
     * 恢复库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void restoreStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));

        product.setStock(product.getStock() + quantity);
        productRepository.save(product);

        log.info("恢复库存成功, 商品ID: {}, 恢复数量: {}", productId, quantity);
    }

    /**
     * 缓存商品信息
     */
    private void cacheProduct(Product product) {
        String cacheKey = PRODUCT_CACHE_PREFIX + product.getId();
        ProductDTO.ProductResponseDTO responseDTO = convertToResponseDTO(product);
        redisUtil.set(cacheKey, JSON.toJSONString(responseDTO), 1, TimeUnit.HOURS);
    }

    /**
     * 清除商品列表缓存
     */
    private void clearProductListCache() {
        // 简化处理：实际项目中应该清除所有列表缓存
        log.info("清除商品列表缓存");
    }

    /**
     * 转换为响应DTO
     */
    private ProductDTO.ProductResponseDTO convertToResponseDTO(Product product) {
        ProductDTO.ProductResponseDTO responseDTO = new ProductDTO.ProductResponseDTO();
        BeanUtils.copyProperties(product, responseDTO);
        return responseDTO;
    }
}
