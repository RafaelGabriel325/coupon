package com.coupon.coupon.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "coupon")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private UUID id;

    @Column(name = "code")
    @NotBlank(message = "Code is mandatory")
    @Size(min = 6, max = 6, message = "The code must be exactly 6 characters long")
    private String code;

    @Column(name = "description")
    @NotBlank(message = "Description is mandatory")
    private String description;

    @Column(name = "discount_value")
    @NotNull(message = "Discount value is mandatory")
    @DecimalMin(value = "0.5", message = "The minimum discount value is 0.5")
    private BigDecimal discountValue;

    @Column(name = "expiration_date")
    @NotNull(message = "Expiration date is mandatory")
    @Future(message = "The expiration date must be in the future.")
    private LocalDateTime expirationDate;

    @Column(name = "published", nullable = false)
    private Boolean published = false;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "deleted_at", updatable = false)
    private LocalDateTime deletedAt;
}
