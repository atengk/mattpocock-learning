package io.github.atengk.mattpocock.sandbox.order;

import java.util.List;
import java.util.Optional;

/**
 * 订单履约持久化端口接缝（Seam）
 * 同时由纯内存适配器与 H2/JPA 数据库适配器实现，证明接缝真实存在（ADR-0001）
 *
 * @author Ateng
 * @since 2026-12-20
 */
public interface OrderStore {

    /**
     * 保存新建或更新后的履约订单聚合
     *
     * @param order 履约订单聚合
     * @return 保存后的订单聚合
     */
    FulfillmentOrder save(FulfillmentOrder order);

    /**
     * 按订单唯一标识查找履约订单
     *
     * @param orderId 订单标识
     * @return 查找到的订单，未命中时返回 Optional.empty()
     */
    Optional<FulfillmentOrder> findById(String orderId);

    /**
     * 查询指定买家的全部履约订单（按创建时间升序，无匹配时返回空列表而非 null）
     *
     * @param buyerId 买家标识
     * @return 不可变或空订单列表
     */
    List<FulfillmentOrder> findByBuyerId(String buyerId);
}
