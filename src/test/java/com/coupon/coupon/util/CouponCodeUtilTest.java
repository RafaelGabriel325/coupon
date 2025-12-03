package com.coupon.coupon.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CouponCodeUtilTest {

    @Test
    @DisplayName("sanitizeCode should remove non-alphanumeric characters")
    void sanitizeCodeShouldRemoveNonAlphanumericCharacters() {
        String dirtyCode = "COUPON-123!@#";
        String sanitizedCode = CouponCodeUtil.sanitizeCode(dirtyCode);
        assertEquals("COUPON123", sanitizedCode);
    }

    @Test
    @DisplayName("sanitizeCode should not change alphanumeric code")
    void sanitizeCodeShouldNotChangeAlphanumericCode() {
        String cleanCode = "COUPON123";
        String sanitizedCode = CouponCodeUtil.sanitizeCode(cleanCode);
        assertEquals("COUPON123", sanitizedCode);
    }

    @Test
    @DisplayName("sanitizeCode should throw exception for null code")
    void sanitizeCodeShouldThrowExceptionForNullCode() {
        assertThrows(IllegalArgumentException.class, () -> {
            CouponCodeUtil.sanitizeCode(null);
        });
    }

    @Test
    @DisplayName("sanitizeCode should handle empty string")
    void sanitizeCodeShouldHandleEmptyString() {
        String emptyCode = "";
        String sanitizedCode = CouponCodeUtil.sanitizeCode(emptyCode);
        assertEquals("", sanitizedCode);
    }

    @Test
    @DisplayName("sanitizeCode should handle only special characters")
    void sanitizeCodeShouldHandleOnlySpecialCharacters() {
        String specialCharsCode = "!@#$%^&*()";
        String sanitizedCode = CouponCodeUtil.sanitizeCode(specialCharsCode);
        assertEquals("", sanitizedCode);
    }

    @Test
    @DisplayName("sanitizeCode should handle leading and trailing spaces and special characters")
    void sanitizeCodeShouldHandleLeadingTrailingSpaces() {
        String codeWithSpaces = "  -COUPON-123-  ";
        String sanitizedCode = CouponCodeUtil.sanitizeCode(codeWithSpaces);
        assertEquals("COUPON123", sanitizedCode);
    }
}
