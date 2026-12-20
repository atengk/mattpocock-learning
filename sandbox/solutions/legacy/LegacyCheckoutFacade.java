package io.github.atengk.mattpocock.sandbox.legacy;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 遗留浅模块收敛为单一深模块的参考重构实现（位于脱离 Maven 编译路径的 sandbox/solutions/）
 * 重构收益（对应 codebase-design 词表）：
 * 1. 通过删除测试（Deletion Test）：可直接删除 LegacyCheckoutManager、LegacyDiscountHelper、
 *    LegacyOrderValidator 与 LegacyCheckoutRepository 全部 4 层浅包装类；
 * 2. 维护局部性（Locality）：参数校验、优惠叠加、零元兜底、运费规则与线程安全状态跃迁全部收口在单一模块内，
 *    彻底消除弱类型 Map<String, Object> 传递与重复判空；
 * 3. 调用杠杆（Leverage）：保持公共入口与 LegacyCheckoutFacadeTest 100% 兼容，同时新增窄接口 CheckoutCommand 重载供新调用方演进。
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class LegacyCheckoutFacade {

    private static final Money FREE_SHIPPING_THRESHOLD = Money.ofYuan("199.00");
    private static final Money STANDARD_SHIPPING_FEE = Money.ofYuan("10.00");
    private static final Money EXPRESS_SHIPPING_FEE = Money.ofYuan("25.00");

    private final Map<String, LegacyCheckoutReceipt> receipts = new ConcurrentHashMap<>();

    /**
     * 窄接口结账命令（推荐新调用方迁移至强类型命令对象，替代 13 参数宽签名）
     *
     * @param buyerId          买家标识
     * @param skuCode          商品编码
     * @param quantity         购买数量
     * @param unitPrice        商品单价
     * @param platformCoupon   可选平台满减券参数
     * @param storeCoupon      可选店铺直减券参数
     * @param couponOwnerId    用户券归属买家
     * @param couponActive     用户券是否处于可用且未过期状态
     * @param vipMember        是否 VIP 会员
     * @param expressShipping  是否加急配送
     */
    public record CheckoutCommand(
            String buyerId,
            String skuCode,
            int quantity,
            Money unitPrice,
            CouponOffer platformCoupon,
            CouponOffer storeCoupon,
            String couponOwnerId,
            boolean couponActive,
            boolean vipMember,
            boolean expressShipping
    ) {
    }

    /** 不可变用券参数值对象（紧凑构造器兜底空安全，防止直接调用窄接口触发 NPE） */
    public record CouponOffer(String userCouponId, Money threshold, Money faceValue) {
        public CouponOffer {
            userCouponId = requireNonBlank(userCouponId, "用户券标识不能为空");
            threshold = defaultZero(threshold);
            faceValue = defaultZero(faceValue);
        }
    }

    /**
     * 兼容旧调用方与行为锁定测试的结账入口（内部委托至窄接口深实现）
     */
    public LegacyCheckoutReceipt checkoutOrder(
            String buyerId,
            String skuCode,
            int quantity,
            Money unitPrice,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount,
            String storeCouponId,
            Money storeDiscount,
            String couponOwnerId,
            boolean couponActive,
            boolean vipMember,
            boolean expressShipping
    ) {
        CouponOffer platformOffer = isBlank(platformCouponId)
                ? null
                : new CouponOffer(platformCouponId.trim(), defaultZero(platformThreshold), defaultZero(platformDiscount));
        CouponOffer storeOffer = isBlank(storeCouponId)
                ? null
                : new CouponOffer(storeCouponId.trim(), Money.zero(), defaultZero(storeDiscount));

        return checkout(new CheckoutCommand(
                buyerId,
                skuCode,
                quantity,
                unitPrice,
                platformOffer,
                storeOffer,
                couponOwnerId,
                couponActive,
                vipMember,
                expressShipping
        ));
    }

    /**
     * 收敛后的深模块核心结账入口：单处收口校验、叠加计价、零元兜底、运费计算与持久化
     *
     * @param command 强类型结账命令
     * @return 不可变结账回执
     */
    public LegacyCheckoutReceipt checkout(CheckoutCommand command) {
        Objects.requireNonNull(command, "结账命令不能为空");
        String buyerId = requireNonBlank(command.buyerId(), "买家标识不能为空");
        String skuCode = requireNonBlank(command.skuCode(), "商品编码不能为空");
        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("商品数量必须大于 0");
        }
        if (command.unitPrice() == null || command.unitPrice().isZero()) {
            throw new IllegalArgumentException("商品单价必须大于 0.00");
        }

        // 1. 统一校验用券归属与可用状态（消除外层 Facade 与内层 Validator 重复校验）
        boolean hasCoupon = command.platformCoupon() != null || command.storeCoupon() != null;
        if (hasCoupon) {
            if (isBlank(command.couponOwnerId()) || !command.couponOwnerId().trim().equals(buyerId)) {
                throw new IllegalArgumentException("用户券实例不属于当前下单买家");
            }
            if (!command.couponActive()) {
                throw new IllegalArgumentException("用户券实例不可用或已过期");
            }
        }

        // 2. 统一计算商品原价、双券叠加优惠（含门槛与零元兜底）与运费
        Money originalAmount = command.unitPrice().multiply(command.quantity());
        Money totalDiscount = calculateEffectiveDiscount(originalAmount, command.platformCoupon(), command.storeCoupon());
        Money shippingFee = calculateShippingFee(originalAmount, command.vipMember(), command.expressShipping());
        Money payableAmount = originalAmount.subtractFloorZero(totalDiscount).add(shippingFee);

        List<String> appliedCoupons = new ArrayList<>(2);
        if (command.platformCoupon() != null) {
            appliedCoupons.add(command.platformCoupon().userCouponId());
        }
        if (command.storeCoupon() != null) {
            appliedCoupons.add(command.storeCoupon().userCouponId());
        }

        // 3. 保存不可变回执快照，彻底消除弱类型可变 Map<String, Object>
        String checkoutId = "CHK-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
        LegacyCheckoutReceipt receipt = new LegacyCheckoutReceipt(
                checkoutId,
                buyerId,
                skuCode,
                command.quantity(),
                originalAmount,
                totalDiscount,
                shippingFee,
                payableAmount,
                "CREATED",
                appliedCoupons
        );
        receipts.put(checkoutId, receipt);
        return receipt;
    }

    /**
     * 试算有效总优惠金额（与正式结账共享同一私有计价核心，消除规则漂移）
     */
    public Money previewDiscount(
            Money originalAmount,
            String platformCouponId,
            Money platformThreshold,
            Money platformDiscount,
            String storeCouponId,
            Money storeDiscount
    ) {
        if (originalAmount == null) {
            throw new IllegalArgumentException("商品原价不能为空");
        }
        CouponOffer platformOffer = isBlank(platformCouponId)
                ? null
                : new CouponOffer(platformCouponId.trim(), defaultZero(platformThreshold), defaultZero(platformDiscount));
        CouponOffer storeOffer = isBlank(storeCouponId)
                ? null
                : new CouponOffer(storeCouponId.trim(), Money.zero(), defaultZero(storeDiscount));
        return calculateEffectiveDiscount(originalAmount, platformOffer, storeOffer);
    }

    /**
     * 确认支付结账单（CREATED -> PAID，按单键原子跃迁）
     */
    public LegacyCheckoutReceipt markPaid(String checkoutId) {
        return transitionStatus(checkoutId, "CREATED", "PAID", "支付确认");
    }

    /**
     * 支付前撤单（CREATED -> CANCELLED，按单键原子跃迁）
     */
    public LegacyCheckoutReceipt cancelUnpaidCheckout(String checkoutId) {
        return transitionStatus(checkoutId, "CREATED", "CANCELLED", "支付前撤单");
    }

    /**
     * 按标识查询结账单回执
     */
    public Optional<LegacyCheckoutReceipt> findReceipt(String checkoutId) {
        if (isBlank(checkoutId)) {
            return Optional.empty();
        }
        return Optional.ofNullable(receipts.get(checkoutId.trim()));
    }

    private LegacyCheckoutReceipt transitionStatus(
            String checkoutId,
            String expectedFrom,
            String targetStatus,
            String actionName
    ) {
        String normalizedId = requireNonBlank(checkoutId, "结账单标识不能为空");
        return receipts.compute(normalizedId, (key, existing) -> {
            if (existing == null) {
                throw new IllegalArgumentException("结账单不存在: " + normalizedId);
            }
            if (!expectedFrom.equals(existing.status())) {
                throw new IllegalStateException("当前状态为 " + existing.status() + "，不允许执行" + actionName);
            }
            return new LegacyCheckoutReceipt(
                    existing.checkoutId(),
                    existing.buyerId(),
                    existing.skuCode(),
                    existing.quantity(),
                    existing.originalAmount(),
                    existing.totalDiscount(),
                    existing.shippingFee(),
                    existing.payableAmount(),
                    targetStatus,
                    existing.appliedCoupons()
            );
        });
    }

    private Money calculateEffectiveDiscount(
            Money originalAmount,
            CouponOffer platformCoupon,
            CouponOffer storeCoupon
    ) {
        Money rawDiscount = Money.zero();
        if (platformCoupon != null) {
            if (!originalAmount.isGreaterThanOrEqualTo(platformCoupon.threshold())) {
                throw new IllegalArgumentException("订单商品原价未达到平台满减券门槛: " + platformCoupon.threshold());
            }
            rawDiscount = rawDiscount.add(platformCoupon.faceValue());
        }
        if (storeCoupon != null) {
            rawDiscount = rawDiscount.add(storeCoupon.faceValue());
        }
        return rawDiscount.isGreaterThanOrEqualTo(originalAmount) ? originalAmount : rawDiscount;
    }

    private Money calculateShippingFee(Money originalAmount, boolean vipMember, boolean expressShipping) {
        if (expressShipping) {
            return EXPRESS_SHIPPING_FEE;
        }
        if (vipMember || originalAmount.isGreaterThanOrEqualTo(FREE_SHIPPING_THRESHOLD)) {
            return Money.zero();
        }
        return STANDARD_SHIPPING_FEE;
    }

    private static Money defaultZero(Money amount) {
        return amount == null ? Money.zero() : amount;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String requireNonBlank(String value, String message) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
