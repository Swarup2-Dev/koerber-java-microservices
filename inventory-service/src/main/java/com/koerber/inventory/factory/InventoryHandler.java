package com.koerber.inventory.factory;

import com.koerber.inventory.dto.ReserveInventoryRequest;
import com.koerber.inventory.dto.ReserveInventoryResponse;
import com.koerber.inventory.entity.InventoryBatch;

import java.util.List;

public interface InventoryHandler {
  List<InventoryBatch> getBatchesSortedByExpiry(Long productId);
  ReserveInventoryResponse reserve(ReserveInventoryRequest request);
}
