package io.github.atengk.mattpocock.sandbox.order;

/**
 * 非法履约订单状态跃迁异常
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class InvalidOrderTransitionException extends OrderDomainException {

    public InvalidOrderTransitionException(String orderId, OrderStatus current, String action, String reason) {
        super("订单 [" + orderId + "] 当前状态为 " + current + "，无法执行 [" + action + "]：" + reason);
    }
}
