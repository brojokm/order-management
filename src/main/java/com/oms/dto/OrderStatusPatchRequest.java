package com.oms.dto;

import com.oms.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusPatchRequest(@NotNull OrderStatus status) {}
