package com.oms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderCreateRequest(
        @NotNull Long customerId,
        @NotNull LocalDate orderDate,
        @NotEmpty @Valid List<OrderLineRequest> items
) {
    public record OrderLineRequest(
            @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal price,
            @Min(1) int quantity
    ) {}
}
