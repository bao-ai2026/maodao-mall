package com.ecommerce.mq.producer;

import com.alibaba.fastjson.JSON;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 订单消息生产者
 */
@Component
public class OrderMessageProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderMessageProducer.class);

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    private static final String TOPIC_ORDER_CREATE = "ORDER_CREATE";
    private static final String TOPIC_ORDER_CANCEL = "ORDER_CANCEL";
    private static final String TOPIC_PAYMENT_SUCCESS = "PAYMENT_SUCCESS";
    private static final String TOPIC_INVENTORY_DEDUCT = "INVENTORY_DEDUCT";
    private static final String TOPIC_INVENTORY_RESTORE = "INVENTORY_RESTORE";

    /**
     * 发送订单创建消息
     */
    public void sendOrderCreateMessage(Long orderId) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", orderId);

        sendMessage(TOPIC_ORDER_CREATE, messageData);
        log.info("发送订单创建消息, 订单ID: {}", orderId);
    }

    /**
     * 发送订单取消消息
     */
    public void sendOrderCancelMessage(Long orderId) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", orderId);

        sendMessage(TOPIC_ORDER_CANCEL, messageData);
        log.info("发送订单取消消息, 订单ID: {}", orderId);
    }

    /**
     * 发送支付成功消息
     */
    public void sendPaymentSuccessMessage(Long orderId) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", orderId);

        sendMessage(TOPIC_PAYMENT_SUCCESS, messageData);
        log.info("发送支付成功消息, 订单ID: {}", orderId);
    }

    /**
     * 发送库存扣减消息
     */
    public void sendInventoryDeductMessage(Long productId, Integer quantity, Long orderId) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("productId", productId);
        messageData.put("quantity", quantity);
        messageData.put("orderId", orderId);

        sendMessage(TOPIC_INVENTORY_DEDUCT, messageData);
        log.info("发送库存扣减消息, 商品ID: {}, 数量: {}", productId, quantity);
    }

    /**
     * 发送库存恢复消息
     */
    public void sendInventoryRestoreMessage(Long productId, Integer quantity, Long orderId) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("productId", productId);
        messageData.put("quantity", quantity);
        messageData.put("orderId", orderId);

        sendMessage(TOPIC_INVENTORY_RESTORE, messageData);
        log.info("发送库存恢复消息, 商品ID: {}, 数量: {}", productId, quantity);
    }

    /**
     * 发送消息
     */
    private void sendMessage(String topic, Map<String, Object> data) {
        Map<String, Object> message = new HashMap<>();
        message.put("messageId", UUID.randomUUID().toString());
        message.put("eventType", topic);
        message.put("timestamp", System.currentTimeMillis());
        message.put("data", data);

        Message<String> msg = MessageBuilder.withPayload(JSON.toJSONString(message)).build();
        rocketMQTemplate.send(topic, msg);
    }
}
