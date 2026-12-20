package io.github.atengk.mattpocock.sandbox.order.adapter;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 履约订单 Spring Data JPA 仓储接口（仅由 JpaOrderStore 内部委托调用）
 *
 * @author Ateng
 * @since 2026-12-20
 */
public interface OrderJpaRepository extends JpaRepository<OrderEntity, String> {

    /**
     * 按买家标识查询全部持久化订单实体并一次性抓取商品明细（防止查询集合触发 N+1）
     *
     * @param buyerId 买家标识
     * @return 订单实体列表
     */
    @EntityGraph(attributePaths = "lines")
    List<OrderEntity> findByBuyerIdOrderByCreatedAtAscOrderIdAsc(String buyerId);
}
