package com.koerber.inventory.exception;

public class InsufficientStockException extends RuntimeException {
  public InsufficientStockException(Long productId, int requested, int reserved) {
    super("Insufficient stock for productId=" + productId + ". requested=" + requested + ", reserved=" + reserved);
  }
}
