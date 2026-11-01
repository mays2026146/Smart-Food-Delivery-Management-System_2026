# Sprint 5 — Order Types and Driver Capabilities (US5.1–US5.4)

## Order types (customer chooses)
- `STANDARD`: base delivery fee plus per-kilometre fee.
- `EXPRESS`: standard fee plus manager-configured Express surcharge.
- `SCHEDULED`: standard fee plus manager-configured Scheduled surcharge; requires a future local date/time.
- The order persists type, scheduled time, delivery fee and food subtotal. The UI displays food subtotal, fee and grand total separately.

## Manager pricing configuration
The Operations dashboard saves base fee, per-kilometre fee, Express surcharge and Scheduled surcharge to `data/delivery-pricing.properties`. Defaults are 5.00 ILS base + 1.50 ILS/km, 8.00 ILS Express surcharge, and 2.00 ILS Scheduled surcharge.

## Driver types (manager registers; system matches)
- Bicycle: up to 5 km, default capacity 5 items.
- Motorcycle: up to 20 km, default capacity 10 items.
- Car: up to 100 km, default capacity 50 items.
- Electric vehicle: up to 35 km, default capacity 20 items; estimated consumption is 2 battery percentage points per km with a 10% reserve.

The manager may edit status from the driver screen and update EV battery. Assignment strategies (`NearestDriverStrategy` and `FastestDriverStrategy`) only choose AVAILABLE drivers that pass `Driver.canDeliver(distance, itemCount)`. Assignment marks the driver BUSY and persists status. Delivery completion releases the assigned driver.

## Manual verification
1. Login as `manager / 1234`, open the operations dashboard, set fee rules and save.
2. Open driver management, add each vehicle type, set an EV battery percentage, and inspect the roster.
3. Login as `customer / 1234`, place Standard and Express orders, then try Scheduled with a future time and a past time.
4. As manager, assign orders using Nearest/Fastest. Confirm busy drivers are skipped and EVs with insufficient range are skipped.
5. Run `mvn clean verify` to execute JUnit/Mockito tests and JaCoCo report.
