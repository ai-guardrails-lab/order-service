package com.acme.orderservice.service;

import org.springframework.stereotype.Service;

@Service
public class PriceService {
  /** The largest discount, in whole percent; {@code TotalRequest} validates against it too. */
  public static final int MAX_DISCOUNT_PERCENT = 100;

  public long subtotal(long unitPriceCents, int quantity) {
    if (unitPriceCents < 0 || quantity < 0) {
      throw new IllegalArgumentException("Price and quantity must be nonnegative");
    }
    return Math.multiplyExact(unitPriceCents, quantity);
  }

  /**
   * The subtotal less a whole-percent discount. The discount is rounded down to the cent, so the
   * customer is never charged less than the exact discounted amount.
   *
   * <p>This is a quote: the caller chooses the discount. Nothing may charge a customer from it;
   * once orders or payments exist, their discount must come from data the caller cannot choose.
   */
  public long total(long unitPriceCents, int quantity, int discountPercent) {
    if (discountPercent < 0 || discountPercent > MAX_DISCOUNT_PERCENT) {
      throw new IllegalArgumentException("Discount must be between 0 and 100 percent");
    }
    long subtotal = subtotal(unitPriceCents, quantity);
    long discount = Math.multiplyExact(subtotal, discountPercent) / 100;
    return subtotal - discount;
  }
}
