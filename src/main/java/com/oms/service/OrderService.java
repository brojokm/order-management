package com.oms.service;

import com.oms.dto.OrderCreateRequest;
import com.oms.dto.OrderStatusPatchRequest;
import com.oms.dto.OrderSummaryResponse;
import com.oms.dto.OrderTotalResponse;
import com.oms.dto.PendingOrderAcceptedResponse;
import com.oms.events.OrderPendingEvent;
import com.oms.exception.DomainException;
import com.oms.exception.NotFoundException;
import com.oms.exception.OrderNotReadyException;
import com.oms.model.Customer;
import com.oms.model.Order;
import com.oms.model.OrderLineItem;
import com.oms.model.OrderStatus;
import com.oms.repository.CustomerRepository;
import com.oms.repository.OrderRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PendingOrderAcceptedResponse createOrder(OrderCreateRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not found: " + request.customerId()));

        Order order = new Order(customer, request.orderDate(), OrderStatus.PENDING);
        for (OrderCreateRequest.OrderLineRequest line : request.items()) {
            order.addLineItem(new OrderLineItem(line.price(), line.quantity()));
        }

        Order saved = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderPendingEvent(saved.getId()));
        return new PendingOrderAcceptedResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> listForCustomer(long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new NotFoundException("Customer not found: " + customerId);
        }
        List<Order> rows = orderRepository.findAllByCustomer_IdOrderByOrderDateDesc(customerId);
        List<OrderSummaryResponse> out = new ArrayList<>(rows.size());
        for (Order row : rows) {
            out.add(toSummary(row));
        }
        return out;
    }

    @Transactional
    public OrderSummaryResponse updateStatus(long orderId, OrderStatusPatchRequest patch) {
        Order order = orderRepository.findWithLineItemsById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        validateManualTransition(order.getStatus(), patch.status());
        order.setStatus(patch.status());
        orderRepository.save(order);
        return toSummary(order);
    }

    @Transactional(readOnly = true)
    public OrderTotalResponse getTotalValue(long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.SHIPPED) {
            throw new OrderNotReadyException("Total only available when order is CONFIRMED");
        }
        if (order.getTotalValue() == null) {
            throw new OrderNotReadyException("Total not ready yet");
        }
        return new OrderTotalResponse(orderId, order.getTotalValue());
    }

    @Transactional
    public void softDelete(long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        orderRepository.delete(order);
    }

    private static void validateManualTransition(OrderStatus current, OrderStatus target) {
        if (target == OrderStatus.PENDING || target == OrderStatus.CONFIRMED) {
            throw new DomainException("That status is system-controlled");
        }
        if (current == OrderStatus.SHIPPED) {
            throw new DomainException("Already shipped");
        }
        if (target != OrderStatus.SHIPPED) {
            throw new DomainException("Use SHIPPED here");
        }
        if (current != OrderStatus.CONFIRMED) {
            throw new DomainException("Ship only after CONFIRMED");
        }
    }

    private static OrderSummaryResponse toSummary(Order o) {
        List<OrderLineItem> lines = o.getLineItems();
        List<OrderSummaryResponse.OrderLineItemResponse> itemDtos = new ArrayList<>(lines.size());
        for (OrderLineItem li : lines) {
            itemDtos.add(new OrderSummaryResponse.OrderLineItemResponse(
                    li.getId(), li.getPrice(), li.getQuantity()));
        }
        return new OrderSummaryResponse(
                o.getId(),
                o.getVersion(),
                o.getCustomer().getId(),
                o.getOrderDate(),
                o.getStatus(),
                o.getTotalValue(),
                itemDtos);
    }
}
