package com.example.checkout;

import com.example.checkout.shipping.ShippingFee;
import com.example.checkout.shipping.StandardShipping;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String id;
    private final ShippingFee shippingFee;
    private final List<Item> items = new ArrayList<>();
    private String customerEmail;
    private String customerPhone;
    private CustomerType customerType;
    private PaymentType paymentType;
    private BigDecimal giftCardBalance;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal shipping;
    private BigDecimal total;
    private OrderStatus status = OrderStatus.NEW;

    public Order(String id) {
        this(id, new StandardShipping());
    }

    public Order(String id, ShippingFee shippingFee) {
        this.id = id;
        this.shippingFee = shippingFee;
    }

    public BigDecimal getShippingCost() {
        return shippingFee.cost();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void markPaid(BigDecimal subtotal, BigDecimal discount, BigDecimal shipping, BigDecimal total) {
        this.subtotal = subtotal;
        this.discount = discount;
        this.shipping = shipping;
        this.total = total;
        this.status = OrderStatus.PAID;
    }

    public void markCancelled() {
        this.status = OrderStatus.CANCELLED;
    }

    public String getId() { return id; }
    public List<Item> getItems() { return items; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public CustomerType getCustomerType() { return customerType; }
    public void setCustomerType(CustomerType customerType) { this.customerType = customerType; }
    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) { this.paymentType = paymentType; }
    public BigDecimal getGiftCardBalance() { return giftCardBalance; }
    public void setGiftCardBalance(BigDecimal giftCardBalance) { this.giftCardBalance = giftCardBalance; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getShipping() { return shipping; }
    public BigDecimal getTotal() { return total; }
    public OrderStatus getStatus() { return status; }
}
