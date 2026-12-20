package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.Map;

/**
 * 浅模块反面案例第 4 层：与外层重复校验空值、归属与状态的薄校验器
 * 架构病灶：校验逻辑同时散落在 Facade、Manager 与 Validator 中，修改一条规则必须多处同步（低局部性）
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class LegacyOrderValidator {

    /**
     * 校验结账上下文中的基础字段与用券归属状态
     *
     * @param context 由外层拼装的零散 Map 上下文
     */
    public void validateCheckoutContext(Map<String, Object> context) {
        String buyerId = (String) context.get("buyerId");
        String skuCode = (String) context.get("skuCode");
        Integer quantity = (Integer) context.get("quantity");
        Money unitPrice = (Money) context.get("unitPrice");

        if (buyerId == null || buyerId.isBlank()) {
            throw new IllegalArgumentException("买家标识不能为空");
        }
        if (skuCode == null || skuCode.isBlank()) {
            throw new IllegalArgumentException("商品编码不能为空");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("商品数量必须大于 0");
        }
        if (unitPrice == null || unitPrice.isZero()) {
            throw new IllegalArgumentException("商品单价必须大于 0.00");
        }

        String platformCouponId = (String) context.get("platformCouponId");
        String storeCouponId = (String) context.get("storeCouponId");
        boolean hasAnyCoupon = (platformCouponId != null && !platformCouponId.isBlank())
                || (storeCouponId != null && !storeCouponId.isBlank());
        if (hasAnyCoupon) {
            String couponOwnerId = (String) context.get("couponOwnerId");
            Boolean couponActive = (Boolean) context.get("couponActive");
            if (couponOwnerId == null || !couponOwnerId.trim().equals(buyerId.trim())) {
                throw new IllegalArgumentException("用户券实例不属于当前下单买家");
            }
            if (!Boolean.TRUE.equals(couponActive)) {
                throw new IllegalArgumentException("用户券实例不可用或已过期");
            }
        }
    }

    /**
     * 校验状态流转前置条件（重复存在于 Facade 与 Validator）
     *
     * @param currentStatus 当前状态文本
     * @param expected      允许的前置状态
     * @param actionName    操作描述
     */
    public void requireStatus(String currentStatus, String expected, String actionName) {
        if (!expected.equals(currentStatus)) {
            throw new IllegalStateException("当前状态为 " + currentStatus + "，不允许执行" + actionName);
        }
    }
}
