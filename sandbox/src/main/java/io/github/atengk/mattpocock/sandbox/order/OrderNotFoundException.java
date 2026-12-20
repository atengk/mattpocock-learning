package io.github.atengk.mattpocock.sandbox.order;

/**
 * 指定履约订单不存在异常
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class OrderNotFoundException extends OrderDomainException {

    public OrderNotFoundException(String orderId) {
        super("履约订单不存在: " + orderId);
    }
}
