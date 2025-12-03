package com.coupon.coupon.model.dto.response;

import com.coupon.coupon.shared.view.CouponView;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CouponResponseDTO {

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private UUID id;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private String code;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private String description;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private BigDecimal discountValue;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private LocalDateTime expirationDate;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private Boolean published;

    @JsonView(CouponView.GetAll.class)
    private Boolean deleted;

    @JsonView({CouponView.Create.class, CouponView.GetAll.class})
    private LocalDateTime createdAt;

    @JsonView(CouponView.GetAll.class)
    private LocalDateTime deletedAt;
}
