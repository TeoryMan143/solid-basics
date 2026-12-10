package com.example.checkout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Order class
public class Order {
    private String id;
    private String customerEmail;
    private String customerPhone;
    private String customerType;     // "REGULAR", "VIP" or "EMPLOYEE"
    private String paymentType;      // "CREDIT_CARD", "PAYPAL" or "GIFT_CARD"
    private BigDecimal giftCardBalance; // only used when paymentType is GIFT_CARD
    private List<Item> items = new ArrayList<>();
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal shipping;
    private BigDecimal total;
    private String status = "NEW";

    public Order(String id) {
        this.id = id;
    }

    // returns the shipping cost
    public BigDecimal getShippingCost() {
        return new BigDecimal("5.99");
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    public BigDecimal getGiftCardBalance() { return giftCardBalance; }
    public void setGiftCardBalance(BigDecimal giftCardBalance) { this.giftCardBalance = giftCardBalance; }
    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public BigDecimal getShipping() { return shipping; }
    public void setShipping(BigDecimal shipping) { this.shipping = shipping; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
