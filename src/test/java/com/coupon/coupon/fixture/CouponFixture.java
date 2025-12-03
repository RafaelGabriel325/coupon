package com.coupon.coupon.fixture;

import com.coupon.coupon.model.entity.Coupon;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CouponFixture {

    public static Coupon build(UUID id, String code, String description, BigDecimal discountValue, LocalDateTime expirationDate, Boolean deleted) {
        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setCode(code);
        coupon.setDescription(description);
        coupon.setDiscountValue(discountValue);
        coupon.setExpirationDate(expirationDate);
        coupon.setDeleted(deleted);
        return coupon;
    }

    public static Coupon buildDefault() {
        return build(
                UUID.randomUUID(),
                "VALID123",
                "Default Coupon",
                BigDecimal.valueOf(10.0),
                LocalDateTime.now().plusDays(1),
                false
        );
    }

    public static Coupon buildWithId(UUID id) {
        Coupon coupon = buildDefault();
        coupon.setId(id);
        return coupon;
    }
}
