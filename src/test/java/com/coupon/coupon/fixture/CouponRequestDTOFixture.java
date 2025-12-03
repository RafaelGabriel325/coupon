package com.coupon.coupon.fixture;

import com.coupon.coupon.model.dto.request.CouponRequestDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CouponRequestDTOFixture {

    public static CouponRequestDTO build(String code, String description, BigDecimal discountValue, LocalDateTime expirationDate) {
        CouponRequestDTO couponRequest = new CouponRequestDTO();
        couponRequest.setCode(code);
        couponRequest.setDescription(description);
        couponRequest.setDiscountValue(discountValue);
        couponRequest.setExpirationDate(expirationDate);
        return couponRequest;
    }

    public static CouponRequestDTO buildDefault() {
        return build(
                "VALID1", // Changed from "VALID123" to "VALID1" (6 characters)
                "Default Coupon",
                BigDecimal.valueOf(10.0),
                LocalDateTime.now().plusDays(1)
        );
    }

    public static CouponRequestDTO buildWithCode(String code) {
        CouponRequestDTO couponRequest = buildDefault();
        couponRequest.setCode(code);
        return couponRequest;
    }
}
