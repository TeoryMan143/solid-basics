package com.example.checkout;

import com.example.checkout.notify.NotificationChannel;
import com.example.checkout.notify.SmsNotifier;
import com.example.checkout.notify.SmtpEmailSender;
import com.example.checkout.payment.CreditCardPayment;
import com.example.checkout.payment.GiftCardPayment;
import com.example.checkout.payment.PayPalPayment;
import com.example.checkout.payment.PaymentMethod;
import com.example.checkout.persistence.MySqlOrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Handles orders
public class OrderService {

    private MySqlOrderRepository repo = new MySqlOrderRepository();

    // process the order. returns null if something went wrong
    public Order proc(Order o) {
        // check order
        if (o.getItems() == null || o.getItems().isEmpty()) {
            return null;
        }
        if (o.getCustomerEmail() == null) {
            return null;
        }

        // calculate subtotal
        BigDecimal tmp = BigDecimal.ZERO;
        for (Item i : o.getItems()) {
            tmp = tmp.add(i.getPrice().multiply(BigDecimal.valueOf(i.getQty())));
        }

        // calculate discount
        BigDecimal d;
        if (o.getCustomerType().equals("VIP")) {
            d = tmp.multiply(new BigDecimal("0.1"));
        } else if (o.getCustomerType().equals("EMPLOYEE")) {
            d = tmp.multiply(new BigDecimal("0.2"));
        } else {
            d = BigDecimal.ZERO;
        }
        d = d.setScale(2, RoundingMode.HALF_UP);

        // shipping
        BigDecimal s = o.getShippingCost();

        // total
        BigDecimal total = tmp.subtract(d).add(s);

        // pay
        PaymentMethod pm;
        if (o.getPaymentType().equals("CREDIT_CARD")) {
            pm = new CreditCardPayment();
        } else if (o.getPaymentType().equals("PAYPAL")) {
            pm = new PayPalPayment();
        } else if (o.getPaymentType().equals("GIFT_CARD")) {
            pm = new GiftCardPayment(o.getGiftCardBalance());
        } else {
            return null;
        }
        boolean ok = pm.pay(total);
        if (!ok) {
            return null;
        }

        // update order
        o.setSubtotal(tmp);
        o.setDiscount(d);
        o.setShipping(s);
        o.setTotal(total);
        o.setStatus("PAID");

        // save
        repo.save(o);

        // send notifications
        if (o.getCustomerEmail() != null) {
            NotificationChannel n = new SmtpEmailSender();
            n.sendEmail(o.getCustomerEmail(), "Order " + o.getId() + " confirmed", "Total: " + total);
        }
        if (o.getCustomerPhone() != null) {
            NotificationChannel n = new SmsNotifier();
            n.sendSms(o.getCustomerPhone(), "Order " + o.getId() + " confirmed. Total: " + total);
        }

        // print receipt
        System.out.println("===== RECEIPT " + o.getId() + " =====");
        for (Item i : o.getItems()) {
            System.out.println(i.getName() + " x" + i.getQty() + " @ " + i.getPrice() + " = "
                    + i.getPrice().multiply(BigDecimal.valueOf(i.getQty())));
        }
        System.out.println("Subtotal: " + tmp);
        System.out.println("Discount: -" + d);
        System.out.println("Shipping: " + s);
        System.out.println("TOTAL: " + total);
        System.out.println("=========================");

        return o;
    }

    // cancel the order and give the money back
    public void cancel(String id) {
        Order o = repo.find(id);
        if (o == null) {
            return;
        }

        PaymentMethod pm;
        if (o.getPaymentType().equals("CREDIT_CARD")) {
            pm = new CreditCardPayment();
        } else if (o.getPaymentType().equals("PAYPAL")) {
            pm = new PayPalPayment();
        } else if (o.getPaymentType().equals("GIFT_CARD")) {
            pm = new GiftCardPayment(o.getGiftCardBalance());
        } else {
            return;
        }

        // gift cards blow up on refund, so handle them here
        if (pm instanceof GiftCardPayment) {
            System.out.println("[GiftCard] refunded " + o.getTotal() + " as store credit");
        } else {
            pm.refund(o.getTotal());
        }

        o.setStatus("CANCELLED");
        repo.save(o);
    }
}
