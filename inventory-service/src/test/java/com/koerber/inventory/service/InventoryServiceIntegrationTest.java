package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InventoryServiceIntegrationTest {

  @Autowired
  InventoryService service;

  @Test
  void shouldReturnBatchesSortedByExpiry() {
    InventoryResponse res = service.getInventory(1005L);
    assertNotNull(res);
    assertEquals(1005L, res.getProductId());
    assertTrue(res.getBatches().size() >= 2);
    assertTrue(res.getBatches().get(0).getExpiryDate()
        .isBefore(res.getBatches().get(1).getExpiryDate()));
  }
}
