package com.example.checkout.shipping;

import java.math.BigDecimal;

/** Something an order HAS, instead of something an order IS. */
public interface ShippingFee {
    BigDecimal cost();
}
