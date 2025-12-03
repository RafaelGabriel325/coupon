package com.coupon.coupon.exception;

public class InvalidCouponDataException extends RuntimeException {
    public InvalidCouponDataException(String message) {
        super(message);
    }
}