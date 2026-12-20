package io.github.atengk.mattpocock.sandbox.order.adapter;

import io.github.atengk.mattpocock.sandbox.order.FulfillmentOrder;
import io.github.atengk.mattpocock.sandbox.order.OrderLine;
import io.github.atengk.mattpocock.sandbox.order.OrderSnapshot;
import io.github.atengk.mattpocock.sandbox.order.OrderStore;
import io.github.atengk.mattpocock.sandbox.shared.Money;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 基于 H2 + Spring Data JPA 的订单存储适配器（H2/JPA Adapter）
 * 负责领域聚合与关系型实体之间的双向映射，彻底屏蔽底层表结构细节
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Repository
public class JpaOrderStore implements OrderStore {

    private final OrderJpaRepository jpaRepository;

    public JpaOrderStore(OrderJpaRepository jpaRepository) {
        this.jpaRepository = Objects.requireNonNull(jpaRepository, "jpaRepository 不能为空");
    }

    @Override
    public FulfillmentOrder save(FulfillmentOrder order) {
        OrderEntity saved = jpaRepository.saveAndFlush(toEntity(order.toSnapshot()));
        return toDomain(saved);
    }

    @Override
    public Optional<FulfillmentOrder> findById(String orderId) {
        return jpaRepository.findById(orderId).map(this::toDomain);
    }

    @Override
    public List<FulfillmentOrder> findByBuyerId(String buyerId) {
        return jpaRepository.findByBuyerIdOrderByCreatedAtAscOrderIdAsc(buyerId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private OrderEntity toEntity(OrderSnapshot snapshot) {
        List<OrderLineEmbeddable> lineEntities = snapshot.lines()
                .stream()
                .map(line -> new OrderLineEmbeddable(line.skuId(), line.quantity(), line.unitPrice().cents()))
                .toList();
        return new OrderEntity(
                snapshot.orderId(),
                snapshot.buyerId(),
                lineEntities,
                snapshot.originalAmount().cents(),
                snapshot.discountAmount().cents(),
                snapshot.payableAmount().cents(),
                snapshot.status(),
                snapshot.lockedCouponId(),
                snapshot.couponReleased(),
                snapshot.createdAt(),
                snapshot.updatedAt()
        );
    }

    private FulfillmentOrder toDomain(OrderEntity entity) {
        List<OrderLine> domainLines = entity.getLines()
                .stream()
                .map(line -> new OrderLine(line.getSkuId(), line.getQuantity(), Money.ofCents(line.getUnitPriceCents())))
                .toList();
        OrderSnapshot snapshot = new OrderSnapshot(
                entity.getOrderId(),
                entity.getBuyerId(),
                domainLines,
                Money.ofCents(entity.getOriginalAmountCents()),
                Money.ofCents(entity.getDiscountAmountCents()),
                Money.ofCents(entity.getPayableAmountCents()),
                entity.getStatus(),
                entity.getLockedCouponId(),
                entity.isCouponReleased(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
        return FulfillmentOrder.reconstitute(snapshot);
    }
}
