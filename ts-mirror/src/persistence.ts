import { formatMoney, type Order, type OrderRepository } from './domain.ts';

/** Pretends to talk to MySQL: prints the SQL and keeps rows in memory. */
export class MySqlOrderRepository implements OrderRepository {
  private readonly table = new Map<string, Order>();

  save(order: Order): void {
    if (this.table.has(order.id)) {
      console.log(`[DB] UPDATE orders SET status = '${order.status}' WHERE id = '${order.id}'`);
    } else {
      console.log(
        `[DB] INSERT INTO orders (id, status, total) VALUES ('${order.id}', '${order.status}', ${formatMoney(order.price.total)})`,
      );
    }
    this.table.set(order.id, order);
  }

  findById(id: string): Order | undefined {
    return this.table.get(id);
  }
}
