package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 优惠券计价接缝参考实现（位于脱离 Maven 编译路径的 sandbox/solutions/）
 * 完整覆盖 4 个垂直切片：单券门槛校验、归属/状态/有效期拦截、最多 1 平台券 + 1 店铺券叠加约束与零元兜底保护。
 * 替换 `sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java` 后，
 * 运行 `mvn test -Plab-tdd` 即可 100% 转绿。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class DefaultCouponPricingSeam implements CouponPricingSeam {

    @Override
    public CouponPricingResult price(
            String buyerId,
            Money originalAmount,
            List<UserCoupon> userCoupons,
            Instant evaluatedAt
    ) {
        if (buyerId == null || buyerId.isBlank() || originalAmount == null || userCoupons == null || evaluatedAt == null) {
            throw new CouponPricingException(CouponRejectionReason.INVALID_INPUT, "计价入参不能为空");
        }

        // 1. 逐张校验去重、买家归属、可用状态、有效时间窗、使用门槛与同类型叠加约束
        String normalizedBuyer = buyerId.trim();
        Set<String> seenCouponIds = new HashSet<>();
        Set<CouponType> seenTypes = EnumSet.noneOf(CouponType.class);
        Money rawDiscount = Money.zero();
        List<String> appliedIds = new ArrayList<>();

        for (UserCoupon coupon : userCoupons) {
            if (coupon == null) {
                throw new CouponPricingException(CouponRejectionReason.INVALID_INPUT, "待选用户券实例列表不能包含空元素");
            }
            if (!seenCouponIds.add(coupon.userCouponId())) {
                throw new CouponPricingException(
                        CouponRejectionReason.DUPLICATE_COUPON,
                        "用户券 " + coupon.userCouponId() + " 不能在同一订单中重复提交"
                );
            }
            if (!coupon.ownerBuyerId().equals(normalizedBuyer)) {
                throw new CouponPricingException(
                        CouponRejectionReason.NOT_OWNER,
                        "用户券 " + coupon.userCouponId() + " 不属于当前买家 " + normalizedBuyer
                );
            }
            if (coupon.status() != UserCouponStatus.AVAILABLE) {
                throw new CouponPricingException(
                        CouponRejectionReason.COUPON_UNAVAILABLE,
                        "用户券 " + coupon.userCouponId() + " 当前状态为 " + coupon.status() + "，不可使用"
                );
            }
            CouponTemplate template = coupon.template();
            if (evaluatedAt.isBefore(template.validFrom()) || evaluatedAt.isAfter(template.validUntil())) {
                throw new CouponPricingException(
                        CouponRejectionReason.COUPON_EXPIRED,
                        "用户券 " + coupon.userCouponId() + " 在评估时刻 " + evaluatedAt + " 不在有效时间窗内"
                );
            }
            if (!originalAmount.isGreaterThanOrEqualTo(template.threshold())) {
                throw new CouponPricingException(
                        CouponRejectionReason.THRESHOLD_NOT_MET,
                        "订单原价 " + originalAmount + " 未达到优惠券门槛 " + template.threshold()
                );
            }
            if (!seenTypes.add(template.type())) {
                throw new CouponPricingException(
                        CouponRejectionReason.STACKING_LIMIT_EXCEEDED,
                        "同类型优惠券 " + template.type() + " 不可在一笔订单中叠加使用"
                );
            }
            rawDiscount = rawDiscount.add(template.faceValue());
            appliedIds.add(coupon.userCouponId());
        }

        // 2. 应用零元兜底保护：总优惠金额截顶不超过订单原价，实付金额绝不为负
        Money effectiveDiscount = rawDiscount.isGreaterThanOrEqualTo(originalAmount) ? originalAmount : rawDiscount;
        Money payable = originalAmount.subtractFloorZero(effectiveDiscount);
        return new CouponPricingResult(originalAmount, effectiveDiscount, payable, appliedIds);
    }
}
