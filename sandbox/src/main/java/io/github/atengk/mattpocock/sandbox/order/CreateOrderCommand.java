package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.List;

/**
 * 创建履约订单命令值对象
 *
 * @param buyerId        买家标识（非空）
 * @param lines          商品明细列表（至少包含 1 项）
 * @param discountAmount 预计优惠扣减总额（为空时默认 0.00，超额时由模块执行零元兜底）
 * @param lockedCouponId 下单时锁定的用户券实例标识（可选，无用券时为 null）
 * @author Ateng
 * @since 2026-12-20
 */
public record CreateOrderCommand(
        String buyerId,
        List<OrderLine> lines,
        Money discountAmount,
        String lockedCouponId
) {

    public CreateOrderCommand {
        if (buyerId == null || buyerId.isBlank()) {
            throw new InvalidOrderException("买家标识不能为空");
        }
        if (lines == null || lines.isEmpty()) {
            throw new InvalidOrderException("订单商品明细不能为空");
        }
        if (lines.stream().anyMatch(line -> line == null)) {
            throw new InvalidOrderException("订单商品明细不能包含空项");
        }
        lines = List.copyOf(lines);
        discountAmount = discountAmount == null ? Money.zero() : discountAmount;
        lockedCouponId = (lockedCouponId == null || lockedCouponId.isBlank()) ? null : lockedCouponId.trim();
    }
}
