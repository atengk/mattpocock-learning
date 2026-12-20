package io.github.atengk.mattpocock.sandbox.coupon;

/**
 * 优惠券计价业务拒绝原因分类
 * 为公共接缝断言提供稳定语义，避免测试耦合脆弱的自然语言文案
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum CouponRejectionReason {

    /** 计价入参非法（如空买家、空金额、空列表或包含空元素） */
    INVALID_INPUT,

    /** 订单原始金额未达到优惠券模板使用门槛 */
    THRESHOLD_NOT_MET,

    /** 用户券实例不属于当前下单买家 */
    NOT_OWNER,

    /** 用户券实例状态非 AVAILABLE（如 LOCKED、REDEEMED 或 EXPIRED） */
    COUPON_UNAVAILABLE,

    /** 评估时刻超出优惠券模板有效时间窗（未生效或已过期） */
    COUPON_EXPIRED,

    /** 同一张用户券实例被重复提交 */
    DUPLICATE_COUPON,

    /** 违反优惠叠加规则（尝试叠加多张同类型优惠券） */
    STACKING_LIMIT_EXCEEDED
}
