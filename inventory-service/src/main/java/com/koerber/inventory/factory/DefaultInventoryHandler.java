package com.koerber.inventory.factory;

import com.koerber.inventory.dto.ReserveInventoryRequest;
import com.koerber.inventory.dto.ReserveInventoryResponse;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.exception.InsufficientStockException;
import com.koerber.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DefaultInventoryHandler implements InventoryHandler {

  private final InventoryBatchRepository repository;

  @Value("${inventory.reservation.allow-partial:true}")
  private boolean allowPartial;

  @Override
  public List<InventoryBatch> getBatchesSortedByExpiry(Long productId) {
    return repository.findByProductIdOrderByExpiryDateAsc(productId);
  }

  /**
   * FEFO reservation (First Expire, First Out).
   */
  @Override
  @Transactional
  public ReserveInventoryResponse reserve(ReserveInventoryRequest request) {
    List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

    if (batches.isEmpty()) {
      return ReserveInventoryResponse.builder()
          .productId(request.getProductId())
          .productName(null)
          .requestedQuantity(request.getQuantity())
          .reservedQuantity(0)
          .reservedFromBatchIds(List.of())
          .message("No inventory found for product.")
          .build();
    }

    int remaining = request.getQuantity();
    int reserved = 0;
    List<Long> reservedBatchIds = new ArrayList<>();
    String productName = batches.get(0).getProductName();

    for (InventoryBatch batch : batches) {
      if (remaining <= 0) break;

      int available = batch.getQuantity() == null ? 0 : batch.getQuantity();
      if (available <= 0) continue;

      int take = Math.min(available, remaining);
      batch.setQuantity(available - take);
      repository.save(batch);

      reserved += take;
      remaining -= take;
      reservedBatchIds.add(batch.getBatchId());
    }

    if (!allowPartial && reserved < request.getQuantity()) {
      // In strict mode, fail fast (client can retry/handle).
      log.warn("Strict reservation failed productId={}, requested={}, reserved={}",
          request.getProductId(), request.getQuantity(), reserved);
      throw new InsufficientStockException(request.getProductId(), request.getQuantity(), reserved);
    }

    String msg = (reserved == request.getQuantity())
        ? "Inventory reserved successfully."
        : "Insufficient stock. Reserved partial quantity: " + reserved;

    return ReserveInventoryResponse.builder()
        .productId(request.getProductId())
        .productName(productName)
        .requestedQuantity(request.getQuantity())
        .reservedQuantity(reserved)
        .reservedFromBatchIds(reservedBatchIds)
        .message(msg)
        .build();
  }
}
