package com.bookstore.dto;

import java.math.BigDecimal;

public record BookResponseDTO(
    Long id,
    String title,
    String author,
    String genre,
    String isbn,
    BigDecimal price,
    String description,
    Integer stockQuantity,
    String imageUrl,
    Long createdAt,
    Long updatedAt
) {}
