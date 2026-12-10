package com.example.checkout;

import com.example.checkout.notify.SmsNotifier;
import com.example.checkout.notify.SmtpEmailSender;
import com.example.checkout.payment.CreditCardPayment;
import com.example.checkout.payment.GiftCardPayment;
import com.example.checkout.payment.PayPalPayment;
import com.example.checkout.payment.PaymentMethod;
import com.example.checkout.persistence.MySqlOrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class OrderService {
    private static final BigDecimal VIP_DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal EMPLOYEE_DISCOUNT_RATE = new BigDecimal("0.20");
    private static final String RECEIPT_FOOTER = "=========================";

    private final MySqlOrderRepository repository = new MySqlOrderRepository();

    public Order checkout(Order order) {
        validate(order);

        BigDecimal subtotal = calculateSubtotal(order);
        BigDecimal discount = calculateDiscount(order.getCustomerType(), subtotal);
        BigDecimal shipping = order.getShippingCost();
        BigDecimal total = subtotal.subtract(discount).add(shipping);

        charge(order, total);
        order.markPaid(subtotal, discount, shipping, total);
        repository.save(order);
        sendConfirmations(order);
        printReceipt(order);
        return order;
    }

    public void cancel(String orderId) {
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new CheckoutException("Order " + orderId + " not found"));

        PaymentMethod payment = createPaymentMethod(order);
        // Still an LSP smell: GiftCardPayment.refund throws, so we have to special-case it (fixed in step 4).
        if (payment instanceof GiftCardPayment) {
            System.out.println("[GiftCard] refunded " + order.getTotal() + " as store credit");
        } else {
            payment.refund(order.getTotal());
        }

        order.markCancelled();
        repository.save(order);
    }

    private static void validate(Order order) {
        if (order.getItems().isEmpty()) {
            throw new CheckoutException("Order " + order.getId() + " has no items");
        }
        if (order.getCustomerEmail() == null) {
            throw new CheckoutException("Order " + order.getId() + " has no customer email");
        }
    }

    private static BigDecimal calculateSubtotal(Order order) {
        return order.getItems().stream()
                .map(Item::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal calculateDiscount(CustomerType customerType, BigDecimal subtotal) {
        BigDecimal rate = switch (customerType) {
            case REGULAR -> BigDecimal.ZERO;
            case VIP -> VIP_DISCOUNT_RATE;
            case EMPLOYEE -> EMPLOYEE_DISCOUNT_RATE;
        };
        return subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private static void charge(Order order, BigDecimal amount) {
        boolean approved = createPaymentMethod(order).pay(amount);
        if (!approved) {
            throw new CheckoutException("Payment declined for order " + order.getId());
        }
    }

    private static PaymentMethod createPaymentMethod(Order order) {
        return switch (order.getPaymentType()) {
            case CREDIT_CARD -> new CreditCardPayment();
            case PAYPAL -> new PayPalPayment();
            case GIFT_CARD -> new GiftCardPayment(order.getGiftCardBalance());
        };
    }

    private static void sendConfirmations(Order order) {
        String confirmation = "Order " + order.getId() + " confirmed";
        new SmtpEmailSender().sendEmail(order.getCustomerEmail(), confirmation, "Total: " + order.getTotal());
        if (order.getCustomerPhone() != null) {
            new SmsNotifier().sendSms(order.getCustomerPhone(), confirmation + ". Total: " + order.getTotal());
        }
    }

    private static void printReceipt(Order order) {
        System.out.println("===== RECEIPT " + order.getId() + " =====");
        for (Item item : order.getItems()) {
            System.out.println(item.getName() + " x" + item.getQuantity() + " @ " + item.getPrice()
                    + " = " + item.lineTotal());
        }
        System.out.println("Subtotal: " + order.getSubtotal());
        System.out.println("Discount: -" + order.getDiscount());
        System.out.println("Shipping: " + order.getShipping());
        System.out.println("TOTAL: " + order.getTotal());
        System.out.println(RECEIPT_FOOTER);
    }
}
