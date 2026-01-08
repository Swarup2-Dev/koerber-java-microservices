package com.koerber.order.service;

import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.ReserveInventoryResponse;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceUnitTest {

  @Test
  void shouldPlaceOrderWhenInventoryReserved() {
    OrderRepository repo = mock(OrderRepository.class);
    RestTemplate rest = mock(RestTemplate.class);

    OrderService service = new OrderService(repo, rest);

    // inject base url (default used if not set by Spring)
    try {
      var f = OrderService.class.getDeclaredField("inventoryBaseUrl");
      f.setAccessible(true);
      f.set(service, "http://localhost:8081");
    } catch (Exception ignored) {}

    ReserveInventoryResponse reserveRes = new ReserveInventoryResponse();
    reserveRes.setProductId(1002L);
    reserveRes.setProductName("Smartphone");
    reserveRes.setRequestedQuantity(3);
    reserveRes.setReservedQuantity(3);
    reserveRes.setReservedFromBatchIds(List.of(9L));
    reserveRes.setMessage("Inventory reserved successfully.");

    when(rest.postForObject(anyString(), any(), eq(ReserveInventoryResponse.class)))
        .thenReturn(reserveRes);

    when(repo.save(any())).thenAnswer(inv -> {
      var entity = inv.getArgument(0, com.koerber.order.entity.OrderEntity.class);
      entity.setOrderId(99L);
      return entity;
    });

    OrderRequest req = new OrderRequest();
    req.setProductId(1002L);
    req.setQuantity(3);

    var res = service.placeOrder(req);

    assertEquals("PLACED", res.getStatus());
    assertEquals(99L, res.getOrderId());
    assertEquals(List.of(9L), res.getReservedFromBatchIds());
    verify(repo, times(1)).save(any());
  }
}
