package com.acme.orderservice.api;

import com.acme.orderservice.service.PriceService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Validated query parameters for {@code GET /total}. The price and quantity bounds are the same as
 * for {@code GET /subtotal}; the discount is a whole percentage from 0 to 100. The endpoint is a
 * quote calculator: the caller chooses the discount (see {@code PriceService#total}).
 */
public record TotalRequest(
    @NotNull @PositiveOrZero @Max(SubtotalRequest.MAX_UNIT_PRICE_CENTS) Long unitPriceCents,
    @NotNull @PositiveOrZero @Max(SubtotalRequest.MAX_QUANTITY) Integer quantity,
    @NotNull @PositiveOrZero @Max(PriceService.MAX_DISCOUNT_PERCENT) Integer discountPercent) {}
