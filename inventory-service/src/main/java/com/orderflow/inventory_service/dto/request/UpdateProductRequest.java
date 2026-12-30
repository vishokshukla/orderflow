package com.orderflow.inventory_service.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateProductRequest(

        @NotNull
        @PositiveOrZero
        Integer quantity
) {
}
