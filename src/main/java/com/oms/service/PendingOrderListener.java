package com.oms.service;

import com.oms.events.OrderPendingEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PendingOrderListener {
    private final PendingOrderRunner pendingOrderRunner;

    public PendingOrderListener(PendingOrderRunner pendingOrderRunner) {
        this.pendingOrderRunner = pendingOrderRunner;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPending(OrderPendingEvent event) {
        pendingOrderRunner.runFinalize(event.orderId());
    }
}
