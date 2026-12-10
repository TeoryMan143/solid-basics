package com.example.checkout.notify;

import com.example.checkout.Order;

/** Reason to change: how and when we contact customers (support). */
public class OrderNotifier {
    private final SmtpEmailSender emailSender = new SmtpEmailSender();
    private final SmsNotifier smsSender = new SmsNotifier();

    public void sendConfirmations(Order order) {
        String confirmation = "Order " + order.getId() + " confirmed";
        emailSender.sendEmail(order.getCustomerEmail(), confirmation, "Total: " + order.getTotal());
        if (order.getCustomerPhone() != null) {
            smsSender.sendSms(order.getCustomerPhone(), confirmation + ". Total: " + order.getTotal());
        }
    }
}
