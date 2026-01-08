package com.koerber.order.dto;

import lombok.Data;

import java.util.List;

@Data
public class ReserveInventoryResponse {
  private Long productId;
  private String productName;
  private Integer requestedQuantity;
  private Integer reservedQuantity;
  private List<Long> reservedFromBatchIds;
  private String message;
}
