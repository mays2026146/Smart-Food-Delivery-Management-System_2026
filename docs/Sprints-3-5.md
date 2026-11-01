# Sprint 3–5 Implementation Notes

## Sprint 3 — Assignment and notifications
- `DriverAssignmentService` filters to available drivers and applies the injected `DriverSelectionStrategy`.
- `NearestDriverStrategy` chooses the shortest restaurant distance; `FastestDriverStrategy` chooses the shortest ETA.
- Driver capability rules are centralized in `Driver.canDeliver`: bicycles up to 5 km, motorcycles up to 20 km, electric vehicles up to 35 km, and cars reject orders with more than 20 line items.
- `NotificationService` is the Observer-style notification boundary. `ConsoleNotificationService` is the local demo adapter; tests mock the interface.

## Sprint 4 — Lifecycle, delivery pricing and payment
- `OrderLifecycleService` validates Pending → Confirmed → Preparing → Ready → Out for Delivery → Delivered. Pending may also transition to Cancelled. Terminal statuses cannot be changed through this service.
- Pricing strategies: normal (5 ILS + 1.5 ILS/km), peak-hour (normal × 1.35), express (normal + 8 ILS), promotional (normal × 0.80).
- `CashPaymentService` validates positive amount and order ID and records the payment as PAID. The demo Operations UI appends payments to `data/payments.log`.

## Sprint 5 — Polymorphism and type rules
- `OrderType` supports STANDARD, EXPRESS, and SCHEDULED. `OrderTypeRules.validate` requires a future timestamp for scheduled orders.
- `DriverType` supports BICYCLE, MOTORCYCLE, CAR and ELECTRIC_VEHICLE with capability-specific distance/order-size checks.

## Persistence / demo notes
The original users, restaurants, menu and orders continue to persist in `data/*.dat` serialization files. The operations dashboard seeds demonstration drivers in memory each launch; payment entries are appended to `data/payments.log`. This is a course demo, not a production payment or dispatch integration.

Driver availability is persisted in `data/drivers.dat` after assignment. Payment history is persisted by appending to `data/payments.log`.


## Customer notification inbox
- `CustomerNotificationsUI` is opened from the customer's **🔔 الإشعارات** button and displays unread/read messages, timestamps, titles, details and order numbers.
- `InAppNotificationService` persists customer-targeted entries in `data/customer-notifications.tsv`; notifications remain available after restarting the app. The inbox and unread badge poll the file so updates made in another app session appear automatically.
- Order lifecycle, cancellation and driver assignment events are linked to the order's customer. Manager changes to restaurants, menu prices/availability, delivery pricing and driver fleet settings generate customer announcements.
- `InAppNotificationServiceTest` checks persistence, read state, and per-customer visibility.
