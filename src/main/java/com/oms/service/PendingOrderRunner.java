package com.oms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class PendingOrderRunner {

    private static final Logger LOG = LoggerFactory.getLogger(PendingOrderRunner.class);

    private final OrderFinalizeService orderFinalizeService;

    public PendingOrderRunner(OrderFinalizeService orderFinalizeService) {
        this.orderFinalizeService = orderFinalizeService;
    }

    @Async
    public void runFinalize(Long orderId) {
        try {
            orderFinalizeService.finalizePendingOrder(orderId);
        } catch (RuntimeException ex) {
            LOG.error("async finalize blew up for order {}", orderId, ex);
        }
    }
}
