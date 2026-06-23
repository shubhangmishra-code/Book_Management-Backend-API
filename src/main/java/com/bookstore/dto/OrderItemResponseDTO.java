package com.bookstore.dto;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
    Long id,
    BookResponseDTO book,
    Integer quantity,
    BigDecimal price,
    BigDecimal subtotal
) {}
