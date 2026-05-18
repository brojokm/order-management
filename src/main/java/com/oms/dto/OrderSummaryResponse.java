package com.oms.dto;

import com.oms.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderSummaryResponse(
        long id,
        long version,
        long customerId,
        LocalDate orderDate,
        OrderStatus status,
        BigDecimal totalValue,
        List<OrderLineItemResponse> items
) {
    public record OrderLineItemResponse(long id, BigDecimal price, int quantity) {}
}
