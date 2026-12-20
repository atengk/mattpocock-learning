package io.github.atengk.mattpocock.sandbox.order.adapter;

import io.github.atengk.mattpocock.sandbox.order.OrderStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 履约订单 JPA 持久化实体（仅限持久化适配器内部使用，严禁穿透至外部模块）
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Entity
@Table(name = "fulfillment_orders")
public class OrderEntity {

    @Id
    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;

    @Column(name = "buyer_id", nullable = false, length = 64)
    private String buyerId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "fulfillment_order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_index")
    private List<OrderLineEmbeddable> lines = new ArrayList<>();

    @Column(name = "original_amount_cents", nullable = false)
    private long originalAmountCents;

    @Column(name = "discount_amount_cents", nullable = false)
    private long discountAmountCents;

    @Column(name = "payable_amount_cents", nullable = false)
    private long payableAmountCents;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private OrderStatus status;

    @Column(name = "locked_coupon_id", length = 64)
    private String lockedCouponId;

    @Column(name = "coupon_released", nullable = false)
    private boolean couponReleased;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OrderEntity() {
        // JPA 规范要求无参构造器
    }

    public OrderEntity(
            String orderId,
            String buyerId,
            List<OrderLineEmbeddable> lines,
            long originalAmountCents,
            long discountAmountCents,
            long payableAmountCents,
            OrderStatus status,
            String lockedCouponId,
            boolean couponReleased,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.lines = new ArrayList<>(lines);
        this.originalAmountCents = originalAmountCents;
        this.discountAmountCents = discountAmountCents;
        this.payableAmountCents = payableAmountCents;
        this.status = status;
        this.lockedCouponId = lockedCouponId;
        this.couponReleased = couponReleased;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public List<OrderLineEmbeddable> getLines() {
        return lines;
    }

    public long getOriginalAmountCents() {
        return originalAmountCents;
    }

    public long getDiscountAmountCents() {
        return discountAmountCents;
    }

    public long getPayableAmountCents() {
        return payableAmountCents;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getLockedCouponId() {
        return lockedCouponId;
    }

    public boolean isCouponReleased() {
        return couponReleased;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
