package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.List;

/**
 * 优惠券计价接缝 TDD 练手初始骨架
 * 运行 `mvn test -Plab-tdd` 将触发 4 个垂直切片规格测试精准变红；
 * 请按 `sandbox/.scratch/coupon-stacking/issues/01~04` 逐片红→绿实现，
 * 或参照脱离主编译路径的 `sandbox/solutions/coupon/DefaultCouponPricingSeam.java`。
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
        throw new UnsupportedOperationException(
                "TDD 练手骨架尚未实现：请运行 mvn test -Plab-tdd 并按 01~04 垂直切片逐步转绿"
        );
    }
}
