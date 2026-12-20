package io.github.atengk.mattpocock.sandbox.order;

/**
 * 订单履约领域语义异常基类
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class OrderDomainException extends RuntimeException {

    public OrderDomainException(String message) {
        super(message);
    }
}
