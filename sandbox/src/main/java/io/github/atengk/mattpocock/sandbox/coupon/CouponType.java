package io.github.atengk.mattpocock.sandbox.coupon;

/**
 * 优惠券模板类型（对应 sandbox/GLOSSARY.md 优惠叠加规则）
 * 单笔订单最多叠加 1 张平台满减券与 1 张店铺直减券，同类型严禁叠加
 *
 * @author Ateng
 * @since 2026-12-20
 */
public enum CouponType {

    /** 平台满减券 */
    PLATFORM_THRESHOLD,

    /** 店铺直减券 */
    STORE_INSTANT
}
