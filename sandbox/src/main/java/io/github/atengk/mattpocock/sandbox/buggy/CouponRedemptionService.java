package io.github.atengk.mattpocock.sandbox.buggy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.LockSupport;

/**
 * 优惠券核销服务公共接缝（高并发超核销排障练手区 · 刻意埋入 Check-Then-Act 缺陷版本）
 * 缺陷说明：redeem 方法先读取状态并校验 AVAILABLE，再经过模拟落库耗时窗口后分别写回状态与核销记录，
 * 在多线程并发抢占同一用户券实例时缺乏单券级原子互斥保护，导致同一张券产生多条核销记录。
 * 运行 `mvn test -Plab-bug` 可稳定复现；参考修复位于 `sandbox/solutions/buggy/CouponRedemptionService.java`。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class CouponRedemptionService {

    private static final Logger logger = LoggerFactory.getLogger(CouponRedemptionService.class);

    /** 模拟真实持久层核销写库前的短暂 I/O 窗口（5ms），用于高确定性暴露先查后改竞态 */
    private static final long SIMULATED_PERSISTENCE_WINDOW_NANOS = 5_000_000L;

    private final Clock clock;
    private final Map<String, RedeemableUserCoupon> coupons = new ConcurrentHashMap<>();
    private final Map<String, List<RedemptionRecord>> redemptions = new ConcurrentHashMap<>();

    public CouponRedemptionService() {
        this(Clock.systemUTC());
    }

    public CouponRedemptionService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock 不能为空");
    }

    /**
     * 登记待核销的用户券实例（供演练场景与测试初始化数据）
     *
     * @param coupon 用户券实例快照
     * @throws CouponRedemptionException 当参数为空或重复登记同一券标识时抛出
     */
    public void registerCoupon(RedeemableUserCoupon coupon) {
        if (coupon == null) {
            throw new CouponRedemptionException(RedemptionFailureReason.INVALID_REQUEST, "登记的用户券不能为空");
        }
        RedeemableUserCoupon existing = coupons.putIfAbsent(coupon.userCouponId(), coupon);
        if (existing != null) {
            throw new CouponRedemptionException(
                    RedemptionFailureReason.INVALID_REQUEST,
                    "用户券已存在，不可重复登记: " + coupon.userCouponId()
            );
        }
    }

    /**
     * 核销指定用户券实例（公共接缝）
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

        // 1. Check 阶段：无原子互斥地读取当前状态并做前置校验（竞态根因）
        RedeemableUserCoupon current = coupons.get(normalizedCouponId);
        if (current == null) {
            throw new CouponRedemptionException(
                    RedemptionFailureReason.COUPON_NOT_FOUND,
                    "用户券不存在: " + normalizedCouponId
            );
        }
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

        // 2. 模拟核销落库与审计写入前的短暂耗时窗口，放大 Check-Then-Act 并发竞态
        LockSupport.parkNanos(SIMULATED_PERSISTENCE_WINDOW_NANOS);

        // 3. Act 阶段：非原子覆写状态并追加核销记录，并发线程会同时通过步骤 1 导致超核销
        coupons.put(normalizedCouponId, current.markRedeemed());
        RedemptionRecord record = new RedemptionRecord(
                "RDM-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(),
                normalizedCouponId,
                normalizedOrderId,
                normalizedBuyerId,
                current.faceValue(),
                clock.instant()
        );
        redemptions.computeIfAbsent(normalizedCouponId, ignored -> new CopyOnWriteArrayList<>()).add(record);
        logger.debug("用户券核销记录已写入: couponId={}, orderId={}, redemptionId={}",
                normalizedCouponId, normalizedOrderId, record.redemptionId());
        return record;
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
        RedeemableUserCoupon coupon = coupons.get(userCouponId.trim());
        if (coupon == null) {
            throw new CouponRedemptionException(
                    RedemptionFailureReason.COUPON_NOT_FOUND,
                    "用户券不存在: " + userCouponId
            );
        }
        return coupon;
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
        List<RedemptionRecord> records = redemptions.get(userCouponId.trim());
        return records == null ? List.of() : List.copyOf(records);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
