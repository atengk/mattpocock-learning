package io.github.atengk.mattpocock.sandbox.buggy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * 核销记录不可变审计凭证（对应 sandbox/GLOSSARY.md：Redemption）
 * 业务不变量：同一张用户券实例全生命周期至多生成 1 条有效核销记录
 *
 * @param redemptionId   核销凭证唯一标识
 * @param userCouponId   被核销的用户券实例标识
 * @param orderId        关联订单标识
 * @param buyerId        核销买家标识
 * @param redeemedAmount 核销面额
 * @param redeemedAt     核销发生时刻
 * @author Ateng
 * @since 2026-12-20
 */
public record RedemptionRecord(
        String redemptionId,
        String userCouponId,
        String orderId,
        String buyerId,
        Money redeemedAmount,
        Instant redeemedAt
) {

    public RedemptionRecord {
        if (redemptionId == null || redemptionId.isBlank()) {
            throw new IllegalArgumentException("核销记录标识不能为空");
        }
        if (userCouponId == null || userCouponId.isBlank()) {
            throw new IllegalArgumentException("用户券实例标识不能为空");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("订单标识不能为空");
        }
        if (buyerId == null || buyerId.isBlank()) {
            throw new IllegalArgumentException("买家标识不能为空");
        }
        redemptionId = redemptionId.trim();
        userCouponId = userCouponId.trim();
        orderId = orderId.trim();
        buyerId = buyerId.trim();
        Objects.requireNonNull(redeemedAmount, "核销面额不能为空");
        Objects.requireNonNull(redeemedAt, "核销时刻不能为空");
    }
}
