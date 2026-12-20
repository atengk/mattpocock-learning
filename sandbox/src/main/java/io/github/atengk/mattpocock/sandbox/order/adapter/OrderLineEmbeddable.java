package io.github.atengk.mattpocock.sandbox.order.adapter;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * 订单商品明细 JPA 嵌入式值对象（仅限持久化适配器内部使用）
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Embeddable
public class OrderLineEmbeddable {

    @Column(name = "sku_id", nullable = false, length = 64)
    private String skuId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price_cents", nullable = false)
    private long unitPriceCents;

    protected OrderLineEmbeddable() {
        // JPA 规范要求无参构造器
    }

    public OrderLineEmbeddable(String skuId, int quantity, long unitPriceCents) {
        this.skuId = skuId;
        this.quantity = quantity;
        this.unitPriceCents = unitPriceCents;
    }

    public String getSkuId() {
        return skuId;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPriceCents() {
        return unitPriceCents;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderLineEmbeddable that)) {
            return false;
        }
        return quantity == that.quantity
                && unitPriceCents == that.unitPriceCents
                && Objects.equals(skuId, that.skuId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(skuId, quantity, unitPriceCents);
    }
}
