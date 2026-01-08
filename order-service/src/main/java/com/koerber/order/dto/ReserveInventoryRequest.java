package com.koerber.order.dto;

import lombok.Data;

@Data
public class ReserveInventoryRequest {
  private Long productId;
  private Integer quantity;
}
