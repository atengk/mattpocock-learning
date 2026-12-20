package io.github.atengk.mattpocock.sandbox.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * 订单履约深模块唯一公共入口（Deep Module）
 * 对外仅暴露极简命令、查询与只读快照，内部收口全部状态跃迁校验、金额零元兜底、撤单释券与持久化事务
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Service
public class FulfillmentOrderModule {

    private static final Logger logger = LoggerFactory.getLogger(FulfillmentOrderModule.class);

    private final OrderStore orderStore;
    private final Clock clock;

    public FulfillmentOrderModule(OrderStore orderStore, Clock clock) {
        this.orderStore = Objects.requireNonNull(orderStore, "orderStore 不能为空");
        this.clock = Objects.requireNonNull(clock, "clock 不能为空");
    }

    /**
     * 创建新履约订单（初始状态为 CREATED）
     *
     * @param command 建单命令（包含买家、商品明细、预计优惠与可选锁定券标识）
     * @return 创建完成后的只读订单快照
     * @throws InvalidOrderException 当命令为空或业务字段非法时抛出
     */
    @Transactional
    public OrderSnapshot placeOrder(CreateOrderCommand command) {
        if (command == null) {
            throw new InvalidOrderException("建单命令不能为空");
        }
        String orderId = "ORD-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
        FulfillmentOrder order = FulfillmentOrder.create(orderId, command, currentTimestamp());
        OrderSnapshot saved = orderStore.save(order).toSnapshot();
        logger.info("创建履约订单成功: orderId={}, buyerId={}, payable={}", saved.orderId(), saved.buyerId(), saved.payableAmount());
        return saved;
    }

    /**
     * 支付订单（CREATED -> PAID）
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot pay(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::pay);
    }

    /**
     * 占库锁定履约（PAID -> ALLOCATED）
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot allocate(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::allocate);
    }

    /**
     * 出库发货（ALLOCATED -> SHIPPED）
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot ship(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::ship);
    }

    /**
     * 确认签收完结（SHIPPED -> COMPLETED）
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot complete(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::complete);
    }

    /**
     * 支付前撤单（CREATED -> CANCELLED），同步标记释放绑定用户券实例
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot cancelBeforePayment(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::cancelBeforePayment);
    }

    /**
     * 支付后全额退款（PAID / ALLOCATED / SHIPPED -> REFUNDED）
     *
     * @param orderId 订单标识
     * @return 更新后的只读订单快照
     */
    @Transactional
    public OrderSnapshot refund(String orderId) {
        return applyTransition(orderId, FulfillmentOrder::refund);
    }

    /**
     * 按订单唯一标识获取只读快照
     *
     * @param orderId 订单标识
     * @return 对应订单只读快照
     * @throws OrderNotFoundException 当订单不存在时抛出
     */
    @Transactional(readOnly = true)
    public OrderSnapshot getOrder(String orderId) {
        return loadOrder(orderId).toSnapshot();
    }

    /**
     * 查询指定买家的全部订单快照列表（无匹配时统一返回空列表，严禁返回 null）
     *
     * @param buyerId 买家标识
     * @return 订单只读快照列表
     */
    @Transactional(readOnly = true)
    public List<OrderSnapshot> listOrdersByBuyer(String buyerId) {
        if (buyerId == null || buyerId.isBlank()) {
            return List.of();
        }
        return orderStore.findByBuyerId(buyerId.trim())
                .stream()
                .map(FulfillmentOrder::toSnapshot)
                .toList();
    }

    private OrderSnapshot applyTransition(String orderId, BiConsumer<FulfillmentOrder, Instant> transition) {
        FulfillmentOrder order = loadOrder(orderId);
        transition.accept(order, currentTimestamp());
        OrderSnapshot updated = orderStore.save(order).toSnapshot();
        logger.info("履约订单状态跃迁: orderId={}, status={}", updated.orderId(), updated.status());
        return updated;
    }

    private FulfillmentOrder loadOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("订单标识不能为空");
        }
        return orderStore.findById(orderId.trim())
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    /** 截断至毫秒精度，确保内存与关系型数据库适配器在时间戳读写上保持一致 */
    private Instant currentTimestamp() {
        return clock.instant().truncatedTo(ChronoUnit.MILLIS);
    }
}
