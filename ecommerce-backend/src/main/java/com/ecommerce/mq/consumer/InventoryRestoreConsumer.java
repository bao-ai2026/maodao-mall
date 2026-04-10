package com.ecommerce.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ecommerce.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 库存恢复消息消费者
 */
@Component
@RocketMQMessageListener(
        topic = "INVENTORY_RESTORE",
        consumerGroup = "inventory-restore-consumer-group"
)
public class InventoryRestoreConsumer implements RocketMQListener<String> {

    private static final Logger log = LoggerFactory.getLogger(InventoryRestoreConsumer.class);

    @Autowired
    private ProductService productService;

    @Override
    public void onMessage(String message) {
        log.info("收到库存恢复消息: {}", message);

        try {
            Map<String, Object> messageMap = JSON.parseObject(message, new TypeReference<Map<String, Object>>() {});
            Map<String, Object> data = (Map<String, Object>) messageMap.get("data");

            Long productId = Long.valueOf(data.get("productId").toString());
            Integer quantity = Integer.valueOf(data.get("quantity").toString());

            // 恢复库存
            productService.restoreStock(productId, quantity);

            log.info("库存恢复成功, 商品ID: {}, 数量: {}", productId, quantity);
        } catch (Exception e) {
            log.error("库存恢复失败: {}", e.getMessage(), e);
        }
    }
}
