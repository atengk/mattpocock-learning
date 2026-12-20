package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

/**
 * 浅模块反面案例第 3 层：过程式静态计价工具类
 * 架构病灶：把满减门槛校验、优惠叠加、零元截断与运费规则切碎成零散静态方法，调用方必须自己拼装顺序
 *
 * @author Ateng
 * @since 2026-12-20
 */
public final class LegacyDiscountHelper {

    private static final Money FREE_SHIPPING_THRESHOLD = Money.ofYuan("199.00");
    private static final Money STANDARD_SHIPPING_FEE = Money.ofYuan("10.00");
    private static final Money EXPRESS_SHIPPING_FEE = Money.ofYuan("25.00");

    private LegacyDiscountHelper() {
    }

    /**
     * 校验平台满减券门槛并计算平台券面额
     *
     * @param originalAmount    商品原价
     * @param platformCouponId  平台券标识（可为空）
     * @param platformThreshold 平台券门槛
     * @param platformDiscount  平台券面额
     * @return 生效的平台券优惠额
     */
    public static Money resolvePlatformDiscount(
            Money originalAmount,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount
    ) {
        if (platformCouponId == null || platformCouponId.isBlank()) {
            return Money.zero();
        }
        Money required = platformThreshold == null ? Money.zero() : platformThreshold;
        Money discount = platformDiscount == null ? Money.zero() : platformDiscount;
        if (!originalAmount.isGreaterThanOrEqualTo(required)) {
            throw new IllegalArgumentException("订单商品原价未达到平台满减券门槛: " + required);
        }
        return discount;
    }

    /**
     * 计算店铺直减券面额
     *
     * @param storeCouponId 店铺券标识（可为空）
     * @param storeDiscount 店铺券面额
     * @return 生效的店铺券优惠额
     */
    public static Money resolveStoreDiscount(String storeCouponId, Money storeDiscount) {
        if (storeCouponId == null || storeCouponId.isBlank()) {
            return Money.zero();
        }
        return storeDiscount == null ? Money.zero() : storeDiscount;
    }

    /**
     * 汇总两类优惠并执行零元兜底截顶（优惠总额不超过商品原价）
     *
     * @param originalAmount   商品原价
     * @param platformDiscount 平台券优惠
     * @param storeDiscount    店铺券优惠
     * @return 截顶后的有效总优惠金额
     */
    public static Money capDiscountAtOriginal(Money originalAmount, Money platformDiscount, Money storeDiscount) {
        Money raw = platformDiscount.add(storeDiscount);
        return raw.isGreaterThanOrEqualTo(originalAmount) ? originalAmount : raw;
    }

    /**
     * 计算运费（加急固定 25.00；普通配送满足 VIP 或商品原价 >= 199.00 免邮，否则 10.00）
     *
     * @param originalAmount  商品原价
     * @param vipMember       是否 VIP 会员
     * @param expressShipping 是否加急配送
     * @return 运费金额
     */
    public static Money resolveShippingFee(Money originalAmount, boolean vipMember, boolean expressShipping) {
        if (expressShipping) {
            return EXPRESS_SHIPPING_FEE;
        }
        if (vipMember || originalAmount.isGreaterThanOrEqualTo(FREE_SHIPPING_THRESHOLD)) {
            return Money.zero();
        }
        return STANDARD_SHIPPING_FEE;
    }
}
