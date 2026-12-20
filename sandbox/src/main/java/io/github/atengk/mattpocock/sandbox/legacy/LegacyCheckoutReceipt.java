package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.List;
import java.util.Objects;

/**
 * 遗留结账门面返回的不可变结账回执快照
 * 作为 LegacyCheckoutFacade 公共接缝的稳定输出结构，用于行为锁定回归测试在重构前后等价校验
 *
 * @param checkoutId     结账单唯一标识
 * @param buyerId        买家标识
 * @param skuCode        商品编码
 * @param quantity       购买数量
 * @param originalAmount 商品原始总额（不含运费）
 * @param totalDiscount  实际生效的总优惠金额（不超过商品原始总额）
 * @param shippingFee    运费金额
 * @param payableAmount  最终实付金额（零元兜底后的商品实付 + 运费）
 * @param status         当前结账状态（CREATED / PAID / CANCELLED）
 * @param appliedCoupons 已应用的用户券标识列表（不可变）
 * @author Ateng
 * @since 2026-12-20
 */
public record LegacyCheckoutReceipt(
        String checkoutId,
        String buyerId,
        String skuCode,
        int quantity,
        Money originalAmount,
        Money totalDiscount,
        Money shippingFee,
        Money payableAmount,
        String status,
        List<String> appliedCoupons
) {

    public LegacyCheckoutReceipt {
        Objects.requireNonNull(checkoutId, "checkoutId 不能为空");
        Objects.requireNonNull(buyerId, "buyerId 不能为空");
        Objects.requireNonNull(skuCode, "skuCode 不能为空");
        Objects.requireNonNull(originalAmount, "originalAmount 不能为空");
        Objects.requireNonNull(totalDiscount, "totalDiscount 不能为空");
        Objects.requireNonNull(shippingFee, "shippingFee 不能为空");
        Objects.requireNonNull(payableAmount, "payableAmount 不能为空");
        Objects.requireNonNull(status, "status 不能为空");
        appliedCoupons = appliedCoupons == null ? List.of() : List.copyOf(appliedCoupons);
    }
}
