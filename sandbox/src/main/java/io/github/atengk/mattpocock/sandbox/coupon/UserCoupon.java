package io.github.atengk.mattpocock.sandbox.coupon;

import java.util.Objects;

/**
 * 用户券实例不可变值对象（对应 sandbox/GLOSSARY.md：UserCoupon）
 * 表示发放到特定买家账户下的单张归属凭证及其当前状态
 *
 * @param userCouponId 用户券实例唯一标识
 * @param ownerBuyerId 归属买家标识
 * @param template     关联的优惠券模板规则
 * @param status       当前用户券实例状态
 * @author Ateng
 * @since 2026-12-20
 */
public record UserCoupon(
        String userCouponId,
        String ownerBuyerId,
        CouponTemplate template,
        UserCouponStatus status
) {

    public UserCoupon {
        if (userCouponId == null || userCouponId.isBlank()) {
            throw new IllegalArgumentException("用户券实例标识不能为空");
        }
        if (ownerBuyerId == null || ownerBuyerId.isBlank()) {
            throw new IllegalArgumentException("用户券归属买家不能为空");
        }
        userCouponId = userCouponId.trim();
        ownerBuyerId = ownerBuyerId.trim();
        Objects.requireNonNull(template, "优惠券模板不能为空");
        Objects.requireNonNull(status, "用户券状态不能为空");
    }
}
