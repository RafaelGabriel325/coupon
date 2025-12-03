package com.coupon.coupon.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CouponRequestDTO {

    @NotBlank(message = "Code is mandatory")
    @Size(min = 6, max = 6, message = "The code must be exactly 6 characters long")
    private String code;

    @NotBlank(message = "Description is mandatory")
    private String description;

    @NotNull(message = "Discount value is mandatory")
    @DecimalMin(value = "0.5", message = "The minimum discount value is 0.5")
    private BigDecimal discountValue;

    @NotNull(message = "Expiration date is mandatory")
    @Future(message = "The expiration date must be in the future.")
    private LocalDateTime expirationDate;

    private Boolean published = false;
    private Boolean deleted = false;
}
