package com.koerber.inventory.factory;

import com.koerber.inventory.dto.ReserveInventoryRequest;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.repository.InventoryBatchRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DefaultInventoryHandlerUnitTest {

  @Test
  void reserveShouldReduceQuantityFromEarliestExpiry() {
    InventoryBatchRepository repo = mock(InventoryBatchRepository.class);

    InventoryBatch b1 = new InventoryBatch();
    b1.setBatchId(1L); b1.setProductId(1001L); b1.setProductName("Laptop");
    b1.setQuantity(5); b1.setExpiryDate(LocalDate.of(2026, 1, 1));

    InventoryBatch b2 = new InventoryBatch();
    b2.setBatchId(2L); b2.setProductId(1001L); b2.setProductName("Laptop");
    b2.setQuantity(10); b2.setExpiryDate(LocalDate.of(2026, 2, 1));

    when(repo.findByProductIdOrderByExpiryDateAsc(1001L)).thenReturn(List.of(b1, b2));
    when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

    DefaultInventoryHandler handler = new DefaultInventoryHandler(repo);

    ReserveInventoryRequest req = new ReserveInventoryRequest();
    req.setProductId(1001L);
    req.setQuantity(6);

    var res = handler.reserve(req);

    assertEquals(6, res.getReservedQuantity());
    assertEquals(List.of(1L, 2L), res.getReservedFromBatchIds());

    // verify quantities updated
    assertEquals(0, b1.getQuantity());
    assertEquals(9, b2.getQuantity());
    verify(repo, atLeastOnce()).save(any());
  }
}
