package com.acme.orderservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
  }
}
