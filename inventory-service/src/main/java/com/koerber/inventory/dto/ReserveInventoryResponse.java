package com.koerber.inventory.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ReserveInventoryResponse {
  private Long productId;
  private String productName;
  private Integer requestedQuantity;
  private Integer reservedQuantity;
  private List<Long> reservedFromBatchIds;
  private String message;
}
