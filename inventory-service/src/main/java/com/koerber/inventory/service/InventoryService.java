package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.ReserveInventoryRequest;
import com.koerber.inventory.dto.ReserveInventoryResponse;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.exception.ProductNotFoundException;
import com.koerber.inventory.factory.InventoryHandlerFactory;
import com.koerber.inventory.mapper.InventoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

  private final InventoryHandlerFactory factory;

  public InventoryResponse getInventory(Long productId) {
    List<InventoryBatch> batches = factory.getHandler().getBatchesSortedByExpiry(productId);
    if (batches.isEmpty()) {
      throw new ProductNotFoundException(productId);
    }
    log.info("Fetched {} batches for productId={}", batches.size(), productId);
    return InventoryMapper.toResponse(productId, batches);
  }

  public ReserveInventoryResponse reserveInventory(ReserveInventoryRequest request) {
    log.info("Reserve request productId={}, qty={}", request.getProductId(), request.getQuantity());
    return factory.getHandler().reserve(request);
  }
}
