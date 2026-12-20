package io.github.atengk.mattpocock.sandbox.order;

/**
 * 订单请求参数或业务不变量非法异常
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class InvalidOrderException extends OrderDomainException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
