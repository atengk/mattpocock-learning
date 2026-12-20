package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.List;

/**
 * 履约订单对外只读快照（DTO 边界对象，严禁对外暴露持久化实体或可变聚合）
 *
 * @param orderId        订单唯一标识
 * @param buyerId        买家标识
 * @param lines          不可变商品明细列表
 * @param originalAmount 订单商品原始总额
 * @param discountAmount 实际抵扣优惠总额（不超过原始总额）
 * @param payableAmount  零元兜底后的最终实付金额
 * @param status         当前履约状态
 * @param lockedCouponId 关联锁定的用户券实例标识（无券时为 null）
 * @param couponReleased 关联用户券是否已因支付前撤单释放
 * @param createdAt      创建时间
 * @param updatedAt      最后更新时间
 * @author Ateng
 * @since 2026-12-20
 */
public record OrderSnapshot(
        String orderId,
        String buyerId,
        List<OrderLine> lines,
        Money originalAmount,
        Money discountAmount,
        Money payableAmount,
        OrderStatus status,
        String lockedCouponId,
        boolean couponReleased,
        Instant createdAt,
        Instant updatedAt
) {

    public OrderSnapshot {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }
}
