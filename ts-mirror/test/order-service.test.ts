import assert from 'node:assert/strict';
import { beforeEach, test } from 'node:test';
import { CheckoutError, Order, type Cents, type OrderRepository } from '../src/domain.ts';
import { OrderService } from '../src/order-service.ts';
import { PaymentProcessor, type PaymentMethod } from '../src/payment.ts';
import { PriceCalculator } from '../src/pricing.ts';
import { standardShipping } from '../src/shipping.ts';

// Fakes are plain objects: structural typing means no mocking library and no `implements`.
let saved: Map<string, Order>;
let announced: Order[];
let approves: boolean;
let refunds: Cents[];
let service: OrderService;

beforeEach(() => {
  saved = new Map();
  announced = [];
  approves = true;
  refunds = [];
  const repository: OrderRepository = {
    save: (order) => void saved.set(order.id, order),
    findById: (id) => saved.get(id),
  };
  const payment: PaymentMethod = { pay: () => approves, refund: (amount) => void refunds.push(amount) };
  service = new OrderService(
    new PriceCalculator({}),
    new PaymentProcessor({ CREDIT_CARD: () => payment, PAYPAL: () => payment, GIFT_CARD: () => payment }),
    repository,
    [(order) => announced.push(order)],
  );
});

function orderOf(priceCents: Cents): Order {
  const order = new Order('T-1', standardShipping);
  order.customerEmail = 'test@example.com';
  order.items.push({ name: 'Thing', priceCents, quantity: 1 });
  return order;
}

test('paid order is saved and announced', () => {
  const order = service.checkout(orderOf(1000));

  assert.equal(order.status, 'PAID');
  assert.equal(saved.get('T-1'), order);
  assert.deepEqual(announced, [order]);
});

test('declined order is neither saved nor announced', () => {
  approves = false;

  assert.throws(() => service.checkout(orderOf(1000)), CheckoutError);

  assert.equal(saved.size, 0);
  assert.equal(announced.length, 0);
});

test('cancelling refunds the total', () => {
  service.checkout(orderOf(1000));

  service.cancel('T-1');

  assert.deepEqual(refunds, [1599]);
  assert.equal(saved.get('T-1')?.status, 'CANCELLED');
});
