package io.github.atengk.mattpocock.sandbox.coupon;

/**
 * 用户券实例生命周期状态（对应 sandbox/GLOSSARY.md：AVAILABLE -> LOCKED -> REDEEMED / EXPIRED）
 * 仅 AVAILABLE 状态允许参与下单计价
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum UserCouponStatus {

    /** 可用 */
    AVAILABLE,

    /** 已锁定（关联未支付订单） */
    LOCKED,

    /** 已核销 */
    REDEEMED,

    /** 已过期 */
    EXPIRED
}
