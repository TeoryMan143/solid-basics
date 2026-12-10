# Checkout kata: clean code & SOLID by refactoring

A small order-checkout program that **works but is written badly on purpose**.
Over several sessions we refactor it step by step to a clean design without ever
changing what it does.

## Setup

```bash
sdk env install      # once: installs the Java and Gradle versions pinned in .sdkmanrc
sdk env              # each new shell (or set sdkman_auto_env=true in ~/.sdkman/etc/config)
./gradlew test       # the safety net: must be green before and after every change
./gradlew -q run     # prints the receipts for 5 sample orders
```

## The rules of the game

1. **Behaviour never changes.** `CheckoutCharacterizationTest.mainOutputMatchesGoldenMaster`
   compares the program output with `src/test/resources/golden-master.txt`. Never edit that file.
2. **Small steps, tests green after each one.** If they go red, undo instead of debugging.
3. The other tests may change only when the public API changes (e.g. a method is renamed).
   Build `OrderService` in tests only through `TestFixtures`.

## Roadmap

| Step | Topic | Question to answer |
|------|-------|--------------------|
| 1 | Clean code | Can you read `OrderService` out loud and understand it? |
| 2 | **S**ingle responsibility | How many reasons does `OrderService` have to change? |
| 3 | **O**pen/closed | What do you have to edit to add a "STUDENT" discount or Apple Pay? |
| 4 | **L**iskov substitution + composition over inheritance | Why does `cancel` need `instanceof`? How do you add "international + gift wrap"? |
| 5 | **I**nterface segregation | Why does `SmsNotifier` have a `sendEmail` method? |
| 6 | **D**ependency inversion | Can you test `OrderService` without the database and the payment providers? |
| 7 | Transfer | The same design in TypeScript (`ts-mirror/`) |

Each step has a reference solution, kept as a git tag on the `solution` branch:

```bash
git tag -l 'step-*'               # list the steps
git diff step-2-srp step-3-ocp    # what changed in one step
git switch --detach step-3-ocp    # look at a solution (git switch main to go back)
```
