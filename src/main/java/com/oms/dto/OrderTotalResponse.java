package com.oms.dto;

import java.math.BigDecimal;

public record OrderTotalResponse(long orderId, BigDecimal totalValue) {}
