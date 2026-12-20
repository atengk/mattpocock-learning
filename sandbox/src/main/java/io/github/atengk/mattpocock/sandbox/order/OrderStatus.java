package io.github.atengk.mattpocock.sandbox.order;

/**
 * 履约订单全生命周期状态枚举
 * 正向路径：CREATED -> PAID -> ALLOCATED -> SHIPPED -> COMPLETED
 * 逆向终态：CANCELLED（支付前撤单）、REFUNDED（支付后全额退款）
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum OrderStatus {
    CREATED,
    PAID,
    ALLOCATED,
    SHIPPED,
    COMPLETED,
    CANCELLED,
    REFUNDED;

    /**
     * 判断当前状态是否处于已支付且未完结的可全额退款阶段
     *
     * @return 当状态为 PAID、ALLOCATED 或 SHIPPED 时返回 true
     */
    public boolean isRefundable() {
        return this == PAID || this == ALLOCATED || this == SHIPPED;
    }
}
