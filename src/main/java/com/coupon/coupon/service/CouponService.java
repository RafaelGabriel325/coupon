package com.coupon.coupon.service;

import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CouponService {

    CouponResponseDTO create(CouponRequestDTO couponRequest);

    List<CouponResponseDTO> getAll();

    void delete(UUID id);
}
