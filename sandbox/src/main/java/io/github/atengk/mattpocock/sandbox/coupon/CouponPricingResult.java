package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.List;
import java.util.Objects;

/**
 * 优惠券计价结果不可变快照
 * 保证 appliedUserCouponIds 永不为 null（无用券时返回空列表）且实付金额满足零元兜底保护
 *
 * @param originalAmount       订单原始金额
 * @param totalDiscount        实际生效的总优惠金额（不超过订单原始金额）
 * @param payableAmount        最终实付金额（最低 0.00，绝不为负）
 * @param appliedUserCouponIds 成功应用的用户券实例标识列表（不可变）
 * @author Ateng
 * @since 2026-12-20
 */
public record CouponPricingResult(
        Money originalAmount,
        Money totalDiscount,
        Money payableAmount,
        List<String> appliedUserCouponIds
) {

    public CouponPricingResult {
        Objects.requireNonNull(originalAmount, "订单原始金额不能为空");
        Objects.requireNonNull(totalDiscount, "总优惠金额不能为空");
        Objects.requireNonNull(payableAmount, "实付金额不能为空");
        appliedUserCouponIds = appliedUserCouponIds == null ? List.of() : List.copyOf(appliedUserCouponIds);
    }
}
