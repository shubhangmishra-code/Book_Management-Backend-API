package com.bookstore.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponseDTO(
    Long id,
    BigDecimal totalPrice,
    String status,
    List<OrderItemResponseDTO> orderItems,
    Long createdAt
) {}
