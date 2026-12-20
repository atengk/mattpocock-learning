package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 浅模块反面案例第 1 层：宽接口五层透传结账上帝门面（重构演练公共入口）
 * 架构病灶：
 * 1. 结账方法暴露 13 个零散参数，调用方必须了解全部内部字段组合；
 * 2. 仅做浅层重复判空并把参数打包为弱类型 Map，再经 Manager -> DiscountHelper -> Validator -> Repository 五层透传；
 * 3. 同一套行为锁定测试（LegacyCheckoutFacadeTest）在默认构建 100% 绿灯；
 *    替换为 `sandbox/solutions/legacy/LegacyCheckoutFacade.java` 后可安全删除全部 4 个浅包装层并继续全绿。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class LegacyCheckoutFacade {

    private final LegacyCheckoutManager checkoutManager;

    public LegacyCheckoutFacade() {
        this(new LegacyCheckoutManager(new LegacyOrderValidator(), new LegacyCheckoutRepository()));
    }

    public LegacyCheckoutFacade(LegacyCheckoutManager checkoutManager) {
        this.checkoutManager = checkoutManager;
    }

    /**
     * 宽参数结账入口（反面教材：13 个原始参数直接暴露在公共接口）
     *
     * @param buyerId           买家标识
     * @param skuCode           商品编码
     * @param quantity          数量
     * @param unitPrice         单价
     * @param platformCouponId  平台满减券标识（可为空）
     * @param platformThreshold 平台券门槛（可为空）
     * @param platformDiscount  平台券面额（可为空）
     * @param storeCouponId     店铺直减券标识（可为空）
     * @param storeDiscount     店铺券面额（可为空）
     * @param couponOwnerId     用户券归属买家（用券时须等于 buyerId）
     * @param couponActive      用户券是否处于可用且未过期状态
     * @param vipMember         是否 VIP 会员（免普通运费）
     * @param expressShipping   是否加急配送（固定运费 25.00）
     * @return 结账回执快照
     */
    public LegacyCheckoutReceipt checkoutOrder(
            String buyerId,
            String skuCode,
            int quantity,
            Money unitPrice,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount,
            String storeCouponId,
            Money storeDiscount,
            String couponOwnerId,
            boolean couponActive,
            boolean vipMember,
            boolean expressShipping
    ) {
        // 反面示范：外层 Facade 与内层 Validator 重复判空，且把强类型拼成弱类型 Map 透传
        if (buyerId == null || buyerId.isBlank()) {
            throw new IllegalArgumentException("买家标识不能为空");
        }
        Map<String, Object> bag = new HashMap<>();
        bag.put("buyerId", buyerId);
        bag.put("skuCode", skuCode);
        bag.put("quantity", quantity);
        bag.put("unitPrice", unitPrice);
        bag.put("platformCouponId", platformCouponId);
        bag.put("platformThreshold", platformThreshold);
        bag.put("platformDiscount", platformDiscount);
        bag.put("storeCouponId", storeCouponId);
        bag.put("storeDiscount", storeDiscount);
        bag.put("couponOwnerId", couponOwnerId);
        bag.put("couponActive", couponActive);
        bag.put("vipMember", vipMember);
        bag.put("expressShipping", expressShipping);
        return checkoutManager.executeCheckout(bag);
    }

    /**
     * 试算当前订单与用券组合的有效总优惠金额
     *
     * @param originalAmount    商品原价
     * @param platformCouponId  平台券标识
     * @param platformThreshold 平台券门槛
     * @param platformDiscount  平台券面额
     * @param storeCouponId     店铺券标识
     * @param storeDiscount     店铺券面额
     * @return 截顶后的有效总优惠金额
     */
    public Money previewDiscount(
            Money originalAmount,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount,
            String storeCouponId,
            Money storeDiscount
    ) {
        if (originalAmount == null) {
            throw new IllegalArgumentException("商品原价不能为空");
        }
        return checkoutManager.calculateDiscountPreview(
                originalAmount, platformCouponId, platformThreshold, platformDiscount, storeCouponId, storeDiscount);
    }

    /**
     * 确认支付结账单（CREATED -> PAID）
     *
     * @param checkoutId 结账单标识
     * @return 更新后的回执快照
     */
    public LegacyCheckoutReceipt markPaid(String checkoutId) {
        return checkoutManager.transitionToPaid(checkoutId);
    }

    /**
     * 支付前撤单（CREATED -> CANCELLED）
     *
     * @param checkoutId 结账单标识
     * @return 更新后的回执快照
     */
    public LegacyCheckoutReceipt cancelUnpaidCheckout(String checkoutId) {
        return checkoutManager.transitionToCancelled(checkoutId);
    }

    /**
     * 按标识查询结账单回执
     *
     * @param checkoutId 结账单标识
     * @return 回执 Optional
     */
    public Optional<LegacyCheckoutReceipt> findReceipt(String checkoutId) {
        return checkoutManager.findById(checkoutId);
    }
}
