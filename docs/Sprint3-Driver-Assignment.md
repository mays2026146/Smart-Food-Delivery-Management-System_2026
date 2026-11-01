# Sprint 3 — Driver assignment and notifications

## US3.1 — Assign an available driver
`DriverAssignmentService` delegates selection to a strategy, rejects missing/ineligible drivers, sets the chosen driver's status to `BUSY`, and emits customer/driver notifications. `DriverRepository` persists availability. The manager starts assignment from the manager dashboard.

## US3.2 — Strategy Pattern
`DriverSelectionStrategy` is the strategy interface. `NearestDriverStrategy` minimizes distance from restaurant; `FastestDriverStrategy` minimizes estimated delivery minutes. Both select only drivers whose status is `AVAILABLE` and whose vehicle can serve the distance/order size. No match results in an error shown in the dashboard.

## US3.3/US3.4 — Observer Pattern and notifications
`OrderLifecycleService` publishes state changes to registered `OrderObserver`s. `NotificationOrderObserver` adapts events to `NotificationService`; the console adapter writes to console and `data/notifications.log`. Mockito is used in tests to verify calls without sending real notifications.

## Availability lifecycle
Drivers start `AVAILABLE`; assignment changes them to `BUSY`; completion (`DELIVERED`) releases the assigned driver to `AVAILABLE`. Active order-driver links are saved in `data/driver-assignments.properties`, and history is appended to `data/assignments.log`.
