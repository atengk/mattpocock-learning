package io.github.atengk.mattpocock.sandbox.buggy;

import java.util.Objects;

/**
 * 优惠券核销业务拒绝异常
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class CouponRedemptionException extends RuntimeException {

    private final RedemptionFailureReason reason;

    /**
     * 构造携带业务失败原因的核销异常
     *
     * @param reason  失败原因枚举
     * @param message 面向调用方与日志的清晰中文说明
     */
    public CouponRedemptionException(RedemptionFailureReason reason, String message) {
        super(message);
        this.reason = Objects.requireNonNull(reason, "失败原因不能为空");
    }

    /**
     * 获取业务失败原因
     *
     * @return 失败原因枚举
     */
    public RedemptionFailureReason reason() {
        return reason;
    }
}
