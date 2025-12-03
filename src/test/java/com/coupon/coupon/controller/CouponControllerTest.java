package com.coupon.coupon.controller;

import com.coupon.coupon.exception.CouponAlreadyDeletedException;
import com.coupon.coupon.exception.CouponNotFoundException;
import com.coupon.coupon.exception.InvalidCouponDataException;
import com.coupon.coupon.fixture.CouponRequestDTOFixture;
import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;
import com.coupon.coupon.service.CouponService;
import com.coupon.coupon.shared.constant.PathsConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CouponController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class})
@DisplayName("CouponController Tests")
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CouponService couponService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String COUPON_BASE_PATH = PathsConstants.COUPON_BASE;
    private static final String COUPON_DELETE_FULL_PATH = PathsConstants.COUPON_BASE + "/{id}"; // Explicitly define here

    @Nested
    @DisplayName("POST " + COUPON_BASE_PATH)
    class PostCoupon {

        @Test
        @DisplayName("Should return 201 Created")
        void createShouldReturnCreated() throws Exception {
            CouponRequestDTO request = CouponRequestDTOFixture.buildDefault();
            CouponResponseDTO responseDTO = new CouponResponseDTO();
            responseDTO.setCode(request.getCode());

            when(couponService.create(any(CouponRequestDTO.class))).thenReturn(responseDTO);

            mockMvc.perform(post(COUPON_BASE_PATH)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .with(csrf()))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.code").value(request.getCode()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for InvalidCouponDataException")
        void createShouldReturnBadRequestForInvalidCouponDataException() throws Exception {
            CouponRequestDTO request = CouponRequestDTOFixture.buildDefault();
            String errorMessage = "Invalid coupon data";

            when(couponService.create(any(CouponRequestDTO.class)))
                    .thenThrow(new InvalidCouponDataException(errorMessage));

            mockMvc.perform(post(COUPON_BASE_PATH)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .with(csrf()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(errorMessage));
        }
    }

    @Nested
    @DisplayName("GET " + COUPON_BASE_PATH)
    class GetCoupons {

        @Test
        @DisplayName("Should return 200 OK with a list of coupons")
        void getAllShouldReturnOkWithCouponList() throws Exception {
            CouponResponseDTO couponResponse = new CouponResponseDTO();
            couponResponse.setCode("COUPON1");
            List<CouponResponseDTO> expectedList = List.of(couponResponse);

            when(couponService.getAll()).thenReturn(expectedList);

            mockMvc.perform(get(COUPON_BASE_PATH))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].code").value("COUPON1"));
        }

        @Test
        @DisplayName("Should return 200 OK with an empty list")
        void getAllShouldReturnOkWithEmptyList() throws Exception {
            when(couponService.getAll()).thenReturn(Collections.emptyList());

            mockMvc.perform(get(COUPON_BASE_PATH))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("DELETE " + COUPON_BASE_PATH + "/{id}") // Updated DisplayName
    class DeleteCoupon {

        @Test
        @DisplayName("Should return 204 No Content")
        void deleteShouldReturnNoContent() throws Exception {
            UUID couponId = UUID.randomUUID();
            doNothing().when(couponService).delete(couponId);

            mockMvc.perform(delete(COUPON_DELETE_FULL_PATH, couponId)
                            .with(csrf()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Should return 404 Not Found for CouponNotFoundException")
        void deleteShouldReturnNotFoundForCouponNotFoundException() throws Exception {
            UUID couponId = UUID.randomUUID();
            String errorMessage = "Coupon not found";

            doThrow(new CouponNotFoundException(errorMessage))
                    .when(couponService).delete(couponId);

            mockMvc.perform(delete(COUPON_DELETE_FULL_PATH, couponId)
                            .with(csrf()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value(errorMessage));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for CouponAlreadyDeletedException")
        void deleteShouldReturnBadRequestForCouponAlreadyDeletedException() throws Exception {
            UUID couponId = UUID.randomUUID();
            String errorMessage = "Coupon is already deleted";

            doThrow(new CouponAlreadyDeletedException(errorMessage))
                    .when(couponService).delete(couponId);

            mockMvc.perform(delete(COUPON_DELETE_FULL_PATH, couponId)
                            .with(csrf()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(errorMessage));
        }
    }
}
