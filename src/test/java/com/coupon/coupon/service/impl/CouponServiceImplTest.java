package com.coupon.coupon.service.impl;

import com.coupon.coupon.exception.CouponAlreadyDeletedException;
import com.coupon.coupon.exception.CouponNotFoundException;
import com.coupon.coupon.exception.InvalidCouponDataException;
import com.coupon.coupon.fixture.CouponFixture;
import com.coupon.coupon.fixture.CouponRequestDTOFixture;
import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;
import com.coupon.coupon.model.entity.Coupon;
import com.coupon.coupon.repository.CouponRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CouponServiceImpl Tests")
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    @Nested
    @DisplayName("Create Coupon")
    class CreateCoupon {

        @Test
        @DisplayName("Should create coupon successfully")
        void createShouldCreateCoupon() {
            CouponRequestDTO request = CouponRequestDTOFixture.buildWithCode("VALID1");
            when(couponRepository.existsByCodeAndDeletedFalse("VALID1")).thenReturn(false);
            when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO response = couponService.create(request);

            assertNotNull(response);
            assertEquals("VALID1", response.getCode());
            verify(couponRepository, times(1)).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should sanitize code before validation")
        void createShouldSanitizeCodeBeforeValidation() {
            CouponRequestDTO request = CouponRequestDTOFixture.build(
                    "VAL-ID1", "desc", BigDecimal.TEN, LocalDateTime.now().plusDays(1));
            when(couponRepository.existsByCodeAndDeletedFalse("VALID1")).thenReturn(false);
            when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

            CouponResponseDTO response = couponService.create(request);

            assertNotNull(response);
            assertEquals("VALID1", response.getCode());
            verify(couponRepository, times(1)).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should throw exception for invalid coupon code format")
        void createShouldThrowExceptionForInvalidCode() {
            CouponRequestDTO request = CouponRequestDTOFixture.buildWithCode("SHORT");

            var exception = assertThrows(InvalidCouponDataException.class, () -> couponService.create(request));

            assertEquals("The code should result in 6 alphanumeric characters after sanitization", exception.getMessage());
            verify(couponRepository, never()).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should throw exception for empty sanitized code")
        void createShouldThrowExceptionForEmptySanitizedCode() {
            CouponRequestDTO request = CouponRequestDTOFixture.buildWithCode("!@#$%^"); // Sanitizes to empty

            var exception = assertThrows(InvalidCouponDataException.class, () -> couponService.create(request));

            assertEquals("The code should result in 6 alphanumeric characters after sanitization", exception.getMessage());
            verify(couponRepository, never()).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should throw exception for existing coupon code")
        void createShouldThrowExceptionForExistingCode() {
            CouponRequestDTO request = CouponRequestDTOFixture.buildWithCode("EXIST1");
            when(couponRepository.existsByCodeAndDeletedFalse("EXIST1")).thenReturn(true);

            var exception = assertThrows(InvalidCouponDataException.class, () -> couponService.create(request));

            assertEquals("There is already an active coupon with this code", exception.getMessage());
            verify(couponRepository, never()).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should throw exception for null CouponRequestDTO")
        void createShouldThrowExceptionForNullCouponRequest() {
            assertThrows(NullPointerException.class, () -> couponService.create(null));
            verify(couponRepository, never()).save(any(Coupon.class));
        }
    }

    @Nested
    @DisplayName("Get All Coupons")
    class GetAllCoupons {

        @Test
        @DisplayName("Should return a list of all coupons")
        void getAllShouldReturnCouponList() {
            Coupon coupon1 = CouponFixture.buildDefault();
            Coupon coupon2 = CouponFixture.buildDefault();
            when(couponRepository.findAll()).thenReturn(List.of(coupon1, coupon2));

            List<CouponResponseDTO> result = couponService.getAll();

            assertEquals(2, result.size());
            verify(couponRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return an empty list when no coupons exist")
        void getAllShouldReturnEmptyList() {
            when(couponRepository.findAll()).thenReturn(Collections.emptyList());

            List<CouponResponseDTO> result = couponService.getAll();

            assertTrue(result.isEmpty());
            verify(couponRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Delete Coupon")
    class DeleteCoupon {

        @Test
        @DisplayName("Should delete a coupon successfully")
        void deleteShouldDeleteCoupon() {
            Coupon coupon = CouponFixture.buildDefault();
            coupon.setDeleted(false);
            when(couponRepository.findById(coupon.getId())).thenReturn(Optional.of(coupon));

            couponService.delete(coupon.getId());

            verify(couponRepository, times(1)).save(coupon);
            assertTrue(coupon.getDeleted());
            assertNotNull(coupon.getDeletedAt());
        }

        @Test
        @DisplayName("Should throw exception when deleting an already deleted coupon")
        void deleteShouldThrowExceptionForAlreadyDeletedCoupon() {
            Coupon coupon = CouponFixture.buildDefault();
            coupon.setDeleted(true);
            when(couponRepository.findById(coupon.getId())).thenReturn(Optional.of(coupon));

            var exception = assertThrows(CouponAlreadyDeletedException.class, () -> couponService.delete(coupon.getId()));

            assertEquals("Coupon is already deleted", exception.getMessage());
            verify(couponRepository, never()).save(any(Coupon.class));
        }

        @Test
        @DisplayName("Should throw exception when coupon to delete is not found")
        void deleteShouldThrowExceptionForNotFoundCoupon() {
            UUID nonExistentId = UUID.randomUUID();
            when(couponRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            var exception = assertThrows(CouponNotFoundException.class, () -> couponService.delete(nonExistentId));

            assertEquals("Coupon not found", exception.getMessage());
            verify(couponRepository, never()).save(any(Coupon.class));
        }
    }
}
