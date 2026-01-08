package com.koerber.order.service;

import com.koerber.order.dto.*;
import com.koerber.order.entity.OrderEntity;
import com.koerber.order.exception.DownstreamServiceException;
import com.koerber.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

  private final OrderRepository repository;
  private final RestTemplate restTemplate;

  @Value("${inventory.base-url:http://localhost:8081}")
  private String inventoryBaseUrl;

  @Value("${order.allow-partial:true}")
  private boolean allowPartialOrders;

  public OrderResponse placeOrder(OrderRequest request) {
    ReserveInventoryResponse reserveRes;
    try {
      ReserveInventoryRequest reserveReq = new ReserveInventoryRequest();
      reserveReq.setProductId(request.getProductId());
      reserveReq.setQuantity(request.getQuantity());

      reserveRes = restTemplate.postForObject(
          inventoryBaseUrl + "/inventory/update",
          reserveReq,
          ReserveInventoryResponse.class
      );
    } catch (RestClientException ex) {
      throw new DownstreamServiceException("Inventory service call failed", ex);
    }

    if (reserveRes == null || reserveRes.getReservedQuantity() == null) {
      throw new DownstreamServiceException("Inventory service returned empty response");
    }

    int reservedQty = reserveRes.getReservedQuantity();
    if (reservedQty == 0) {
      return OrderResponse.builder()
          .orderId(null)
          .productId(request.getProductId())
          .productName(reserveRes.getProductName())
          .quantity(request.getQuantity())
          .status("REJECTED")
          .reservedFromBatchIds(reserveRes.getReservedFromBatchIds())
          .message("Order rejected. " + reserveRes.getMessage())
          .build();
    }

    if (!allowPartialOrders && reservedQty < request.getQuantity()) {
      return OrderResponse.builder()
          .orderId(null)
          .productId(request.getProductId())
          .productName(reserveRes.getProductName())
          .quantity(request.getQuantity())
          .status("REJECTED")
          .reservedFromBatchIds(reserveRes.getReservedFromBatchIds())
          .message("Order rejected (partial orders disabled). " + reserveRes.getMessage())
          .build();
    }

    String status = (reservedQty == request.getQuantity()) ? "PLACED" : "PARTIALLY_PLACED";

    OrderEntity order = new OrderEntity();
    order.setProductId(request.getProductId());
    order.setProductName(reserveRes.getProductName());
    order.setQuantity(reservedQty);
    order.setStatus(status);
    order.setOrderDate(LocalDate.now());
    order.setReservedFromBatchIds(reserveRes.getReservedFromBatchIds());

    OrderEntity saved = repository.save(order);
    log.info("Order saved orderId={}, productId={}, qty={}, status={}",
        saved.getOrderId(), saved.getProductId(), saved.getQuantity(), saved.getStatus());

    String msg = status.equals("PLACED")
        ? "Order placed. Inventory reserved."
        : "Order partially placed. " + reserveRes.getMessage();

    return OrderResponse.builder()
        .orderId(saved.getOrderId())
        .productId(saved.getProductId())
        .productName(saved.getProductName())
        .quantity(saved.getQuantity())
        .status(saved.getStatus())
        .reservedFromBatchIds(saved.getReservedFromBatchIds())
        .message(msg)
        .build();
  }
}
