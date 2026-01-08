package com.koerber.inventory.mapper;

import com.koerber.inventory.dto.InventoryBatchDto;
import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.entity.InventoryBatch;

import java.util.List;

public final class InventoryMapper {

  private InventoryMapper() {}

  public static InventoryResponse toResponse(Long productId, List<InventoryBatch> batches) {
    String name = batches.isEmpty() ? null : batches.get(0).getProductName();
    return InventoryResponse.builder()
        .productId(productId)
        .productName(name)
        .batches(batches.stream().map(InventoryMapper::toDto).toList())
        .build();
  }

  public static InventoryBatchDto toDto(InventoryBatch b) {
    return InventoryBatchDto.builder()
        .batchId(b.getBatchId())
        .quantity(b.getQuantity())
        .expiryDate(b.getExpiryDate())
        .build();
  }
}
