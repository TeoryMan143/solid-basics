package com.example.checkout.pricing;

import java.math.BigDecimal;

public record PriceBreakdown(BigDecimal subtotal, BigDecimal discount, BigDecimal shipping, BigDecimal total) {}
