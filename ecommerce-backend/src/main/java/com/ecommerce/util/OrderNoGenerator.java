package com.ecommerce.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单编号生成工具类
 */
public class OrderNoGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成订单编号
     * 格式：时间戳(14位) + 随机数(6位)
     */
    public static String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        return timestamp + random;
    }

    /**
     * 生成交易流水号
     * 格式：TXN + 时间戳(14位) + 随机数(6位)
     */
    public static String generateTransactionNo() {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        return "TXN" + timestamp + random;
    }
}
