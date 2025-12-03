package com.coupon.coupon.util;

import java.util.Objects;

public class CouponCodeUtil {

    public static String sanitizeCode(String code) {
        if (Objects.isNull(code)) {
            throw new IllegalArgumentException("Coupon code cannot be null");
        }

        return code.replaceAll("[^a-zA-Z0-9]", "");
    }
}
