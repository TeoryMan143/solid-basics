# TypeScript mirror

The step-6 design ported to TypeScript. It prints **exactly** the same output as the Java
program (`test/golden-master.test.ts` checks it against the Java golden master).

```bash
npm install
npm start           # node runs .ts directly (Node ≥ 23.6 strips the types)
npm test
npm run typecheck   # Node doesn't check types, tsc does
```

The goal of this step is to see that **the principles carry over and the syntax doesn't
matter**. Open each pair side by side.

| Idea | Java | TypeScript | What changed |
|------|------|------------|--------------|
| Money | `BigDecimal` | `Cents = number` (integers) | No decimal type in JS. Integer cents avoid `0.1 + 0.2 !== 0.3` |
| Closed set of values | `enum CustomerType` | `type CustomerType = 'REGULAR' \| 'VIP' \| …` | Union of literals, so nothing exists at runtime |
| SRP | `PriceCalculator`, `PaymentProcessor`, … | Same classes, `pricing.ts`, `payment.ts`, … | Nothing. Responsibilities are language-independent |
| OCP / Strategy | `DiscountPolicy` interface + `PercentageDiscount` record | `type DiscountPolicy = (subtotal) => Cents` | A one-method interface is just a **function** |
| Factory | `PaymentMethodFactory` with a `Map` + "unsupported" check | `Record<PaymentType, (order) => PaymentMethod>` | The compiler forces one entry per payment type, so there is no runtime check |
| LSP | `PaymentMethod` interface + contract test | `PaymentMethod` interface | Nothing. The contract is about behaviour, not types |
| Composition / Decorator | `record InternationalSurcharge(ShippingFee base)` | `internationalSurcharge(base)` returns `{ cost }` | Structural typing: any object with `cost()` is a `ShippingFee` |
| ISP | `EmailSender`, `SmsSender` | Same small interfaces | Nothing |
| Observer | `OrderPlacedListener` interface | `type OrderPlacedListener = (order) => void` | Function again |
| DIP / composition root | `CheckoutApp.createOrderService()` | `createOrderService()` in `main.ts` | Nothing. Same constructor injection |
| Test fakes | `InMemoryOrderRepository`, `FakePayment` classes | Object literals in the test | Structural typing makes fakes trivial: no mocking library needed |

Things to notice:
- **Same shape, less ceremony.** Every Java interface with one method became a function type.
  That isn't a different design. It is the same Strategy/Observer with less syntax.
- **Structural vs nominal typing.** Java needs `implements ShippingFee`. TS accepts anything
  with the right shape. Go works the same way, and Python's `Protocol` does too.
- **Erasable-only TypeScript.** Node runs `.ts` files by deleting the types, so code that
  makes TS *generate* JavaScript isn't allowed: no `enum`, no `constructor(private x)`. That is
  why fields are assigned by hand.

Closing exercise: add a `STUDENT` customer type with 15% off, in both languages.
Count the files you had to touch in each one.
