package io.github.atengk.mattpocock.sandbox.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Money 无状态值对象公共行为测试
 *
 * @author Ateng
 * @since 2026-12-20
 */
class MoneyTest {

    @Test
    void shouldConstructAndNormalizeToTwoDecimalPlaces() {
        Money price = Money.ofYuan("199.9");
        assertThat(price.cents()).isEqualTo(19990L);
        assertThat(price.yuan()).isEqualByComparingTo(new BigDecimal("199.90"));
        assertThat(price).isEqualTo(Money.ofCents(19990L));
    }

    @Test
    void shouldRejectNegativeAmountAndInvalidScale() {
        assertThatThrownBy(() -> Money.ofYuan("-0.01"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.ofCents(-1L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Money.ofYuan("10.005"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldSupportExactArithmeticAndZeroFloorProtection() {
        Money total = Money.ofYuan("89.90").add(Money.ofYuan("10.10"));
        assertThat(total).isEqualTo(Money.ofYuan("100.00"));
        assertThat(total.multiply(3)).isEqualTo(Money.ofYuan("300.00"));
        assertThat(total.subtractFloorZero(Money.ofYuan("120.00"))).isEqualTo(Money.zero());
        assertThat(total.subtractFloorZero(Money.ofYuan("35.50"))).isEqualTo(Money.ofYuan("64.50"));
    }

    @Test
    void shouldRejectNegativeMultiplier() {
        assertThatThrownBy(() -> Money.ofYuan("10.00").multiply(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCompareAndDetectZeroAccurately() {
        assertThat(Money.zero().isZero()).isTrue();
        assertThat(Money.ofCents(1L).isZero()).isFalse();
        assertThat(Money.ofYuan("50.00").isGreaterThanOrEqualTo(Money.ofYuan("50.00"))).isTrue();
        assertThat(Money.ofYuan("50.00").isGreaterThanOrEqualTo(Money.ofYuan("50.01"))).isFalse();
        assertThat(Money.ofYuan("12.30")).isLessThan(Money.ofYuan("12.31"));
    }
}
