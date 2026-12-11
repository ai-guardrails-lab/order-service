package com.acme.orderservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

class PriceServiceTest {
  private final PriceService service = new PriceService();

  @Test
  void calculatesSubtotal() {
    assertEquals(600L, service.subtotal(200L, 3));
  }

  @Test
  void rejectsNegativeQuantity() {
    assertThrows(IllegalArgumentException.class, () -> service.subtotal(200L, -1));
  }

  @Test
  void rejectsNegativePrice() {
    assertThrows(IllegalArgumentException.class, () -> service.subtotal(-1L, 3));
  }

  /** Zero is a valid price (free item) and a valid quantity; found by mutation testing. */
  @Test
  void acceptsZeroPriceAndZeroQuantity() {
    assertEquals(0L, service.subtotal(0L, 3));
    assertEquals(0L, service.subtotal(200L, 0));
  }

  @Test
  void rejectsOverflow() {
    assertThrows(ArithmeticException.class, () -> service.subtotal(Long.MAX_VALUE, 2));
  }

  @Test
  void appliesDiscount() {
    assertEquals(450L, service.total(150L, 3, 0));
    assertEquals(405L, service.total(150L, 3, 10));
    assertEquals(0L, service.total(150L, 3, 100));
  }

  /** 333 cents less 10% is 299.7: the 33.3-cent discount rounds down, so the total rounds up. */
  @Test
  void roundsTheDiscountDown() {
    assertEquals(300L, service.total(333L, 1, 10));
  }

  /** Half a cent and more still rounds the discount down, never to nearest (found by mutants). */
  @Test
  void roundsTheDiscountDownAtAndAboveHalfACent() {
    assertEquals(302L, service.total(335L, 1, 10));
    assertEquals(306L, service.total(339L, 1, 10));
  }

  /**
   * 29% of 100 cents is exactly 29; floating-point arithmetic would give 28.999... and charge 72.
   */
  @Test
  void computesTheDiscountExactly() {
    assertEquals(71L, service.total(100L, 1, 29));
  }

  /**
   * Every whole percent against exact decimal arithmetic, for subtotals around each rounding edge.
   */
  @Test
  void matchesExactDecimalArithmeticForEveryPercent() {
    long[] subtotals = {0, 1, 99, 100, 101, 333, 335, 339, 999, 12_345, 1_000_000_000_000L};
    for (long subtotal : subtotals) {
      for (int percent = 0; percent <= PriceService.MAX_DISCOUNT_PERCENT; percent++) {
        long discount =
            BigDecimal.valueOf(subtotal)
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN)
                .longValueExact();
        assertEquals(
            subtotal - discount,
            service.total(subtotal, 1, percent),
            "subtotal " + subtotal + " at " + percent + "%");
      }
    }
  }

  @Test
  void rejectsDiscountOutsideZeroToHundred() {
    assertThrows(IllegalArgumentException.class, () -> service.total(200L, 3, -1));
    assertThrows(IllegalArgumentException.class, () -> service.total(200L, 3, 101));
  }

  @Test
  void totalRejectsInvalidPriceAndQuantityLikeSubtotal() {
    assertThrows(IllegalArgumentException.class, () -> service.total(-1L, 3, 10));
    assertThrows(IllegalArgumentException.class, () -> service.total(200L, -1, 10));
    assertThrows(ArithmeticException.class, () -> service.total(Long.MAX_VALUE, 2, 10));
    // The subtotal fits, but subtotal * percent does not: the discount must not wrap silently.
    assertThrows(ArithmeticException.class, () -> service.total(Long.MAX_VALUE / 50, 1, 100));
  }
}
