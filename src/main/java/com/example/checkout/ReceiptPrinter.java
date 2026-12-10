package com.example.checkout;

/** Reason to change: the receipt layout (legal / design). */
public class ReceiptPrinter {
    private static final String FOOTER = "=========================";

    public void print(Order order) {
        System.out.println("===== RECEIPT " + order.getId() + " =====");
        for (Item item : order.getItems()) {
            System.out.println(item.getName() + " x" + item.getQuantity() + " @ " + item.getPrice()
                    + " = " + item.lineTotal());
        }
        System.out.println("Subtotal: " + order.getSubtotal());
        System.out.println("Discount: -" + order.getDiscount());
        System.out.println("Shipping: " + order.getShipping());
        System.out.println("TOTAL: " + order.getTotal());
        System.out.println(FOOTER);
    }
}
