package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 优惠券计价公共接缝 4 个垂直切片 TDD 规格测试（默认构建排除，`-Plab-tdd` 精准运行）
 * 严格遵循单接缝黑盒验证原则：所有断言仅通过 CouponPricingSeam.price 观测外部行为，
 * 预期值全部来自独立算例，严禁复算实现公式或 Mock 内部协作者。
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Tag("lab-tdd")
class CouponPricingSeamTest {

    private static final Instant VALID_FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant VALID_UNTIL = Instant.parse("2026-12-31T23:59:59Z");
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final CouponPricingSeam pricingSeam = new DefaultCouponPricingSeam();

    @Test
    @DisplayName("切片 01：单张满减券门槛校验与基础计价")
    void slice01ShouldApplySingleCouponWhenThresholdMetAndRejectBelowThreshold() {
        CouponTemplate platform200Minus30 = new CouponTemplate(
                "TPL-PLAT-200-30",
                CouponType.PLATFORM_THRESHOLD,
                Money.ofYuan("200.00"),
                Money.ofYuan("30.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        UserCoupon aliceCoupon = new UserCoupon(
                "UC-PLAT-001",
                "buyer-alice",
                platform200Minus30,
                UserCouponStatus.AVAILABLE
        );

        // 1. 不使用优惠券时原价透出且返回空列表
        CouponPricingResult noCoupon = pricingSeam.price("buyer-alice", Money.ofYuan("120.00"), List.of(), NOW);
        assertThat(noCoupon.originalAmount()).isEqualTo(Money.ofYuan("120.00"));
        assertThat(noCoupon.totalDiscount()).isEqualTo(Money.zero());
        assertThat(noCoupon.payableAmount()).isEqualTo(Money.ofYuan("120.00"));
        assertThat(noCoupon.appliedUserCouponIds()).isEmpty();

        // 2. 订单原价恰好等于满减门槛 200.00，扣减 30.00 后实付 170.00
        CouponPricingResult exactThreshold = pricingSeam.price(
                "buyer-alice",
                Money.ofYuan("200.00"),
                List.of(aliceCoupon),
                NOW
        );
        assertThat(exactThreshold.originalAmount()).isEqualTo(Money.ofYuan("200.00"));
        assertThat(exactThreshold.totalDiscount()).isEqualTo(Money.ofYuan("30.00"));
        assertThat(exactThreshold.payableAmount()).isEqualTo(Money.ofYuan("170.00"));
        assertThat(exactThreshold.appliedUserCouponIds()).containsExactly("UC-PLAT-001");

        // 3. 订单原价 199.99 差一分未达门槛，明确拒绝
        assertThatThrownBy(() -> pricingSeam.price(
                "buyer-alice",
                Money.ofYuan("199.99"),
                List.of(aliceCoupon),
                NOW
        ))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.THRESHOLD_NOT_MET);
    }

    @Test
    @DisplayName("切片 02：用户券实例归属、状态与有效期拦截")
    void slice02ShouldRejectForeignUnavailableOrOutOfWindowUserCoupons() {
        CouponTemplate storeCouponTemplate = new CouponTemplate(
                "TPL-STORE-0-15",
                CouponType.STORE_INSTANT,
                Money.zero(),
                Money.ofYuan("15.00"),
                VALID_FROM,
                VALID_UNTIL
        );

        // 1. 非本人持有的用户券实例被拦截
        UserCoupon bobsCoupon = new UserCoupon("UC-BOB-01", "buyer-bob", storeCouponTemplate, UserCouponStatus.AVAILABLE);
        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("100.00"), List.of(bobsCoupon), NOW))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.NOT_OWNER);

        // 2. 非 AVAILABLE 状态（LOCKED / REDEEMED / EXPIRED）均被拦截
        for (UserCouponStatus invalidStatus : List.of(
                UserCouponStatus.LOCKED,
                UserCouponStatus.REDEEMED,
                UserCouponStatus.EXPIRED
        )) {
            UserCoupon unavailable = new UserCoupon("UC-ALICE-" + invalidStatus.name(), "buyer-alice", storeCouponTemplate, invalidStatus);
            assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("100.00"), List.of(unavailable), NOW))
                    .isInstanceOf(CouponPricingException.class)
                    .extracting(ex -> ((CouponPricingException) ex).reason())
                    .isEqualTo(CouponRejectionReason.COUPON_UNAVAILABLE);
        }

        // 3. 早于生效时刻或晚于截止时刻均被拦截，闭区间端点内可正常生效
        UserCoupon aliceCoupon = new UserCoupon("UC-ALICE-OK", "buyer-alice", storeCouponTemplate, UserCouponStatus.AVAILABLE);
        Instant beforeValidFrom = VALID_FROM.minusSeconds(1);
        Instant afterValidUntil = VALID_UNTIL.plusSeconds(1);

        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("100.00"), List.of(aliceCoupon), beforeValidFrom))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.COUPON_EXPIRED);
        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("100.00"), List.of(aliceCoupon), afterValidUntil))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.COUPON_EXPIRED);

        CouponPricingResult atValidUntil = pricingSeam.price("buyer-alice", Money.ofYuan("100.00"), List.of(aliceCoupon), VALID_UNTIL);
        assertThat(atValidUntil.payableAmount()).isEqualTo(Money.ofYuan("85.00"));
    }

    @Test
    @DisplayName("切片 03：平台满减券与店铺直减券叠加规则")
    void slice03ShouldAllowOnePlatformPlusOneStoreCouponAndRejectSameTypeOrDuplicate() {
        CouponTemplate platform200Minus30 = new CouponTemplate(
                "TPL-PLAT-200-30",
                CouponType.PLATFORM_THRESHOLD,
                Money.ofYuan("200.00"),
                Money.ofYuan("30.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        CouponTemplate platform100Minus10 = new CouponTemplate(
                "TPL-PLAT-100-10",
                CouponType.PLATFORM_THRESHOLD,
                Money.ofYuan("100.00"),
                Money.ofYuan("10.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        CouponTemplate storeMinus15 = new CouponTemplate(
                "TPL-STORE-0-15",
                CouponType.STORE_INSTANT,
                Money.zero(),
                Money.ofYuan("15.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        CouponTemplate storeMinus5 = new CouponTemplate(
                "TPL-STORE-0-05",
                CouponType.STORE_INSTANT,
                Money.zero(),
                Money.ofYuan("5.00"),
                VALID_FROM,
                VALID_UNTIL
        );

        UserCoupon platA = new UserCoupon("UC-PLAT-A", "buyer-alice", platform200Minus30, UserCouponStatus.AVAILABLE);
        UserCoupon platB = new UserCoupon("UC-PLAT-B", "buyer-alice", platform100Minus10, UserCouponStatus.AVAILABLE);
        UserCoupon storeA = new UserCoupon("UC-STORE-A", "buyer-alice", storeMinus15, UserCouponStatus.AVAILABLE);
        UserCoupon storeB = new UserCoupon("UC-STORE-B", "buyer-alice", storeMinus5, UserCouponStatus.AVAILABLE);

        // 1. 1 张平台满减券（减 30）+ 1 张店铺直减券（减 15）叠加：原价 300.00 -> 优惠 45.00 -> 实付 255.00
        CouponPricingResult stacked = pricingSeam.price(
                "buyer-alice",
                Money.ofYuan("300.00"),
                List.of(platA, storeA),
                NOW
        );
        assertThat(stacked.originalAmount()).isEqualTo(Money.ofYuan("300.00"));
        assertThat(stacked.totalDiscount()).isEqualTo(Money.ofYuan("45.00"));
        assertThat(stacked.payableAmount()).isEqualTo(Money.ofYuan("255.00"));
        assertThat(stacked.appliedUserCouponIds()).containsExactly("UC-PLAT-A", "UC-STORE-A");

        // 2. 两张平台满减券不可叠加
        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("300.00"), List.of(platA, platB), NOW))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.STACKING_LIMIT_EXCEEDED);

        // 3. 两张店铺直减券不可叠加
        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("300.00"), List.of(storeA, storeB), NOW))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.STACKING_LIMIT_EXCEEDED);

        // 4. 重复提交同一张用户券实例 ID 必须拒绝
        assertThatThrownBy(() -> pricingSeam.price("buyer-alice", Money.ofYuan("300.00"), List.of(platA, platA), NOW))
                .isInstanceOf(CouponPricingException.class)
                .extracting(ex -> ((CouponPricingException) ex).reason())
                .isEqualTo(CouponRejectionReason.DUPLICATE_COUPON);
    }

    @Test
    @DisplayName("切片 04：超额优惠时的零元兜底保护")
    void slice04ShouldFloorPayableAtZeroAndCapTotalDiscountAtOriginalAmount() {
        CouponTemplate platform20Minus18 = new CouponTemplate(
                "TPL-PLAT-20-18",
                CouponType.PLATFORM_THRESHOLD,
                Money.ofYuan("20.00"),
                Money.ofYuan("18.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        CouponTemplate storeMinus15 = new CouponTemplate(
                "TPL-STORE-0-15",
                CouponType.STORE_INSTANT,
                Money.zero(),
                Money.ofYuan("15.00"),
                VALID_FROM,
                VALID_UNTIL
        );
        CouponTemplate storeBig50 = new CouponTemplate(
                "TPL-STORE-0-50",
                CouponType.STORE_INSTANT,
                Money.zero(),
                Money.ofYuan("50.00"),
                VALID_FROM,
                VALID_UNTIL
        );

        UserCoupon platCoupon = new UserCoupon("UC-PLAT-18", "buyer-alice", platform20Minus18, UserCouponStatus.AVAILABLE);
        UserCoupon storeCoupon = new UserCoupon("UC-STORE-15", "buyer-alice", storeMinus15, UserCouponStatus.AVAILABLE);
        UserCoupon bigStoreCoupon = new UserCoupon("UC-STORE-50", "buyer-alice", storeBig50, UserCouponStatus.AVAILABLE);

        // 1. 叠加面额总和 33.00 超过原价 25.00 -> 总优惠截顶为 25.00，实付精确归零 0.00
        CouponPricingResult stackedFloored = pricingSeam.price(
                "buyer-alice",
                Money.ofYuan("25.00"),
                List.of(platCoupon, storeCoupon),
                NOW
        );
        assertThat(stackedFloored.originalAmount()).isEqualTo(Money.ofYuan("25.00"));
        assertThat(stackedFloored.totalDiscount()).isEqualTo(Money.ofYuan("25.00"));
        assertThat(stackedFloored.payableAmount()).isEqualTo(Money.zero());
        assertThat(stackedFloored.appliedUserCouponIds()).containsExactly("UC-PLAT-18", "UC-STORE-15");

        // 2. 单张大面额 50.00 店铺直减券用于 30.00 订单 -> 总优惠截顶为 30.00，实付归零 0.00
        CouponPricingResult singleFloored = pricingSeam.price(
                "buyer-alice",
                Money.ofYuan("30.00"),
                List.of(bigStoreCoupon),
                NOW
        );
        assertThat(singleFloored.totalDiscount()).isEqualTo(Money.ofYuan("30.00"));
        assertThat(singleFloored.payableAmount()).isEqualTo(Money.zero());
    }
}
