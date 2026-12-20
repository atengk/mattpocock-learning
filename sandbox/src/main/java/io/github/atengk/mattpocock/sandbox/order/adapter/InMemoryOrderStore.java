package io.github.atengk.mattpocock.sandbox.order.adapter;

import io.github.atengk.mattpocock.sandbox.order.FulfillmentOrder;
import io.github.atengk.mattpocock.sandbox.order.OrderSnapshot;
import io.github.atengk.mattpocock.sandbox.order.OrderStore;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 纯内存订单存储适配器（In-Memory Adapter）
 * 通过存储不可变快照隔离调用方对象引用，支持脱离 Spring 容器与数据库的毫秒级行为契约验证
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class InMemoryOrderStore implements OrderStore {

    private final ConcurrentHashMap<String, OrderSnapshot> storage = new ConcurrentHashMap<>();

    @Override
    public FulfillmentOrder save(FulfillmentOrder order) {
        OrderSnapshot snapshot = order.toSnapshot();
        storage.put(snapshot.orderId(), snapshot);
        return FulfillmentOrder.reconstitute(snapshot);
    }

    @Override
    public Optional<FulfillmentOrder> findById(String orderId) {
        OrderSnapshot snapshot = storage.get(orderId);
        return snapshot == null ? Optional.empty() : Optional.of(FulfillmentOrder.reconstitute(snapshot));
    }

    @Override
    public List<FulfillmentOrder> findByBuyerId(String buyerId) {
        return storage.values()
                .stream()
                .filter(item -> item.buyerId().equals(buyerId))
                .sorted(Comparator.comparing(OrderSnapshot::createdAt).thenComparing(OrderSnapshot::orderId))
                .map(FulfillmentOrder::reconstitute)
                .toList();
    }
}
