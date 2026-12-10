import { formatMoney, lineTotal, type OrderPlacedListener } from './domain.ts';

export interface EmailSender {
  sendEmail(to: string, subject: string, body: string): void;
}

export interface SmsSender {
  sendSms(phone: string, text: string): void;
}

export const smtpEmailSender: EmailSender = {
  sendEmail: (to, subject, body) => console.log(`[EMAIL] to ${to}: ${subject} | ${body}`),
};

export const smsNotifier: SmsSender = {
  sendSms: (phone, text) => console.log(`[SMS] to ${phone}: ${text}`),
};

export function emailConfirmation(sender: EmailSender): OrderPlacedListener {
  return (order) =>
    // customerEmail is guaranteed: OrderService validates it before announcing.
    sender.sendEmail(order.customerEmail!, `Order ${order.id} confirmed`, `Total: ${formatMoney(order.price.total)}`);
}

export function smsConfirmation(sender: SmsSender): OrderPlacedListener {
  return (order) => {
    if (order.customerPhone === undefined) return;
    sender.sendSms(order.customerPhone, `Order ${order.id} confirmed. Total: ${formatMoney(order.price.total)}`);
  };
}

export const receiptPrinter: OrderPlacedListener = (order) => {
  console.log(`===== RECEIPT ${order.id} =====`);
  for (const item of order.items) {
    console.log(`${item.name} x${item.quantity} @ ${formatMoney(item.priceCents)} = ${formatMoney(lineTotal(item))}`);
  }
  console.log(`Subtotal: ${formatMoney(order.price.subtotal)}`);
  console.log(`Discount: -${formatMoney(order.price.discount)}`);
  console.log(`Shipping: ${formatMoney(order.price.shipping)}`);
  console.log(`TOTAL: ${formatMoney(order.price.total)}`);
  console.log('=========================');
};
