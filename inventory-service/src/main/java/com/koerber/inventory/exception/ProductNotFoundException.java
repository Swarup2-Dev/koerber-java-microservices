package com.koerber.inventory.exception;

public class ProductNotFoundException extends RuntimeException {
  public ProductNotFoundException(Long productId) {
    super("No inventory found for productId=" + productId);
  }
}
