package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.shared.Money;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 订单履约深模块公共接缝行为契约测试基类
 * 仅经由 FulfillmentOrderModule 顶层公共接口断言外部可观测行为，由内存与 H2/JPA 双适配器子类共同继承执行
 *
 * @author Ateng
 * @since 2026-12-20
 */
public abstract class FulfillmentOrderModuleContractTest {

    /**
     * 提供当前适配器装配的 FulfillmentOrderModule 实例
     *
     * @return 待测深模块公共入口
     */
    protected abstract FulfillmentOrderModule module();

    private String uniqueBuyer(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void shouldCompleteFullForwardFulfillmentLifecycle() {
        String buyerId = uniqueBuyer("buyer-forward");
        CreateOrderCommand command = new CreateOrderCommand(
                buyerId,
                List.of(
                        new OrderLine("SKU-KB-01", 1, Money.ofYuan("299.00")),
                        new OrderLine("SKU-MS-02", 2, Money.ofYuan("50.50"))
                ),
                Money.ofYuan("40.00"),
                "UC-PLAT-001"
        );

        OrderSnapshot created = module().placeOrder(command);
        assertThat(created.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(created.originalAmount()).isEqualTo(Money.ofYuan("400.00"));
        assertThat(created.discountAmount()).isEqualTo(Money.ofYuan("40.00"));
        assertThat(created.payableAmount()).isEqualTo(Money.ofYuan("360.00"));
        assertThat(created.lockedCouponId()).isEqualTo("UC-PLAT-001");
        assertThat(created.couponReleased()).isFalse();
        assertThat(created.lines()).hasSize(2);

        OrderSnapshot paid = module().pay(created.orderId());
        assertThat(paid.status()).isEqualTo(OrderStatus.PAID);
        assertThatThrownBy(() -> module().pay(created.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);

        OrderSnapshot allocated = module().allocate(created.orderId());
        assertThat(allocated.status()).isEqualTo(OrderStatus.ALLOCATED);

        OrderSnapshot shipped = module().ship(created.orderId());
        assertThat(shipped.status()).isEqualTo(OrderStatus.SHIPPED);

        OrderSnapshot completed = module().complete(created.orderId());
        assertThat(completed.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(module().getOrder(created.orderId())).isEqualTo(completed);
    }

    @Test
    void shouldApplyZeroFloorProtectionWhenDiscountExceedsOriginalAmount() {
        String buyerId = uniqueBuyer("buyer-zero-floor");
        OrderSnapshot created = module().placeOrder(new CreateOrderCommand(
                buyerId,
                List.of(new OrderLine("SKU-CAP-01", 1, Money.ofYuan("30.00"))),
                Money.ofYuan("50.00"),
                "UC-BIG-50"
        ));

        assertThat(created.originalAmount()).isEqualTo(Money.ofYuan("30.00"));
        assertThat(created.discountAmount()).isEqualTo(Money.ofYuan("30.00"));
        assertThat(created.payableAmount()).isEqualTo(Money.zero());
    }

    @Test
    void shouldRejectSkippingForwardStates() {
        String buyerId = uniqueBuyer("buyer-invalid-skip");
        OrderSnapshot created = module().placeOrder(new CreateOrderCommand(
                buyerId,
                List.of(new OrderLine("SKU-BOOK-01", 1, Money.ofYuan("68.00"))),
                Money.zero(),
                null
        ));

        assertThatThrownBy(() -> module().allocate(created.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
        assertThatThrownBy(() -> module().ship(created.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
        assertThatThrownBy(() -> module().complete(created.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
    }

    @Test
    void shouldCancelBeforePaymentAndReleaseLockedCoupon() {
        String buyerId = uniqueBuyer("buyer-cancel");
        OrderSnapshot created = module().placeOrder(new CreateOrderCommand(
                buyerId,
                List.of(new OrderLine("SKU-MUG-01", 2, Money.ofYuan("45.00"))),
                Money.ofYuan("10.00"),
                "UC-LOCK-88"
        ));

        OrderSnapshot cancelled = module().cancelBeforePayment(created.orderId());
        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelled.couponReleased()).isTrue();
        assertThat(module().getOrder(created.orderId()).status()).isEqualTo(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> module().pay(created.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);

        // 无绑定用户券实例撤单时 couponReleased 保持 false
        OrderSnapshot withoutCoupon = module().placeOrder(new CreateOrderCommand(
                buyerId,
                List.of(new OrderLine("SKU-MUG-02", 1, Money.ofYuan("25.00"))),
                Money.zero(),
                null
        ));
        OrderSnapshot cancelledWithoutCoupon = module().cancelBeforePayment(withoutCoupon.orderId());
        assertThat(cancelledWithoutCoupon.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelledWithoutCoupon.couponReleased()).isFalse();
    }

    @Test
    void shouldRejectCancelAfterPaymentAndSupportFullRefundAcrossPostPaymentStates() {
        String buyerId = uniqueBuyer("buyer-refund");

        // 1. PAID 态不可撤单，允许全额退款，退款后进入终态拒绝后续流转或重复退款
        OrderSnapshot paidOrder = module().pay(module().placeOrder(new CreateOrderCommand(
                buyerId, List.of(new OrderLine("SKU-1", 1, Money.ofYuan("100.00"))), Money.zero(), null
        )).orderId());
        assertThatThrownBy(() -> module().cancelBeforePayment(paidOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class)
                .hasMessageContaining("refund");
        assertThat(module().refund(paidOrder.orderId()).status()).isEqualTo(OrderStatus.REFUNDED);
        assertThatThrownBy(() -> module().allocate(paidOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
        assertThatThrownBy(() -> module().refund(paidOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);

        // 2. ALLOCATED 态不可撤单，允许全额退款
        OrderSnapshot allocatedOrder = module().allocate(module().pay(module().placeOrder(new CreateOrderCommand(
                buyerId, List.of(new OrderLine("SKU-2", 1, Money.ofYuan("120.00"))), Money.zero(), null
        )).orderId()).orderId());
        assertThatThrownBy(() -> module().cancelBeforePayment(allocatedOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class)
                .hasMessageContaining("refund");
        assertThat(module().refund(allocatedOrder.orderId()).status()).isEqualTo(OrderStatus.REFUNDED);

        // 3. SHIPPED 态不可撤单，允许全额退款，退款后不可再完结
        OrderSnapshot shippedOrder = module().ship(module().allocate(module().pay(module().placeOrder(new CreateOrderCommand(
                buyerId, List.of(new OrderLine("SKU-3", 1, Money.ofYuan("150.00"))), Money.zero(), null
        )).orderId()).orderId()).orderId());
        assertThatThrownBy(() -> module().cancelBeforePayment(shippedOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class)
                .hasMessageContaining("refund");
        assertThat(module().refund(shippedOrder.orderId()).status()).isEqualTo(OrderStatus.REFUNDED);
        assertThatThrownBy(() -> module().complete(shippedOrder.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
    }

    @Test
    void shouldRejectRefundForUnpaidOrCompletedOrders() {
        String buyerId = uniqueBuyer("buyer-no-refund");
        OrderSnapshot unpaid = module().placeOrder(new CreateOrderCommand(
                buyerId, List.of(new OrderLine("SKU-U1", 1, Money.ofYuan("80.00"))), Money.zero(), null
        ));
        assertThatThrownBy(() -> module().refund(unpaid.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class)
                .hasMessageContaining("cancelBeforePayment");

        module().pay(unpaid.orderId());
        module().allocate(unpaid.orderId());
        module().ship(unpaid.orderId());
        module().complete(unpaid.orderId());

        assertThatThrownBy(() -> module().refund(unpaid.orderId()))
                .isInstanceOf(InvalidOrderTransitionException.class);
    }

    @Test
    void shouldListBuyerOrdersAndReturnEmptyListWhenNoneMatch() {
        String buyerA = uniqueBuyer("buyer-list-a");
        String buyerB = uniqueBuyer("buyer-list-b");
        String buyerEmpty = uniqueBuyer("buyer-empty");

        OrderSnapshot first = module().placeOrder(new CreateOrderCommand(
                buyerA, List.of(new OrderLine("SKU-A1", 1, Money.ofYuan("20.00"))), Money.zero(), null
        ));
        OrderSnapshot second = module().placeOrder(new CreateOrderCommand(
                buyerA, List.of(new OrderLine("SKU-A2", 1, Money.ofYuan("35.00"))), Money.zero(), null
        ));
        module().placeOrder(new CreateOrderCommand(
                buyerB, List.of(new OrderLine("SKU-B1", 1, Money.ofYuan("99.00"))), Money.zero(), null
        ));

        assertThat(module().listOrdersByBuyer(buyerA))
                .extracting(OrderSnapshot::orderId)
                .containsExactlyInAnyOrder(first.orderId(), second.orderId());
        assertThat(module().listOrdersByBuyer(buyerEmpty)).isNotNull().isEmpty();
        assertThat(module().listOrdersByBuyer("   ")).isNotNull().isEmpty();
    }

    @Test
    void shouldRejectInvalidArgumentsAndUnknownOrderId() {
        assertThatThrownBy(() -> module().placeOrder(null))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> new CreateOrderCommand("buyer", List.of(), Money.zero(), null))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> new CreateOrderCommand("buyer", java.util.Arrays.asList((OrderLine) null), Money.zero(), null))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> new OrderLine("SKU-1", 0, Money.ofYuan("10.00")))
                .isInstanceOf(InvalidOrderException.class);
        assertThatThrownBy(() -> module().getOrder("ORD-NOT-EXISTS"))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
