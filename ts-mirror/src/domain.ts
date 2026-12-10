// Money as integer cents: JS has no BigDecimal, and 0.1 + 0.2 !== 0.3.
export type Cents = number;

export function formatMoney(cents: Cents): string {
  return (cents / 100).toFixed(2);
}

// Union types instead of enums: same safety, no runtime object.
export type CustomerType = 'REGULAR' | 'VIP' | 'EMPLOYEE';
export type PaymentType = 'CREDIT_CARD' | 'PAYPAL' | 'GIFT_CARD';
export type OrderStatus = 'NEW' | 'PAID' | 'CANCELLED';

// Not everything needs a class: plain data + a function.
export interface Item {
  name: string;
  priceCents: Cents;
  quantity: number;
}

export function lineTotal(item: Item): Cents {
  return item.priceCents * item.quantity;
}

export interface ShippingFee {
  cost(): Cents;
}

export interface PriceBreakdown {
  subtotal: Cents;
  discount: Cents;
  shipping: Cents;
  total: Cents;
}

export class Order {
  readonly id: string;
  readonly shippingFee: ShippingFee;
  readonly items: Item[] = [];
  customerEmail?: string;
  customerPhone?: string;
  customerType: CustomerType = 'REGULAR';
  paymentType: PaymentType = 'CREDIT_CARD';
  giftCardBalance: Cents = 0;
  price: PriceBreakdown = { subtotal: 0, discount: 0, shipping: 0, total: 0 };
  status: OrderStatus = 'NEW';

  constructor(id: string, shippingFee: ShippingFee) {
    this.id = id;
    this.shippingFee = shippingFee;
  }

  markPaid(price: PriceBreakdown): void {
    this.price = price;
    this.status = 'PAID';
  }

  markCancelled(): void {
    this.status = 'CANCELLED';
  }
}

export class CheckoutError extends Error {}

// Ports owned by the high-level code (DIP), same as in Java.
export interface OrderRepository {
  save(order: Order): void;
  findById(id: string): Order | undefined;
}

// Observer: a one-method interface is just a function type.
export type OrderPlacedListener = (order: Order) => void;
