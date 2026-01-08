package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.ReserveInventoryRequest;
import com.koerber.inventory.dto.ReserveInventoryResponse;
import com.koerber.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Inventory batches and reservation APIs")
public class InventoryController {

  private final InventoryService service;

  @GetMapping("/{productId}")
  @Operation(summary = "Get inventory batches sorted by expiry date (ascending)")
  public InventoryResponse getInventory(@PathVariable Long productId) {
    return service.getInventory(productId);
  }

  @PostMapping("/update")
  @Operation(summary = "Reserve inventory (FEFO) and reduce stock")
  public ResponseEntity<ReserveInventoryResponse> reserve(@Valid @RequestBody ReserveInventoryRequest request) {
    ReserveInventoryResponse res = service.reserveInventory(request);

    if (res.getReservedQuantity() == null) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }

    if (res.getReservedQuantity().equals(res.getRequestedQuantity())) {
      return ResponseEntity.ok(res);
    }
    if (res.getReservedQuantity() > 0) {
      return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(res);
    }
    return ResponseEntity.status(HttpStatus.CONFLICT).body(res);
  }
}
