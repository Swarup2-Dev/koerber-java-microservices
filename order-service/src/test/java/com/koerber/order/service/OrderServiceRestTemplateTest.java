package com.koerber.order.service;

import com.koerber.order.dto.OrderRequest;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceRestTemplateTest {

  private OrderRepository repo;
  private RestTemplate restTemplate;
  private MockRestServiceServer server;
  private OrderService service;

  @BeforeEach
  void setup() {
    repo = mock(OrderRepository.class);
    restTemplate = new RestTemplate();
    server = MockRestServiceServer.createServer(restTemplate);
    service = new OrderService(repo, restTemplate);
    ReflectionTestUtils.setField(service, "inventoryBaseUrl", "http://localhost:8081");
    ReflectionTestUtils.setField(service, "allowPartialOrders", true);

    when(repo.save(any())).thenAnswer(inv -> {
      var e = inv.getArgument(0, com.koerber.order.entity.OrderEntity.class);
      e.setOrderId(1L);
      return e;
    });
  }

  @Test
  void shouldPlaceOrderWhenInventoryReservesFull() {
    server.expect(requestTo("http://localhost:8081/inventory/update"))
        .andExpect(method(org.springframework.http.HttpMethod.POST))
        .andRespond(withSuccess(
            "{ "productId":1002, "productName":"Smartphone", "requestedQuantity":3, "reservedQuantity":3, "reservedFromBatchIds":[9], "message":"Inventory reserved successfully." }",
            MediaType.APPLICATION_JSON
        ));

    OrderRequest req = new OrderRequest();
    req.setProductId(1002L);
    req.setQuantity(3);

    var res = service.placeOrder(req);
    assertEquals("PLACED", res.getStatus());
    assertEquals(1L, res.getOrderId());

    server.verify();
  }
}
