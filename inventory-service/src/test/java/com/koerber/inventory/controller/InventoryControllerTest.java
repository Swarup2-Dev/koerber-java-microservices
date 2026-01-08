package com.koerber.inventory.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryControllerTest {

  @Autowired
  MockMvc mockMvc;

  @Test
  void getInventoryShouldReturn200ForExistingProduct() throws Exception {
    mockMvc.perform(get("/inventory/1005"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.productId").value(1005));
  }

  @Test
  void reserveShouldReturn200Or206() throws Exception {
    mockMvc.perform(post("/inventory/update")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{"productId":1002,"quantity":3}"))
        .andExpect(status().is2xxSuccessful())
        .andExpect(jsonPath("$.productId").value(1002));
  }
}
