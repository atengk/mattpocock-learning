package io.github.atengk.mattpocock.sandbox.coupon;

import io.github.atengk.mattpocock.sandbox.shared.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * 优惠券模板不可变值对象（对应 sandbox/GLOSSARY.md：CouponTemplate）
 * 封装券类型、使用门槛、固定面额与有效时间窗（闭区间 [validFrom, validUntil]）
 *
 * @param templateId 模板唯一标识
 * @param type       优惠券类型（平台满减券或店铺直减券）
 * @param threshold  使用门槛金额（零元表示无门槛）
 * @param faceValue  固定优惠面额（必须大于 0.00）
 * @param validFrom  生效起始时刻（含）
 * @param validUntil 生效截止时刻（含，不得早于 validFrom）
 * @author Ateng
 * @since 2026-12-20
 */
public record CouponTemplate(
        String templateId,
        CouponType type,
        Money threshold,
        Money faceValue,
        Instant validFrom,
        Instant validUntil
) {

    public CouponTemplate {
        if (templateId == null || templateId.isBlank()) {
            throw new IllegalArgumentException("优惠券模板标识不能为空");
        }
        templateId = templateId.trim();
        Objects.requireNonNull(type, "优惠券类型不能为空");
        Objects.requireNonNull(threshold, "使用门槛金额不能为空");
        Objects.requireNonNull(faceValue, "优惠面额不能为空");
        Objects.requireNonNull(validFrom, "生效起始时刻不能为空");
        Objects.requireNonNull(validUntil, "生效截止时刻不能为空");
        if (faceValue.isZero()) {
            throw new IllegalArgumentException("优惠面额必须大于 0.00");
        }
        if (validUntil.isBefore(validFrom)) {
            throw new IllegalArgumentException("优惠券截止时刻不能早于生效时刻");
        }
    }
}
