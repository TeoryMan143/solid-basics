import { CheckoutError, type Order, type OrderPlacedListener, type OrderRepository } from './domain.ts';
import type { PaymentProcessor } from './payment.ts';
import type { PriceCalculator } from './pricing.ts';

export class OrderService {
  private readonly priceCalculator: PriceCalculator;
  private readonly paymentProcessor: PaymentProcessor;
  private readonly repository: OrderRepository;
  private readonly listeners: OrderPlacedListener[];

  // No parameter properties (`constructor(private x)`): Node's type stripping only removes types, it doesn't generate code.
  constructor(
    priceCalculator: PriceCalculator,
    paymentProcessor: PaymentProcessor,
    repository: OrderRepository,
    listeners: OrderPlacedListener[],
  ) {
    this.priceCalculator = priceCalculator;
    this.paymentProcessor = paymentProcessor;
    this.repository = repository;
    this.listeners = listeners;
  }

  checkout(order: Order): Order {
    validate(order);
    const price = this.priceCalculator.calculate(order);
    this.paymentProcessor.charge(order, price.total);
    order.markPaid(price);
    this.repository.save(order);
    this.listeners.forEach((listener) => listener(order));
    return order;
  }

  cancel(orderId: string): void {
    const order = this.repository.findById(orderId);
    if (!order) throw new CheckoutError(`Order ${orderId} not found`);
    this.paymentProcessor.refund(order);
    order.markCancelled();
    this.repository.save(order);
  }
}

function validate(order: Order): void {
  if (order.items.length === 0) throw new CheckoutError(`Order ${order.id} has no items`);
  if (order.customerEmail === undefined) throw new CheckoutError(`Order ${order.id} has no customer email`);
}
