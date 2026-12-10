package com.example.checkout.notify;

import com.example.checkout.Order;
import com.example.checkout.OrderPlacedListener;

public class SmsConfirmation implements OrderPlacedListener {
    private final SmsSender smsSender;

    public SmsConfirmation(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void onOrderPlaced(Order order) {
        if (order.getCustomerPhone() == null) {
            return;
        }
        smsSender.sendSms(order.getCustomerPhone(),
                "Order " + order.getId() + " confirmed. Total: " + order.getTotal());
    }
}
