package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.List;

/**
 * 优惠券计价与叠加规则唯一公共接缝（Seam）
 * 集中收口单券门槛校验、归属与有效期拦截、跨类型叠加约束与零元兜底保护
 *
 * @author Ateng
 * @since 2026-12-20
 */
public interface CouponPricingSeam {

    /**
     * 校验待选用户券实例并计算订单最终优惠与实付金额
     *
     * @param buyerId        当前下单买家标识（不可为空白）
     * @param originalAmount 订单原始金额（不可为空）
     * @param userCoupons    待选用户券实例列表（不可为空且不含空元素，允许为空列表）
     * @param evaluatedAt    确定性计价评估时刻（用于校验模板有效时间窗，不可为空）
     * @return 不可变计价结果（含原价、总优惠、零元兜底实付金额与已应用券标识列表）
     * @throws CouponPricingException 当任一入参或用户券违反门槛、归属、状态、时效或叠加规则时抛出
     */
    CouponPricingResult price(
            String buyerId,
            Money originalAmount,
            List<UserCoupon> userCoupons,
            Instant evaluatedAt
    );
}
