package io.github.atengk.mattpocock.sandbox.buggy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.Objects;

/**
 * 并发核销排障靶场内的不可变用户券实例快照（遵循 ADR-0002 与 coupon/order 自治解耦）
 *
 * @param userCouponId 用户券实例唯一标识
 * @param ownerBuyerId 归属买家标识
 * @param faceValue    券面额（必须大于 0.00）
 * @param status       当前状态
 * @author Ateng
 * @since 2026-12-20
 */
public record RedeemableUserCoupon(
        String userCouponId,
        String ownerBuyerId,
        Money faceValue,
        RedeemableCouponStatus status
) {

    public RedeemableUserCoupon {
        if (userCouponId == null || userCouponId.isBlank()) {
            throw new IllegalArgumentException("用户券实例标识不能为空");
        }
        if (ownerBuyerId == null || ownerBuyerId.isBlank()) {
            throw new IllegalArgumentException("归属买家标识不能为空");
        }
        userCouponId = userCouponId.trim();
        ownerBuyerId = ownerBuyerId.trim();
        Objects.requireNonNull(faceValue, "券面额不能为空");
        if (faceValue.isZero()) {
            throw new IllegalArgumentException("券面额必须大于 0.00");
        }
        Objects.requireNonNull(status, "用户券状态不能为空");
    }

    /**
     * 返回标记为已核销的新不可变快照
     *
     * @return 状态为 REDEEMED 的新实例
     */
    public RedeemableUserCoupon markRedeemed() {
        return new RedeemableUserCoupon(userCouponId, ownerBuyerId, faceValue, RedeemableCouponStatus.REDEEMED);
    }
}
