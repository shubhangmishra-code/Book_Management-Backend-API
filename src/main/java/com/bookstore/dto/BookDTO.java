package com.bookstore.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BookDTO(
    @NotBlank(message = "Title is required") String title,
    @NotBlank(message = "Author is required") String author,
    String genre,
    @NotBlank(message = "ISBN is required") String isbn,
    @NotNull @DecimalMin("0.01") BigDecimal price,
    String description,
    @NotNull @Min(value = 0, message = "Stock quantity cannot be negative") Integer stockQuantity,
    String imageUrl
) {}
