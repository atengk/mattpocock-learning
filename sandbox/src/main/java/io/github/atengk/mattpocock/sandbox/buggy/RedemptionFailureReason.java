package io.github.atengk.mattpocock.sandbox.buggy;

/**
 * 优惠券核销业务失败原因分类
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum RedemptionFailureReason {

    /** 请求参数非法 */
    INVALID_REQUEST,

    /** 目标用户券实例不存在 */
    COUPON_NOT_FOUND,

    /** 用户券实例不属于请求买家 */
    NOT_OWNER,

    /** 用户券实例已被核销，严禁重复核销 */
    ALREADY_REDEEMED,

    /** 用户券实例已过期 */
    COUPON_EXPIRED
}
