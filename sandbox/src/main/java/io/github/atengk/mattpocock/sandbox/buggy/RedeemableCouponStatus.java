package io.github.atengk.mattpocock.sandbox.buggy;

/**
 * 并发排障靶场内用户券实例的可核销状态
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum RedeemableCouponStatus {

    /** 可核销 */
    AVAILABLE,

    /** 已核销（终态，同一用户券实例绝不允许二次核销） */
    REDEEMED,

    /** 已过期（不可核销） */
    EXPIRED
}
