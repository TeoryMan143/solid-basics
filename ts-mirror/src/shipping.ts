import type { ShippingFee } from './domain.ts';

// Structural typing: any object with cost() IS a ShippingFee, no `implements` needed.
export const standardShipping: ShippingFee = { cost: () => 599 };
export const expressShipping: ShippingFee = { cost: () => 1500 };

const CUSTOMS_FEE = 2500;

// Decorator as a function that wraps another ShippingFee.
export function internationalSurcharge(base: ShippingFee): ShippingFee {
  return { cost: () => base.cost() + CUSTOMS_FEE };
}
