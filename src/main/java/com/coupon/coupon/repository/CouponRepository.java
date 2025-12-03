package com.coupon.coupon.repository;

import com.coupon.coupon.model.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
@Repository
public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    Boolean existsByCodeAndDeletedFalse(String code);
}
