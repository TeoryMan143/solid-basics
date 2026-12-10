import { CheckoutError, formatMoney, type Cents, type Order, type PaymentType } from './domain.ts';

export interface PaymentMethod {
  /** @returns true if the provider approved the charge */
  pay(amount: Cents): boolean;
  /** Returns the amount to the customer (Liskov: every implementation honours this). */
  refund(amount: Cents): void;
}

export class CreditCardPayment implements PaymentMethod {
  pay(amount: Cents): boolean {
    console.log(`[CreditCard] charged ${formatMoney(amount)}`);
    return true;
  }

  refund(amount: Cents): void {
    console.log(`[CreditCard] refunded ${formatMoney(amount)}`);
  }
}

export class PayPalPayment implements PaymentMethod {
  pay(amount: Cents): boolean {
    console.log(`[PayPal] charged ${formatMoney(amount)}`);
    return true;
  }

  refund(amount: Cents): void {
    console.log(`[PayPal] refunded ${formatMoney(amount)}`);
  }
}

export class GiftCardPayment implements PaymentMethod {
  private balance: Cents;

  constructor(balance: Cents) {
    this.balance = balance;
  }

  pay(amount: Cents): boolean {
    if (this.balance < amount) {
      console.log(`[GiftCard] declined: balance ${formatMoney(this.balance)} < ${formatMoney(amount)}`);
      return false;
    }
    this.balance -= amount;
    console.log(`[GiftCard] charged ${formatMoney(amount)}`);
    return true;
  }

  refund(amount: Cents): void {
    this.balance += amount;
    console.log(`[GiftCard] refunded ${formatMoney(amount)} as store credit`);
  }
}

// Factory as a Record: the compiler forces one entry per PaymentType, so no "unsupported" branch.
export type PaymentMethodFactory = Record<PaymentType, (order: Order) => PaymentMethod>;

export const standardPaymentMethods: PaymentMethodFactory = {
  CREDIT_CARD: () => new CreditCardPayment(),
  PAYPAL: () => new PayPalPayment(),
  GIFT_CARD: (order) => new GiftCardPayment(order.giftCardBalance),
};

export class PaymentProcessor {
  private readonly paymentMethods: PaymentMethodFactory;

  constructor(paymentMethods: PaymentMethodFactory) {
    this.paymentMethods = paymentMethods;
  }

  charge(order: Order, amount: Cents): void {
    if (!this.paymentMethods[order.paymentType](order).pay(amount)) {
      throw new CheckoutError(`Payment declined for order ${order.id}`);
    }
  }

  refund(order: Order): void {
    this.paymentMethods[order.paymentType](order).refund(order.price.total);
  }
}
