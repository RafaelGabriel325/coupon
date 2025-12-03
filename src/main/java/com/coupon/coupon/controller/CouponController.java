package com.coupon.coupon.controller;

import com.coupon.coupon.model.dto.request.CouponRequestDTO;
import com.coupon.coupon.model.dto.response.CouponResponseDTO;
import com.coupon.coupon.service.CouponService;
import com.coupon.coupon.shared.view.CouponView;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.coupon.coupon.shared.constant.PathsConstants.*;

@RestController
@RequestMapping(COUPON_BASE)
@Tag(name = "Coupon", description = "Endpoints for managing coupons")
public class CouponController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CouponController.class);

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping(value = COUPON_GET_ALL)
    @JsonView(CouponView.GetAll.class)
    @Operation(
            summary = "List all coupons",
            description = "Returns a list of all registered coupons.",
            tags = {"Coupon"},
            responses = {
                    @ApiResponse(
                            description = "Success", responseCode = "200",
                            content = @Content(mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = CouponResponseDTO.class)
                                    )
                            )
                    ),
                    @ApiResponse(description = "Invalid Request", responseCode = "400"),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500"),
            }
    )
    public ResponseEntity<List<CouponResponseDTO>> getAll() {
        LOGGER.info("Finding all coupons");
        List<CouponResponseDTO> couponResponseDTOS = this.couponService.getAll();
        return ResponseEntity.ok(couponResponseDTOS);
    }

    @PostMapping(COUPON_CREATE)
    @JsonView(CouponView.Create.class)
    @Operation(
            summary = "Create a new coupon",
            description = """
                    Creates a new coupon based on the provided data.
                    A coupon must contain:
                    - code (6 alphanumeric characters)
                    - description
                    - discountValue (min 0.5)
                    - expirationDate (must be in the future)
                    """,
            tags = {"Coupon"},
            responses = {
                    @ApiResponse(
                            description = "Coupon created successfully",
                            responseCode = "201",
                            content = @Content(schema = @Schema(implementation = CouponResponseDTO.class))
                    ),
                    @ApiResponse(description = "Invalid Request", responseCode = "400"),
                    @ApiResponse(description = "Unauthorized", responseCode = "401"),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500"),
            }
    )
    public ResponseEntity<CouponResponseDTO> create(@Valid @RequestBody CouponRequestDTO couponRequestDTO) {
        LOGGER.info("Creating a new coupon");
        CouponResponseDTO createdCouponResponseDTO = this.couponService.create(couponRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCouponResponseDTO);
    }

    @DeleteMapping(COUPON_DELETE)
    @Operation(
            summary = "Delete a coupon",
            description = "Deletes a coupon by its ID.",
            tags = {"Coupon"},
            responses = {
                    @ApiResponse(description = "Deleted successfully", responseCode = "204"),
                    @ApiResponse(description = "Invalid Request", responseCode = "400"),
                    @ApiResponse(description = "Unauthorized", responseCode = "401"),
                    @ApiResponse(description = "Coupon not found", responseCode = "404"),
                    @ApiResponse(description = "Internal Server Error", responseCode = "500"),
            }
    )
    public ResponseEntity<Void> delete(@PathVariable(value = "id") UUID id) {
        LOGGER.info("Deleting coupon with ID: {}", id);
        this.couponService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
