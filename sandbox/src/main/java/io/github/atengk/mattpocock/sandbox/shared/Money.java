package io.github.atengk.mattpocock.sandbox.shared;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 不可变精确金额值对象（精确到分，严禁使用浮点类型构造与运算）
 * 作为四个自治实验包唯一允许共享的无状态基础值对象（遵循 ADR-0002）
 *
 * @author Ateng
 * @since 2026-12-20
 */
public final class Money implements Comparable<Money> {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final Money ZERO = new Money(0L);

    private final long cents;

    private Money(long cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("金额不能为负数: " + cents + " 分");
        }
        this.cents = cents;
    }

    /**
     * 获取零元金额实例
     *
     * @return 0.00 元对应的 Money 实例
     */
    public static Money zero() {
        return ZERO;
    }

    /**
     * 以整数分构造金额
     *
     * @param cents 非负金额（单位：分）
     * @return Money 值对象
     * @throws IllegalArgumentException 当 cents 为负数时抛出
     */
    public static Money ofCents(long cents) {
        return cents == 0L ? ZERO : new Money(cents);
    }

    /**
     * 以字符串形式的元构造金额（最多 2 位小数）
     *
     * @param yuanText 非负十进制字符串（如 "99.90"）
     * @return Money 值对象
     * @throws IllegalArgumentException 当字符串为空、非法、负数或超过 2 位小数时抛出
     */
    public static Money ofYuan(String yuanText) {
        if (yuanText == null || yuanText.isBlank()) {
            throw new IllegalArgumentException("金额字符串不能为空");
        }
        try {
            return ofYuan(new BigDecimal(yuanText.trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("非法金额格式: " + yuanText, ex);
        }
    }

    /**
     * 以 BigDecimal 形式的元构造金额（最多 2 位小数，禁止隐式四舍五入）
     *
     * @param yuan 非负元金额
     * @return Money 值对象
     * @throws IllegalArgumentException 当金额为空、负数或存在亚分精度时抛出
     */
    public static Money ofYuan(BigDecimal yuan) {
        if (yuan == null) {
            throw new IllegalArgumentException("金额不能为空");
        }
        if (yuan.signum() < 0) {
            throw new IllegalArgumentException("金额不能为负数: " + yuan);
        }
        BigDecimal scaled = yuan.multiply(ONE_HUNDRED);
        try {
            long exactCents = scaled.longValueExact();
            return ofCents(exactCents);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("金额最多精确到分（2 位小数）: " + yuan, ex);
        }
    }

    /**
     * 返回以分为单位的精确整数值
     *
     * @return 非负分值
     */
    public long cents() {
        return cents;
    }

    /**
     * 返回以元为单位、固定两位小数的 BigDecimal
     *
     * @return 精确到分的元金额
     */
    public BigDecimal yuan() {
        return BigDecimal.valueOf(cents, 2);
    }

    /**
     * 判断金额是否为零
     *
     * @return 等于 0.00 时返回 true
     */
    public boolean isZero() {
        return cents == 0L;
    }

    /**
     * 判断金额是否大于等于另一金额
     *
     * @param other 比较目标
     * @return 当前金额 >= other 时返回 true
     */
    public boolean isGreaterThanOrEqualTo(Money other) {
        Objects.requireNonNull(other, "比较金额不能为空");
        return this.cents >= other.cents;
    }

    /**
     * 金额相加（防止 long 溢出）
     *
     * @param other 加数
     * @return 相加后的新 Money
     */
    public Money add(Money other) {
        Objects.requireNonNull(other, "相加金额不能为空");
        return ofCents(Math.addExact(this.cents, other.cents));
    }

    /**
     * 金额相减并执行零元兜底保护（超额减免时最低返回 0.00，绝不出现负金额）
     *
     * @param discount 扣减金额
     * @return 扣减后的非负金额
     */
    public Money subtractFloorZero(Money discount) {
        Objects.requireNonNull(discount, "扣减金额不能为空");
        long remaining = this.cents - discount.cents;
        return remaining <= 0L ? ZERO : ofCents(remaining);
    }

    /**
     * 金额按非负整数数量翻倍
     *
     * @param quantity 非负整数倍
     * @return 翻倍后的新 Money
     */
    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("数量不能为负数: " + quantity);
        }
        return ofCents(Math.multiplyExact(this.cents, quantity));
    }

    @Override
    public int compareTo(Money other) {
        Objects.requireNonNull(other, "比较金额不能为空");
        return Long.compare(this.cents, other.cents);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money other)) {
            return false;
        }
        return this.cents == other.cents;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(cents);
    }

    @Override
    public String toString() {
        return yuan().toPlainString();
    }
}
