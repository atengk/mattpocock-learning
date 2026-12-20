package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * 履约订单领域聚合根，封装正向履约状态机、支付前撤单与支付后全额退款的全部业务不变量
 *
 * @author Ateng
 * @since 2026-12-20
 */
public final class FulfillmentOrder {

    private final String orderId;
    private final String buyerId;
    private final List<OrderLine> lines;
    private final Money originalAmount;
    private final Money discountAmount;
    private final Money payableAmount;
    private final String lockedCouponId;
    private final Instant createdAt;

    private OrderStatus status;
    private boolean couponReleased;
    private Instant updatedAt;

    private FulfillmentOrder(
            String orderId,
            String buyerId,
            List<OrderLine> lines,
            Money originalAmount,
            Money discountAmount,
            Money payableAmount,
            OrderStatus status,
            String lockedCouponId,
            boolean couponReleased,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.orderId = Objects.requireNonNull(orderId, "orderId 不能为空");
        this.buyerId = Objects.requireNonNull(buyerId, "buyerId 不能为空");
        this.lines = List.copyOf(Objects.requireNonNull(lines, "lines 不能为空"));
        this.originalAmount = Objects.requireNonNull(originalAmount, "originalAmount 不能为空");
        this.discountAmount = Objects.requireNonNull(discountAmount, "discountAmount 不能为空");
        this.payableAmount = Objects.requireNonNull(payableAmount, "payableAmount 不能为空");
        this.status = Objects.requireNonNull(status, "status 不能为空");
        this.lockedCouponId = lockedCouponId;
        this.couponReleased = couponReleased;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt 不能为空");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt 不能为空");
    }

    /**
     * 创建初始状态为 CREATED 的新履约订单，自动汇总原价并执行零元兜底保护
     *
     * @param orderId 订单唯一标识
     * @param command 建单命令
     * @param now     当前时刻
     * @return 新建履约订单聚合
     */
    public static FulfillmentOrder create(String orderId, CreateOrderCommand command, Instant now) {
        Objects.requireNonNull(command, "建单命令不能为空");
        Objects.requireNonNull(now, "当前时间不能为空");

        Money original = Money.zero();
        for (OrderLine line : command.lines()) {
            original = original.add(line.subtotal());
        }
        Money payable = original.subtractFloorZero(command.discountAmount());
        Money effectiveDiscount = Money.ofCents(original.cents() - payable.cents());

        return new FulfillmentOrder(
                orderId,
                command.buyerId().trim(),
                command.lines(),
                original,
                effectiveDiscount,
                payable,
                OrderStatus.CREATED,
                command.lockedCouponId(),
                false,
                now,
                now
        );
    }

    /**
     * 供持久化适配器从存储介质还原领域聚合（不重复触发建单重算逻辑）
     *
     * @param snapshot 已持久化的订单完整快照
     * @return 还原后的履约订单聚合
     */
    public static FulfillmentOrder reconstitute(OrderSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "订单快照不能为空");
        return new FulfillmentOrder(
                snapshot.orderId(),
                snapshot.buyerId(),
                snapshot.lines(),
                snapshot.originalAmount(),
                snapshot.discountAmount(),
                snapshot.payableAmount(),
                snapshot.status(),
                snapshot.lockedCouponId(),
                snapshot.couponReleased(),
                snapshot.createdAt(),
                snapshot.updatedAt()
        );
    }

    /**
     * 完成支付（CREATED -> PAID）
     *
     * @param now 状态变更时刻
     */
    public void pay(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        requireStatus(OrderStatus.CREATED, "pay", "仅待支付（CREATED）订单允许支付");
        this.status = OrderStatus.PAID;
        this.updatedAt = timestamp;
    }

    /**
     * 完成履约占库（PAID -> ALLOCATED）
     *
     * @param now 状态变更时刻
     */
    public void allocate(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        requireStatus(OrderStatus.PAID, "allocate", "必须先完成支付（PAID）后才可占库");
        this.status = OrderStatus.ALLOCATED;
        this.updatedAt = timestamp;
    }

    /**
     * 完成出库发货（ALLOCATED -> SHIPPED）
     *
     * @param now 状态变更时刻
     */
    public void ship(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        requireStatus(OrderStatus.ALLOCATED, "ship", "必须先完成占库（ALLOCATED）后才可发货");
        this.status = OrderStatus.SHIPPED;
        this.updatedAt = timestamp;
    }

    /**
     * 确认签收完结（SHIPPED -> COMPLETED）
     *
     * @param now 状态变更时刻
     */
    public void complete(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        requireStatus(OrderStatus.SHIPPED, "complete", "必须先完成发货（SHIPPED）后才可完结");
        this.status = OrderStatus.COMPLETED;
        this.updatedAt = timestamp;
    }

    /**
     * 支付前撤单（CREATED -> CANCELLED），若绑定了锁定用户券实例则同步标记释放
     *
     * @param now 状态变更时刻
     */
    public void cancelBeforePayment(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        if (this.status.isRefundable()) {
            throw new InvalidOrderTransitionException(
                    orderId, status, "cancelBeforePayment", "订单已支付，请改用支付后全额退款（refund）"
            );
        }
        requireStatus(OrderStatus.CREATED, "cancelBeforePayment", "仅未支付（CREATED）订单允许支付前撤单");
        this.status = OrderStatus.CANCELLED;
        if (this.lockedCouponId != null) {
            this.couponReleased = true;
        }
        this.updatedAt = timestamp;
    }

    /**
     * 支付后全额退款（PAID / ALLOCATED / SHIPPED -> REFUNDED）
     *
     * @param now 状态变更时刻
     */
    public void refund(Instant now) {
        Instant timestamp = Objects.requireNonNull(now, "时间不能为空");
        if (this.status == OrderStatus.CREATED) {
            throw new InvalidOrderTransitionException(
                    orderId, status, "refund", "未支付订单请使用支付前撤单（cancelBeforePayment）"
            );
        }
        if (!this.status.isRefundable()) {
            throw new InvalidOrderTransitionException(
                    orderId, status, "refund", "仅已支付且未完结订单（PAID/ALLOCATED/SHIPPED）支持全额退款"
            );
        }
        this.status = OrderStatus.REFUNDED;
        this.updatedAt = timestamp;
    }

    /**
     * 生成对外不可变只读快照
     *
     * @return OrderSnapshot 只读快照
     */
    public OrderSnapshot toSnapshot() {
        return new OrderSnapshot(
                orderId,
                buyerId,
                lines,
                originalAmount,
                discountAmount,
                payableAmount,
                status,
                lockedCouponId,
                couponReleased,
                createdAt,
                updatedAt
        );
    }

    private void requireStatus(OrderStatus expected, String action, String reason) {
        if (this.status != expected) {
            throw new InvalidOrderTransitionException(orderId, this.status, action, reason);
        }
    }
}
