package com.koerber.inventory.factory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryHandlerFactory {

  private final DefaultInventoryHandler defaultHandler;

  /**
   * Factory method. Later you can return different handler implementations
   * based on product type, warehouse, strategy, etc.
   */
  public InventoryHandler getHandler() {
    return defaultHandler;
  }
}
