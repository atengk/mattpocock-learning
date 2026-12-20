package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.shared.Money;

/**
 * 履约订单商品明细项值对象
 *
 * @param skuId     商品 SKU 标识（非空）
 * @param quantity  购买数量（必须大于 0）
 * @param unitPrice 商品单价（非空且精确到分）
 * @author Ateng
 * @since 2026-12-20
 */
public record OrderLine(String skuId, int quantity, Money unitPrice) {

    public OrderLine {
        if (skuId == null || skuId.isBlank()) {
            throw new InvalidOrderException("商品 SKU 标识不能为空");
        }
        if (quantity <= 0) {
            throw new InvalidOrderException("商品购买数量必须大于 0: " + quantity);
        }
        if (unitPrice == null) {
            throw new InvalidOrderException("商品单价不能为空");
        }
    }

    /**
     * 计算当前明细小计金额
     *
     * @return 单价乘以数量的精确金额
     */
    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
