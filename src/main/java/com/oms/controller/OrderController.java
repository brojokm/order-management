package com.oms.controller;

import com.oms.dto.OrderCreateRequest;
import com.oms.dto.OrderStatusPatchRequest;
import com.oms.dto.OrderSummaryResponse;
import com.oms.dto.OrderTotalResponse;
import com.oms.dto.PendingOrderAcceptedResponse;
import com.oms.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PendingOrderAcceptedResponse createOrder(@Valid @RequestBody OrderCreateRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/customers/{customerId}/orders")
    public List<OrderSummaryResponse> listForCustomer(@PathVariable long customerId) {
        return orderService.listForCustomer(customerId);
    }

    @PatchMapping("/orders/{orderId}/status")
    public OrderSummaryResponse patchStatus(
            @PathVariable long orderId,
            @Valid @RequestBody OrderStatusPatchRequest request) {
        return orderService.updateStatus(orderId, request);
    }

    @GetMapping("/orders/{orderId}/total-value")
    public OrderTotalResponse totalValue(@PathVariable long orderId) {
        return orderService.getTotalValue(orderId);
    }

    @DeleteMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void softDelete(@PathVariable long orderId) {
        orderService.softDelete(orderId);
    }
}
