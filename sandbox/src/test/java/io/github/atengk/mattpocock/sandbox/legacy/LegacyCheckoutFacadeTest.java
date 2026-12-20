package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 遗留浅模块公共入口（LegacyCheckoutFacade）行为锁定回归测试（纳入默认 mvn test 全绿）
 * 严格遵循公共接缝黑盒验证原则：严禁引用或 Mock 内部 4 层浅包装类（Manager / DiscountHelper / Validator / Repository），
 * 确保替换为深模块参考实现并删除全部 4 层浅包装后，同一套回归测试零修改 100% 通过。
 *
 * @author Ateng
 * @since 2026-12-20
 */
class LegacyCheckoutFacadeTest {

    @Test
    @DisplayName("行为锁定 01：合法双券叠加与满 199 免普通运费计算")
    void shouldCheckoutWithStackedCouponsAndFreeStandardShippingAtThreshold() {
        LegacyCheckoutFacade facade = new LegacyCheckoutFacade();

        // 商品原价 2 * 120.00 = 240.00（>= 199.00 免普通运费），平台满 200 减 30 + 店铺直减 15 = 优惠 45.00，实付 195.00
        LegacyCheckoutReceipt receipt = facade.checkoutOrder(
                "buyer-alice",
                "SKU-DESK-01",
                2,
                Money.ofYuan("120.00"),
                "UC-PLAT-200-30",
                Money.ofYuan("200.00"),
                Money.ofYuan("30.00"),
                "UC-STORE-15",
                Money.ofYuan("15.00"),
                "buyer-alice",
                true,
                false,
                false
        );

        assertThat(receipt.checkoutId()).startsWith("CHK-");
        assertThat(receipt.originalAmount()).isEqualTo(Money.ofYuan("240.00"));
        assertThat(receipt.totalDiscount()).isEqualTo(Money.ofYuan("45.00"));
        assertThat(receipt.shippingFee()).isEqualTo(Money.zero());
        assertThat(receipt.payableAmount()).isEqualTo(Money.ofYuan("195.00"));
        assertThat(receipt.status()).isEqualTo("CREATED");
        assertThat(receipt.appliedCoupons()).containsExactly("UC-PLAT-200-30", "UC-STORE-15");
        assertThat(facade.findReceipt(receipt.checkoutId())).contains(receipt);
    }

    @Test
    @DisplayName("行为锁定 02：普通会员未满 199 收 10 元运费，VIP 免普通运费，加急配送固定 25 元")
    void shouldApplyStandardVipAndExpressShippingRules() {
        LegacyCheckoutFacade facade = new LegacyCheckoutFacade();

        // 1. 普通会员原价 100.00（< 199.00）-> 运费 10.00，实付 110.00
        LegacyCheckoutReceipt standard = facade.checkoutOrder(
                "buyer-normal", "SKU-CUP-01", 1, Money.ofYuan("100.00"),
                null, null, null, null, null, null, false, false, false
        );
        assertThat(standard.shippingFee()).isEqualTo(Money.ofYuan("10.00"));
        assertThat(standard.payableAmount()).isEqualTo(Money.ofYuan("110.00"));

        // 2. VIP 会员原价 100.00 普通配送 -> 免运费 0.00，实付 100.00
        LegacyCheckoutReceipt vip = facade.checkoutOrder(
                "buyer-vip", "SKU-CUP-01", 1, Money.ofYuan("100.00"),
                null, null, null, null, null, null, false, true, false
        );
        assertThat(vip.shippingFee()).isEqualTo(Money.zero());
        assertThat(vip.payableAmount()).isEqualTo(Money.ofYuan("100.00"));

        // 3. VIP 选择加急配送 -> 仍收加急费 25.00，实付 125.00
        LegacyCheckoutReceipt express = facade.checkoutOrder(
                "buyer-vip", "SKU-CUP-01", 1, Money.ofYuan("100.00"),
                null, null, null, null, null, null, false, true, true
        );
        assertThat(express.shippingFee()).isEqualTo(Money.ofYuan("25.00"));
        assertThat(express.payableAmount()).isEqualTo(Money.ofYuan("125.00"));
    }

    @Test
    @DisplayName("行为锁定 03：超额优惠执行零元兜底保护，总优惠不超过商品原价")
    void shouldProtectZeroFloorWhenDiscountExceedsMerchandiseTotal() {
        LegacyCheckoutFacade facade = new LegacyCheckoutFacade();

        // 原价 30.00，平台满 20 减 20 + 店铺直减 25 = 45.00 > 30.00；VIP 免运费 -> 总优惠截顶 30.00，实付 0.00
        LegacyCheckoutReceipt floored = facade.checkoutOrder(
                "buyer-vip",
                "SKU-NOTE-01",
                1,
                Money.ofYuan("30.00"),
                "UC-PLAT-20",
                Money.ofYuan("20.00"),
                Money.ofYuan("20.00"),
                "UC-STORE-25",
                Money.ofYuan("25.00"),
                "buyer-vip",
                true,
                true,
                false
        );

        assertThat(floored.totalDiscount()).isEqualTo(Money.ofYuan("30.00"));
        assertThat(floored.payableAmount()).isEqualTo(Money.zero());
        assertThat(facade.previewDiscount(
                Money.ofYuan("30.00"),
                "UC-PLAT-20", Money.ofYuan("20.00"), Money.ofYuan("20.00"),
                "UC-STORE-25", Money.ofYuan("25.00")
        )).isEqualTo(Money.ofYuan("30.00"));
    }

    @Test
    @DisplayName("行为锁定 04：未达平台券门槛、非本人券或失效券均应明确拒绝")
    void shouldRejectBelowThresholdForeignOrInactiveCoupons() {
        LegacyCheckoutFacade facade = new LegacyCheckoutFacade();

        // 1. 未达门槛
        assertThatThrownBy(() -> facade.checkoutOrder(
                "buyer-alice", "SKU-1", 1, Money.ofYuan("150.00"),
                "UC-PLAT-200", Money.ofYuan("200.00"), Money.ofYuan("30.00"),
                null, null, "buyer-alice", true, false, false
        )).isInstanceOf(IllegalArgumentException.class);

        // 2. 非本人持有券
        assertThatThrownBy(() -> facade.checkoutOrder(
                "buyer-alice", "SKU-1", 1, Money.ofYuan("250.00"),
                "UC-PLAT-200", Money.ofYuan("200.00"), Money.ofYuan("30.00"),
                null, null, "buyer-bob", true, false, false
        )).isInstanceOf(IllegalArgumentException.class);

        // 3. 失效或非可用状态券
        assertThatThrownBy(() -> facade.checkoutOrder(
                "buyer-alice", "SKU-1", 1, Money.ofYuan("250.00"),
                "UC-PLAT-200", Money.ofYuan("200.00"), Money.ofYuan("30.00"),
                null, null, "buyer-alice", false, false, false
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("行为锁定 05：支付前允许撤单，支付后禁止重复支付或撤单")
    void shouldEnforcePaymentAndPrePaymentCancelTransitions() {
        LegacyCheckoutFacade facade = new LegacyCheckoutFacade();

        LegacyCheckoutReceipt createdForCancel = facade.checkoutOrder(
                "buyer-alice", "SKU-A", 1, Money.ofYuan("80.00"),
                null, null, null, null, null, null, false, false, false
        );
        LegacyCheckoutReceipt cancelled = facade.cancelUnpaidCheckout(createdForCancel.checkoutId());
        assertThat(cancelled.status()).isEqualTo("CANCELLED");
        assertThatThrownBy(() -> facade.markPaid(createdForCancel.checkoutId()))
                .isInstanceOf(IllegalStateException.class);

        LegacyCheckoutReceipt createdForPay = facade.checkoutOrder(
                "buyer-alice", "SKU-B", 1, Money.ofYuan("80.00"),
                null, null, null, null, null, null, false, false, false
        );
        LegacyCheckoutReceipt paid = facade.markPaid(createdForPay.checkoutId());
        assertThat(paid.status()).isEqualTo("PAID");
        assertThatThrownBy(() -> facade.cancelUnpaidCheckout(createdForPay.checkoutId()))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> facade.markPaid(createdForPay.checkoutId()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(facade.findReceipt("CHK-NON-EXISTENT")).isEmpty();
    }
}
