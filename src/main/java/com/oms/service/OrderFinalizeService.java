package com.oms.service;

import com.oms.model.Order;
import com.oms.model.OrderLineItem;
import com.oms.model.OrderStatus;
import com.oms.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class OrderFinalizeService {
    private static final Logger LOG = LoggerFactory.getLogger(OrderFinalizeService.class);

    private final OrderRepository orderRepository;

    public OrderFinalizeService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void finalizePendingOrder(Long orderId) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                finalizeOnce(orderId);
                return;
            } catch (OptimisticLockingFailureException ex) {
                if (attempt == 3) {
                    LOG.warn("order {} finalize failed after retries", orderId, ex);
                }
            }
        }
    }

    private void finalizeOnce(Long orderId) {
        Order order = orderRepository.findWithLineItemsById(orderId).orElse(null);
        if (order == null) {
            LOG.warn("finalize: order {} gone", orderId);
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (OrderLineItem line : order.getLineItems()) {
            total = total.add(line.lineTotal());
        }
        order.setTotalValue(total.setScale(2, RoundingMode.HALF_UP));
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
    }
}
