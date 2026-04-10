package com.ecommerce.repository;

import com.ecommerce.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 支付流水Repository
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    /**
     * 根据交易流水号查询
     */
    Optional<PaymentTransaction> findByTransactionNo(String transactionNo);

    /**
     * 根据订单ID查询最新的支付流水
     */
    Optional<PaymentTransaction> findFirstByOrderIdOrderByCreateTimeDesc(Long orderId);
}
