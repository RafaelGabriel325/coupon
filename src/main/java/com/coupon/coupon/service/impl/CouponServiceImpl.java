package com.coupon.coupon.service.impl;

import com.coupon.coupon.exception.CouponAlreadyDeletedException;
import com.coupon.coupon.exception.CouponNotFoundException;
import com.coupon.coupon.exception.InvalidCouponDataException;
import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;
import com.coupon.coupon.model.entity.Coupon;
import com.coupon.coupon.model.mapper.CouponMapper;
import com.coupon.coupon.repository.CouponRepository;
import com.coupon.coupon.service.CouponService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.coupon.coupon.util.CouponCodeUtil.sanitizeCode;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CouponServiceImpl.class);
    private static final CouponMapper mapper = CouponMapper.INSTANCE;
    private final CouponRepository couponRepository;

    @Override
    @Transactional
    public CouponResponseDTO create(CouponRequestDTO couponRequest) {
        LOGGER.info("Creating a new coupon with code: {}", couponRequest.getCode());

        var couponEntity = mapper.requestDtoToEntity(couponRequest);

        couponEntity.setCode(sanitizeCode(couponRequest.getCode()));

        validateCouponCode(couponEntity.getCode());
        validateCouponCodeExists(couponEntity.getCode());

        this.couponRepository.save(couponEntity);
        return mapper.entityToResponseDto(couponEntity);
    }

    @Override
    public List<CouponResponseDTO> getAll() {
        LOGGER.info("Getting all coupons");
        return this.couponRepository
                .findAll()
                .stream()
                .map(mapper::entityToResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        LOGGER.info("Deleting coupon with ID: {}", id);
        var couponEntity = findById(id);

        if (couponEntity.getDeleted()) {
            throw new CouponAlreadyDeletedException("Coupon is already deleted");
        }

        couponEntity.setDeleted(true);
        couponEntity.setDeletedAt(LocalDateTime.now());
        this.couponRepository.save(couponEntity);
    }

    private Coupon findById(UUID id) {
        return this.couponRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Coupon with ID {} not found", id);
                    return new CouponNotFoundException("Coupon not found");
                });
    }

    private void validateCouponCode(String code) {
        if (code == null || code.length() != 6 || !code.matches("[a-zA-Z0-9]{6}")) {
            throw new InvalidCouponDataException("The code should result in 6 alphanumeric characters after sanitization");
        }
    }

    private void validateCouponCodeExists(String code) {
        if (couponRepository.existsByCodeAndDeletedFalse(code)) {
            throw new InvalidCouponDataException("There is already an active coupon with this code");
        }
    }
}
