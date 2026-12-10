import {
  CheckoutError,
  Order,
  type CustomerType,
  type PaymentType,
  type ShippingFee,
} from './domain.ts';
import { emailConfirmation, receiptPrinter, smsConfirmation, smsNotifier, smtpEmailSender } from './notify.ts';
import { OrderService } from './order-service.ts';
import { PaymentProcessor, standardPaymentMethods } from './payment.ts';
import { MySqlOrderRepository } from './persistence.ts';
import { PriceCalculator, standardDiscountPolicies } from './pricing.ts';
import { expressShipping, internationalSurcharge, standardShipping } from './shipping.ts';

/** Composition root, same as CheckoutApp.createOrderService() in Java. */
export function createOrderService(): OrderService {
  return new OrderService(
    new PriceCalculator(standardDiscountPolicies),
    new PaymentProcessor(standardPaymentMethods),
    new MySqlOrderRepository(),
    [emailConfirmation(smtpEmailSender), smsConfirmation(smsNotifier), receiptPrinter],
  );
}

function order(
  id: string,
  shipping: ShippingFee,
  email: string,
  customerType: CustomerType,
  paymentType: PaymentType,
): Order {
  const result = new Order(id, shipping);
  result.customerEmail = email;
  result.customerType = customerType;
  result.paymentType = paymentType;
  return result;
}

function sampleOrders(): Order[] {
  const keyboardAndMice = order('ORD-1', standardShipping, 'ana@example.com', 'REGULAR', 'CREDIT_CARD');
  keyboardAndMice.items.push({ name: 'Keyboard', priceCents: 4999, quantity: 1 });
  keyboardAndMice.items.push({ name: 'Mouse', priceCents: 1999, quantity: 2 });

  const monitor = order('ORD-2', internationalSurcharge(expressShipping), 'bob@example.com', 'VIP', 'PAYPAL');
  monitor.customerPhone = '+34 600 000 000';
  monitor.items.push({ name: 'Monitor', priceCents: 19999, quantity: 1 });

  const books = order('ORD-3', internationalSurcharge(standardShipping), 'carla@example.com', 'EMPLOYEE', 'GIFT_CARD');
  books.giftCardBalance = 10000;
  books.items.push({ name: 'Book', priceCents: 3000, quantity: 2 });

  const pens = order('ORD-4', expressShipping, 'dan@example.com', 'REGULAR', 'GIFT_CARD');
  pens.giftCardBalance = 1000;
  pens.items.push({ name: 'Pen', priceCents: 250, quantity: 10 });

  const empty = order('ORD-5', standardShipping, 'eve@example.com', 'REGULAR', 'CREDIT_CARD');

  return [keyboardAndMice, monitor, books, pens, empty];
}

function main(): void {
  const service = createOrderService();
  for (const o of sampleOrders()) {
    try {
      service.checkout(o);
    } catch (e) {
      if (!(e instanceof CheckoutError)) throw e;
      console.log(`Checkout failed for ${o.id}`);
    }
    console.log();
  }
  service.cancel('ORD-1');
  service.cancel('ORD-3');
}

if (import.meta.main) main();
