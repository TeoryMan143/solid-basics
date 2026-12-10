package com.example.checkout.notify;

import com.example.checkout.Order;
import com.example.checkout.OrderPlacedListener;

public class EmailConfirmation implements OrderPlacedListener {
    private final EmailSender emailSender;

    public EmailConfirmation(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void onOrderPlaced(Order order) {
        emailSender.sendEmail(order.getCustomerEmail(),
                "Order " + order.getId() + " confirmed", "Total: " + order.getTotal());
    }
}
