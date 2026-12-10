import { lineTotal, type Cents, type CustomerType, type Order, type PriceBreakdown } from './domain.ts';

// Strategy as a function type: no interface + class needed for one method.
export type DiscountPolicy = (subtotal: Cents) => Cents;

export const noDiscount: DiscountPolicy = () => 0;

export function percentageDiscount(percent: number): DiscountPolicy {
  return (subtotal) => Math.round((subtotal * percent) / 100);
}

export const standardDiscountPolicies: Partial<Record<CustomerType, DiscountPolicy>> = {
  VIP: percentageDiscount(10),
  EMPLOYEE: percentageDiscount(20),
};

export class PriceCalculator {
  private readonly policies: Partial<Record<CustomerType, DiscountPolicy>>;

  constructor(policies: Partial<Record<CustomerType, DiscountPolicy>>) {
    this.policies = policies;
  }

  calculate(order: Order): PriceBreakdown {
    const subtotal = order.items.reduce((sum, item) => sum + lineTotal(item), 0);
    const discount = (this.policies[order.customerType] ?? noDiscount)(subtotal);
    const shipping = order.shippingFee.cost();
    return { subtotal, discount, shipping, total: subtotal - discount + shipping };
  }
}
