package com.koerber.order.controller;

import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order", description = "Order placement APIs")
public class OrderController {

  private final OrderService service;

  @PostMapping
  @Operation(summary = "Place an order and reserve inventory")
  public OrderResponse placeOrder(@Valid @RequestBody OrderRequest request) {
    log.info("Place order productId={}, qty={}", request.getProductId(), request.getQuantity());
    return service.placeOrder(request);
  }
}
