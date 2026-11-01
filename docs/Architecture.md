# Architecture

The application follows layered architecture:

1. **Presentation** — Swing windows (`LoginUI`, `RestaurantUI`, `OrderUI`, `OrdersUI`, `OperationsUI`).
2. **Application** — authentication, restaurant, order and lifecycle services; injectable clock boundary.
3. **Domain** — users, restaurants, menu items, orders, addresses, drivers, order types and payment status models.
4. **Persistence** — file-backed Java serialization repositories and append-only logs for assignment/payment events.

## Patterns
- **Strategy:** `DeliveryPricingStrategy` and `DriverSelectionStrategy` with interchangeable concrete strategies.
- **Observer-style event boundary:** `OrderObserver` and `NotificationService` keep notifications outside domain/business logic; `ConsoleNotificationService` is the demo adapter.
- **Dependency injection:** lifecycle and driver assignment services receive notification interfaces; scheduled-order validation receives `ClockService` for deterministic tests.
- **Repository:** persistence classes isolate file I/O from business services.
