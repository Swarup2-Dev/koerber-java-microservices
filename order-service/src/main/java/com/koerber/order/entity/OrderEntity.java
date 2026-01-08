package com.koerber.order.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class OrderEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long orderId;

  private Long productId;
  private String productName;
  private Integer quantity;
  private String status;
  private LocalDate orderDate;

  @ElementCollection
  @CollectionTable(name = "order_reserved_batches", joinColumns = @JoinColumn(name = "order_id"))
  @Column(name = "batch_id")
  private List<Long> reservedFromBatchIds = new ArrayList<>();
}
