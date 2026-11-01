# Smart Food Delivery Management System

**Java 17 + Maven + Swing Arabic RTL UI + JUnit 5 + Mockito + JaCoCo + GitHub Actions + SonarCloud-ready**

This Eclipse-importable project continues the provided Sprint 1–2 orange theme and adds Sprint 3–5 service/domain workflows. It includes bundled food photos and runs locally without a database server or network connection.

## Features by sprint

### Sprint 1 — Authentication and catalogue
- Customer/manager login with success/error handling.
- Open restaurants only, available menu items only, prices and restaurant minimum order values.
- Orange/cream Arabic RTL Swing UI and bundled food photos.

### Sprint 2 — Orders and policies
- Create orders, calculate food subtotal, view order history and cancel pending orders.
- Reject empty orders, unavailable/foreign menu items, invalid quantities, invalid addresses, out-of-zone addresses and below-minimum totals.
- File-backed users, restaurant/menu catalogue and order records.

### Sprint 3 — Driver assignment and notifications
- Available-driver filtering; nearest and fastest strategies.
- Driver type capabilities for bicycle, motorcycle, car and electric vehicle.
- Observer-style `NotificationService` boundary and console notification adapter.
- Dashboard persists driver status in `data/drivers.dat` and assignment events in `data/assignments.log`.

### Sprint 4 — Lifecycle, pricing and payment
- Lifecycle transitions: Pending → Confirmed → Preparing → Ready → Out for Delivery → Delivered; pending orders may be cancelled. Invalid transitions and edits after terminal states are rejected by `OrderLifecycleService`.
- Normal, peak-hour, express and promotional pricing strategies.
- Cash payment validation; payment events and final amounts are appended to `data/payments.log`.

### Sprint 5 — Types and polymorphic rules
- `OrderType`: STANDARD, EXPRESS, SCHEDULED; scheduled orders must have a future delivery time.
- `DriverType`: BICYCLE, MOTORCYCLE, CAR, ELECTRIC_VEHICLE, each with eligibility constraints.

## Import and run in Eclipse
1. Extract the ZIP to a folder.
2. Choose **File → Import → Maven → Existing Maven Projects**.
3. Select the folder containing this `pom.xml` and finish.
4. Ensure Eclipse uses a JDK 17 (Project → Properties → Java Build Path / Java Compiler).
5. Open `src/main/java/com/smartfood/SmartFoodDeliveryApp.java` and choose **Run As → Java Application**.
6. Demo accounts: `customer / 1234` and `manager / 1234`.
7. From the restaurant catalogue, open **العمليات الذكية** for status transitions, driver assignment, pricing and cash-payment demo.

## Tests and coverage
Run from a terminal in the project folder:

```bash
mvn clean verify
```

JUnit XML reports are created under `target/surefire-reports/`; JaCoCo HTML coverage is at `target/site/jacoco/index.html`. Tests cover authentication/order validation from the original project plus lifecycle, pricing strategies, driver selection/type limits, scheduled-order clock injection and cash payment.


## Customer in-app notifications

- Customer accounts have a **🔔 الإشعارات** button on the restaurant catalogue screen. The badge shows unread notifications; the inbox refreshes while open and supports marking all notifications as read.
- Customer-specific order events (order placed/cancelled, driver assigned, order status changes, out for delivery, delivered) are stored for the order owner.
- Manager announcements are broadcast to customer accounts when restaurant opening state, menu prices/availability, delivery pricing, driver roster/status, or EV battery details are changed.
- Notifications persist in `data/customer-notifications.tsv`; `data/notifications.log` remains the technical audit log. In this course demo they are in-app/local notifications, not SMS or external mobile push messages.

## GitHub Actions and SonarCloud
The workflow `.github/workflows/ci.yml` runs `mvn clean verify` for pushes and pull requests. To enable SonarCloud, add repository secrets `SONAR_TOKEN` and `SONAR_ORGANIZATION`. Update the `sonar.projectKey` in the workflow to the project key configured in your SonarCloud organization.

## Architecture and patterns
- Presentation: `com.smartfood.presentation`
- Application/service: `com.smartfood.application`, `com.smartfood.delivery`
- Domain: `com.smartfood.domain`
- Persistence: `com.smartfood.persistence`
- Strategy: `com.smartfood.strategy` (pricing and driver selection)
- Observer-style notification boundary: `com.smartfood.notification`
- Payment abstraction: `com.smartfood.payment`

The full UML class diagram is in `docs/UML-Class-Diagram.md`; detailed sprint notes are in `docs/Sprints-3-5.md` and architecture notes are in `docs/Architecture.md`.

## Data files
- `data/users.dat`, `data/restaurants.dat`, `data/orders.dat`: Java-serialized application data.
- `data/drivers.dat`: Java-serialized demo drivers and availability.
- `data/assignments.log`: append-only driver assignment records.
- `data/payments.log`: append-only cash-payment records.

Back up `.dat` files before deleting or modifying them. This is an academic demonstration: demo passwords are plain-text and payment/notification adapters are not production integrations.

## Build environment note
The project targets Java 17 (which satisfies Java 8+). The current execution environment used to prepare this ZIP did not have Maven installed, so Maven/JUnit execution could not be run here. All production Java sources were compiled successfully with `javac` on OpenJDK 21; please run `mvn clean verify` in Eclipse or on a machine with Maven to execute the complete test suite.

## Important compatibility fix (serialized menu data)

`MenuItem` declares the historical `serialVersionUID` used by the supplied `data/restaurants.dat`, preventing the `InvalidClassException` seen when signing in. Keep the `data` directory with this project. If you copy data from another older project version, back it up first.

## Manager restaurant and menu management

- Managers can toggle a restaurant between open and closed; customer browsing only lists open restaurants.
- Managers can update menu-item availability and prices; customer menus show available items only and use the saved prices.
- Changes are persisted through the repository under the project's `data` directory.

## Run in Eclipse

Import the folder that directly contains `pom.xml` via **File → Import → Maven → Existing Maven Projects**. Set the project JRE to JDK 17. Run `src/main/java/com/smartfood/SmartFoodDeliveryApp.java` (or the existing main class shown in the project). To run tests, execute `mvn clean verify` from that folder.

## Sprint 3 — Driver assignment, Strategy, Observer and manager UI

- Sign in as `manager / 1234`; only the manager sees **لوحة المدير والعمليات**.
- Open **إدارة السائقين وحالاتهم** to view the driver roster and add drivers. New drivers start as `AVAILABLE`.
- Select an order, enter delivery distance, choose `Nearest Driver` or `Fastest Driver`, then press **تعيين سائق للطلب**. The strategy filters to `AVAILABLE` drivers that can serve the route; successful assignment immediately marks the driver `BUSY`, persists the driver status and order-to-driver assignment, and notifies the customer and driver. A duplicate assignment or no eligible driver is rejected.
- Move the order through the valid lifecycle: `PENDING → CONFIRMED → PREPARING → READY → OUT_FOR_DELIVERY → DELIVERED`. The Observer-based lifecycle service notifies on status changes and sends specific customer notifications when the order goes out for delivery and arrives. On `DELIVERED`, the assigned driver is released back to `AVAILABLE`.
- Persistent data: `data/drivers.dat` (driver records/status), `data/driver-assignments.properties` (active assignments), `data/assignments.log` (assignment history), and `data/notifications.log` (notification audit). Notifications are a local demo adapter written to console and log file; no external SMS/push provider is configured.
- `DriverAssignmentServiceTest` uses Mockito mocks for notifications; `OrderLifecycleServiceTest` verifies lifecycle and customer notification behavior.

## Build and verification

Use JDK 17 or newer and run `mvn clean verify` from the folder containing `pom.xml`. Maven is not bundled in this archive. The source files were checked with `javac`; Maven/JUnit execution depends on Maven and dependency access in your environment.


## Sprint 5: Order and Driver Types (US5.1-US5.4)
- Customer selects Standard, Express, or Scheduled at checkout. Scheduled orders require a future date/time (`yyyy-MM-dd HH:mm`).
- Delivery fee = manager-configured base fee + per-kilometre fee + type surcharge. Defaults are stored in `data/delivery-pricing.properties`; manager can edit them from the operations dashboard.
- Manager adds drivers with Bicycle, Motorcycle, Car, or Electric Vehicle type, estimated distance/time, maximum delivery distance, capacity, and (for EV) battery %.
- Automatic eligibility checks include distance limits, item capacity, and EV range estimate (2 battery percentage points/km plus 10% reserve). Nearest/Fastest strategies only consider available eligible drivers.
- Driver manager screen supports manual status controls and EV battery updates. Do not manually mark a driver AVAILABLE while an active order is assigned to them.


## إضافات تجربة العميل
- شاشة تتبع الطلب تعرض الحالة الحالية وسجل تغيّر الحالة مع الوقت.
- يمكن للعميل تأكيد استلام الطلب عندما تصبح الحالة «في الطريق»، وعند التأكيد يتم إنهاء الطلب وإتاحة السائق مجدداً إذا كان مربوطاً بالطلب.
- يمكن تقييم المطعم من 1 إلى 5 نجوم وكتابة تعليق بعد تأكيد استلام الطلب؛ يمنع النظام تكرار تقييم نفس الطلب.
- تظهر متوسطات التقييمات وعددها على بطاقات المطاعم، ويمكن فتح قائمة التقييمات.
- التتبع الحالي مبني على مراحل الطلب المسجلة، وليس على إحداثيات GPS حقيقية.
- بيانات التقييمات تحفظ في `data/restaurant-reviews.tsv` وسجل حالات الطلب يحفظ ضمن بيانات الطلبات.
