package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 浅模块反面案例第 2 层：无实质领域抽象的薄转发管理器
 * 架构病灶：把强类型参数塞进弱类型 Map<String, Object>，机械转发给 Validator、DiscountHelper 与 Repository，
 * 删除测试（Deletion Test）完全不及格：删掉该层不会增加任何外层复杂度。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class LegacyCheckoutManager {

    private final LegacyOrderValidator validator;
    private final LegacyCheckoutRepository repository;

    public LegacyCheckoutManager(LegacyOrderValidator validator, LegacyCheckoutRepository repository) {
        this.validator = validator;
        this.repository = repository;
    }

    /**
     * 拼装零散 Map 上下文并执行结账流程
     *
     * @param context 弱类型结账参数袋
     * @return 结账回执快照
     */
    public LegacyCheckoutReceipt executeCheckout(Map<String, Object> context) {
        validator.validateCheckoutContext(context);

        String buyerId = ((String) context.get("buyerId")).trim();
        String skuCode = ((String) context.get("skuCode")).trim();
        int quantity = (Integer) context.get("quantity");
        Money unitPrice = (Money) context.get("unitPrice");
        String platformCouponId = (String) context.get("platformCouponId");
        Money platformThreshold = (Money) context.get("platformThreshold");
        Money platformDiscount = (Money) context.get("platformDiscount");
        String storeCouponId = (String) context.get("storeCouponId");
        Money storeDiscount = (Money) context.get("storeDiscount");
        boolean vipMember = Boolean.TRUE.equals(context.get("vipMember"));
        boolean expressShipping = Boolean.TRUE.equals(context.get("expressShipping"));

        Money originalAmount = unitPrice.multiply(quantity);
        Money appliedPlatform = LegacyDiscountHelper.resolvePlatformDiscount(
                originalAmount, platformCouponId, platformThreshold, platformDiscount);
        Money appliedStore = LegacyDiscountHelper.resolveStoreDiscount(storeCouponId, storeDiscount);
        Money totalDiscount = LegacyDiscountHelper.capDiscountAtOriginal(
                originalAmount, appliedPlatform, appliedStore);
        Money shippingFee = LegacyDiscountHelper.resolveShippingFee(originalAmount, vipMember, expressShipping);
        Money payableAmount = originalAmount.subtractFloorZero(totalDiscount).add(shippingFee);

        List<String> appliedCoupons = new ArrayList<>();
        if (platformCouponId != null && !platformCouponId.isBlank()) {
            appliedCoupons.add(platformCouponId.trim());
        }
        if (storeCouponId != null && !storeCouponId.isBlank()) {
            appliedCoupons.add(storeCouponId.trim());
        }

        String checkoutId = "CHK-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
        Map<String, Object> persisted = new HashMap<>();
        persisted.put("checkoutId", checkoutId);
        persisted.put("buyerId", buyerId);
        persisted.put("skuCode", skuCode);
        persisted.put("quantity", quantity);
        persisted.put("originalAmount", originalAmount);
        persisted.put("totalDiscount", totalDiscount);
        persisted.put("shippingFee", shippingFee);
        persisted.put("payableAmount", payableAmount);
        persisted.put("status", "CREATED");
        persisted.put("appliedCoupons", List.copyOf(appliedCoupons));

        repository.saveRaw(checkoutId, persisted);
        return toReceipt(persisted);
    }

    /**
     * 仅预览商品优惠总额（重复编排 Helper 逻辑）
     *
     * @param originalAmount    商品原价
     * @param platformCouponId  平台券标识
     * @param platformThreshold 平台券门槛
     * @param platformDiscount  平台券面额
     * @param storeCouponId     店铺券标识
     * @param storeDiscount     店铺券面额
     * @return 截顶后的总优惠金额
     */
    public Money calculateDiscountPreview(
            Money originalAmount,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount,
            String storeCouponId,
            Money storeDiscount
    ) {
        Money appliedPlatform = LegacyDiscountHelper.resolvePlatformDiscount(
                originalAmount, platformCouponId, platformThreshold, platformDiscount);
        Money appliedStore = LegacyDiscountHelper.resolveStoreDiscount(storeCouponId, storeDiscount);
        return LegacyDiscountHelper.capDiscountAtOriginal(originalAmount, appliedPlatform, appliedStore);
    }

    /**
     * 标记结账单已支付（直接修改底层可变 Map）
     *
     * @param checkoutId 结账单标识
     * @return 更新后的回执快照
     */
    public LegacyCheckoutReceipt transitionToPaid(String checkoutId) {
        Map<String, Object> record = requireExistingRecord(checkoutId);
        validator.requireStatus((String) record.get("status"), "CREATED", "支付确认");
        record.put("status", "PAID");
        return toReceipt(record);
    }

    /**
     * 支付前撤单（直接修改底层可变 Map）
     *
     * @param checkoutId 结账单标识
     * @return 更新后的回执快照
     */
    public LegacyCheckoutReceipt transitionToCancelled(String checkoutId) {
        Map<String, Object> record = requireExistingRecord(checkoutId);
        validator.requireStatus((String) record.get("status"), "CREATED", "支付前撤单");
        record.put("status", "CANCELLED");
        return toReceipt(record);
    }

    /**
     * 查询结账单回执
     *
     * @param checkoutId 结账单标识
     * @return 结账回执 Optional
     */
    public Optional<LegacyCheckoutReceipt> findById(String checkoutId) {
        if (checkoutId == null || checkoutId.isBlank()) {
            return Optional.empty();
        }
        Map<String, Object> record = repository.findRawById(checkoutId.trim());
        return record == null ? Optional.empty() : Optional.of(toReceipt(record));
    }

    private Map<String, Object> requireExistingRecord(String checkoutId) {
        if (checkoutId == null || checkoutId.isBlank()) {
            throw new IllegalArgumentException("结账单标识不能为空");
        }
        Map<String, Object> record = repository.findRawById(checkoutId.trim());
        if (record == null) {
            throw new IllegalArgumentException("结账单不存在: " + checkoutId);
        }
        return record;
    }

    @SuppressWarnings("unchecked")
    private LegacyCheckoutReceipt toReceipt(Map<String, Object> record) {
        return new LegacyCheckoutReceipt(
                (String) record.get("checkoutId"),
                (String) record.get("buyerId"),
                (String) record.get("skuCode"),
                (Integer) record.get("quantity"),
                (Money) record.get("originalAmount"),
                (Money) record.get("totalDiscount"),
                (Money) record.get("shippingFee"),
                (Money) record.get("payableAmount"),
                (String) record.get("status"),
                (List<String>) record.get("appliedCoupons")
        );
    }
}
