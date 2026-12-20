package io.github.atengk.mattpocock.sandbox.coupon;

import java.util.Objects;

/**
 * 优惠券计价领域拒绝异常
 * 当待选用户券实例违反门槛、归属、状态、有效期或叠加规则时由公共计价接缝抛出
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class CouponPricingException extends RuntimeException {

    private final CouponRejectionReason reason;

    /**
     * 构造携带明确业务拒绝原因的计价异常
     *
     * @param reason  语义化拒绝原因
     * @param message 面向调用方与排障日志的清晰中文说明
     */
    public CouponPricingException(CouponRejectionReason reason, String message) {
        super(message);
        this.reason = Objects.requireNonNull(reason, "拒绝原因不能为空");
    }

    /**
     * 获取语义化拒绝原因
     *
     * @return 拒绝原因枚举
     */
    public CouponRejectionReason reason() {
        return reason;
    }
}
