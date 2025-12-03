package com.coupon.coupon.model.mapper;

import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;
import com.coupon.coupon.model.entity.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CouponMapper {
    CouponMapper INSTANCE = Mappers.getMapper(CouponMapper.class);

    Coupon requestDtoToEntity(CouponRequestDTO couponRequestDTO);

    CouponResponseDTO entityToResponseDto(Coupon coupon);
}
