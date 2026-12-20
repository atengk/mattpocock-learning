package io.github.atengk.mattpocock.sandbox.buggy;

import io.github.atengk.mattpocock.sandbox.shared.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 优惠券高并发超核销排障复现测试（默认构建排除，`-Plab-bug` 精准运行）
 * 仅经由 CouponRedemptionService 公共接缝断言行为：使用 CyclicBarrier 同步 16 线程同时冲锋，
 * 在秒级时间内以高确定性复现 Check-Then-Act 并发双核销/超核销缺陷。
 *
 * @author Ateng
 * @since 2026-12-20
 */
@Tag("lab-bug")
class CouponRedemptionConcurrencyTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
    private static final int CONCURRENT_THREADS = 16;
    private static final int CONTENTION_ROUNDS = 3;

    @Test
    @DisplayName("并发排障复现：16 线程屏障同步抢占同一用户券实例，至多允许 1 次核销成功")
    void shouldAllowOnlyOneRedemptionUnderConcurrentContention() throws Exception {
        CouponRedemptionService service = new CouponRedemptionService(FIXED_CLOCK);

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_THREADS);
        try {
            for (int round = 1; round <= CONTENTION_ROUNDS; round++) {
                String couponId = "UC-CONC-ROUND-" + round;
                service.registerCoupon(new RedeemableUserCoupon(
                        couponId,
                        "buyer-alice",
                        Money.ofYuan("50.00"),
                        RedeemableCouponStatus.AVAILABLE
                ));

                CyclicBarrier startBarrier = new CyclicBarrier(CONCURRENT_THREADS);
                AtomicInteger successCount = new AtomicInteger();
                AtomicInteger alreadyRedeemedCount = new AtomicInteger();
                List<Throwable> unexpectedErrors = Collections.synchronizedList(new ArrayList<>());
                List<Future<?>> futures = new ArrayList<>(CONCURRENT_THREADS);

                for (int i = 0; i < CONCURRENT_THREADS; i++) {
                    final String orderId = "ORD-R" + round + "-T" + i;
                    futures.add(executor.submit(() -> {
                        try {
                            startBarrier.await(5, TimeUnit.SECONDS);
                            service.redeem(couponId, "buyer-alice", orderId);
                            successCount.incrementAndGet();
                        } catch (CouponRedemptionException ex) {
                            if (ex.reason() == RedemptionFailureReason.ALREADY_REDEEMED) {
                                alreadyRedeemedCount.incrementAndGet();
                            } else {
                                unexpectedErrors.add(ex);
                            }
                        } catch (Throwable ex) {
                            unexpectedErrors.add(ex);
                        }
                    }));
                }

                for (Future<?> future : futures) {
                    future.get(10, TimeUnit.SECONDS);
                }

                assertThat(unexpectedErrors)
                        .as("第 %d 轮并发压测不应出现非预期异常", round)
                        .isEmpty();
                assertThat(successCount.get())
                        .as("第 %d 轮同一用户券 %s 并发核销成功次数必须严格等于 1", round, couponId)
                        .isEqualTo(1);
                assertThat(alreadyRedeemedCount.get())
                        .as("第 %d 轮其余 %d 个并发请求必须全部被 ALREADY_REDEEMED 拒绝", round, CONCURRENT_THREADS - 1)
                        .isEqualTo(CONCURRENT_THREADS - 1);
                assertThat(service.findRedemptionsByCoupon(couponId))
                        .as("第 %d 轮用户券 %s 产生的核销记录总数必须严格等于 1", round, couponId)
                        .hasSize(1);
                assertThat(service.getCoupon(couponId).status())
                        .isEqualTo(RedeemableCouponStatus.REDEEMED);
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    @DisplayName("核销守卫契约：非本人持有、已过期及不存在的用户券均应被拒绝")
    void shouldRejectForeignExpiredAndMissingCouponsAtPublicSeam() {
        CouponRedemptionService service = new CouponRedemptionService(FIXED_CLOCK);
        service.registerCoupon(new RedeemableUserCoupon(
                "UC-OWN-01",
                "buyer-alice",
                Money.ofYuan("20.00"),
                RedeemableCouponStatus.AVAILABLE
        ));
        service.registerCoupon(new RedeemableUserCoupon(
                "UC-EXP-01",
                "buyer-alice",
                Money.ofYuan("20.00"),
                RedeemableCouponStatus.EXPIRED
        ));

        assertThatThrownBy(() -> service.redeem("UC-OWN-01", "buyer-bob", "ORD-FOREIGN"))
                .isInstanceOf(CouponRedemptionException.class)
                .extracting(ex -> ((CouponRedemptionException) ex).reason())
                .isEqualTo(RedemptionFailureReason.NOT_OWNER);

        assertThatThrownBy(() -> service.redeem("UC-EXP-01", "buyer-alice", "ORD-EXPIRED"))
                .isInstanceOf(CouponRedemptionException.class)
                .extracting(ex -> ((CouponRedemptionException) ex).reason())
                .isEqualTo(RedemptionFailureReason.COUPON_EXPIRED);

        assertThatThrownBy(() -> service.redeem("UC-MISSING", "buyer-alice", "ORD-MISSING"))
                .isInstanceOf(CouponRedemptionException.class)
                .extracting(ex -> ((CouponRedemptionException) ex).reason())
                .isEqualTo(RedemptionFailureReason.COUPON_NOT_FOUND);

        assertThat(service.findRedemptionsByCoupon("UC-OWN-01")).isEmpty();
        assertThat(service.findRedemptionsByCoupon("UC-MISSING")).isEmpty();
    }
}
