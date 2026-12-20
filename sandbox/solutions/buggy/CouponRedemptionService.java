package io.github.atengk.mattpocock.sandbox.buggy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 优惠券核销服务线程安全参考修复实现（位于脱离 Maven 编译路径的 sandbox/solutions/）
 * 修复方案：将每张用户券的状态快照与核销记录收口为不可变 CouponState，
 * 通过 ConcurrentHashMap.compute 执行按券键隔离的原子检查与状态跃迁（单券临界区、无全局粗锁、零 Check-Then-Act 窗口）。
 * 替换 `sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java` 后，
 * 运行 `mvn test -Plab-bug` 即可 100% 转绿。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class CouponRedemptionService {

    private static final Logger logger = LoggerFactory.getLogger(CouponRedemptionService.class);

    private final Clock clock;
    private final Map<String, CouponState> couponStates = new ConcurrentHashMap<>();

    public CouponRedemptionService() {
        this(Clock.systemUTC());
    }

    public CouponRedemptionService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock 不能为空");
    }

    /**
     * 登记待核销的用户券实例
     *
     * @param coupon 用户券实例快照
     * @throws CouponRedemptionException 当参数为空或重复登记同一券标识时抛出
     */
    public void registerCoupon(RedeemableUserCoupon coupon) {
        if (coupon == null) {
            throw new CouponRedemptionException(RedemptionFailureReason.INVALID_REQUEST, "登记的用户券不能为空");
        }
        CouponState existing = couponStates.putIfAbsent(coupon.userCouponId(), new CouponState(coupon, List.of()));
        if (existing != null) {
            throw new CouponRedemptionException(
                    RedemptionFailureReason.INVALID_REQUEST,
                    "用户券已存在，不可重复登记: " + coupon.userCouponId()
            );
        }
    }

    /**
     * 原子核销指定用户券实例（单券键级互斥，彻底消除 Check-Then-Act 并发超核销）
     *
     * @param userCouponId 用户券实例标识
     * @param buyerId      请求核销的买家标识
     * @param orderId      关联履约订单标识
     * @return 生成的不可变核销记录
     * @throws CouponRedemptionException 当券不存在、非本人持有、已过期或已核销时抛出
     */
    public RedemptionRecord redeem(String userCouponId, String buyerId, String orderId) {
        if (isBlank(userCouponId) || isBlank(buyerId) || isBlank(orderId)) {
            throw new CouponRedemptionException(RedemptionFailureReason.INVALID_REQUEST, "核销请求参数不能为空");
        }
        String normalizedCouponId = userCouponId.trim();
        String normalizedBuyerId = buyerId.trim();
        String normalizedOrderId = orderId.trim();
        AtomicReference<RedemptionRecord> createdRef = new AtomicReference<>();

        // 1. 利用 ConcurrentHashMap.compute 的按桶/按券键原子性，在单一临界区内完成 Check 与 Act
        couponStates.compute(normalizedCouponId, (key, state) -> {
            if (state == null) {
                throw new CouponRedemptionException(
                        RedemptionFailureReason.COUPON_NOT_FOUND,
                        "用户券不存在: " + normalizedCouponId
                );
            }
            RedeemableUserCoupon current = state.coupon();
            if (!current.ownerBuyerId().equals(normalizedBuyerId)) {
                throw new CouponRedemptionException(
                        RedemptionFailureReason.NOT_OWNER,
                        "用户券 " + normalizedCouponId + " 不属于买家 " + normalizedBuyerId
                );
            }
            if (current.status() == RedeemableCouponStatus.EXPIRED) {
                throw new CouponRedemptionException(
                        RedemptionFailureReason.COUPON_EXPIRED,
                        "用户券已过期: " + normalizedCouponId
                );
            }
            if (current.status() == RedeemableCouponStatus.REDEEMED) {
                throw new CouponRedemptionException(
                        RedemptionFailureReason.ALREADY_REDEEMED,
                        "用户券已核销，严禁重复使用: " + normalizedCouponId
                );
            }

            // 2. 原子切换至 REDEEMED 并同步写入唯一核销记录，外部读取永不见中间不一致态
            RedemptionRecord record = new RedemptionRecord(
                    "RDM-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(),
                    normalizedCouponId,
                    normalizedOrderId,
                    normalizedBuyerId,
                    current.faceValue(),
                    clock.instant()
            );
            createdRef.set(record);
            return new CouponState(current.markRedeemed(), List.of(record));
        });

        RedemptionRecord created = createdRef.get();
        logger.info("用户券原子核销成功: couponId={}, orderId={}, redemptionId={}",
                normalizedCouponId, normalizedOrderId, created.redemptionId());
        return created;
    }

    /**
     * 按标识查询用户券实例当前快照
     *
     * @param userCouponId 用户券实例标识
     * @return 当前用户券快照
     * @throws CouponRedemptionException 当券不存在时抛出
     */
    public RedeemableUserCoupon getCoupon(String userCouponId) {
        if (isBlank(userCouponId)) {
            throw new CouponRedemptionException(RedemptionFailureReason.INVALID_REQUEST, "用户券标识不能为空");
        }
        CouponState state = couponStates.get(userCouponId.trim());
        if (state == null) {
            throw new CouponRedemptionException(
                    RedemptionFailureReason.COUPON_NOT_FOUND,
                    "用户券不存在: " + userCouponId
            );
        }
        return state.coupon();
    }

    /**
     * 查询指定用户券实例名下的全部核销记录（无记录时返回空列表，严禁返回 null）
     *
     * @param userCouponId 用户券实例标识
     * @return 不可变核销记录列表
     */
    public List<RedemptionRecord> findRedemptionsByCoupon(String userCouponId) {
        if (isBlank(userCouponId)) {
            return List.of();
        }
        CouponState state = couponStates.get(userCouponId.trim());
        return state == null ? List.of() : state.redemptions();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** 将单张用户券状态与核销凭证打包为不可变整体，保证读取视图与写入跃迁严格一致 */
    private record CouponState(RedeemableUserCoupon coupon, List<RedemptionRecord> redemptions) {
        private CouponState {
            redemptions = List.copyOf(redemptions);
        }
    }
}
