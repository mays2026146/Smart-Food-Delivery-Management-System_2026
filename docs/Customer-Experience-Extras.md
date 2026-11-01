# Customer Experience Extras

## 1. Order tracking
- In the customer's **My Orders** window, select an order and press **Track Order**.
- The tracking screen displays the current order status, the assigned driver when an assignment exists, and timestamped status events.
- The tracking screen refreshes every 2.5 seconds while open.
- This is workflow/status tracking, not live GPS. Real GPS would require a mobile driver app and a location-sharing service.

## 2. Customer confirms receipt
- The **Confirm Received** action is enabled by workflow only when the order status is `OUT_FOR_DELIVERY`.
- Confirmation advances the order to `DELIVERED`, records the timestamp, sends an in-app notification, and releases the assigned driver back to `AVAILABLE` when the assignment is stored.
- The manager can advance an order through `CONFIRMED`, `PREPARING`, `READY`, and `OUT_FOR_DELIVERY` using the order management controls.

## 3. Restaurant reviews
- A customer can review a restaurant only after confirming receipt of a delivered order.
- Rating is 1–5 stars with an optional comment.
- The system permits one review per order, stores reviews in `data/restaurant-reviews.tsv`, and shows the restaurant average/count on catalogue cards.
- Existing orders and restaurant serialization are retained; new review data is stored separately.

## 4. Persistence and verification
- Status history is serialized inside each order and is backward-compatible with orders saved before status history existed.
- Review repository tests cover rating averages and duplicate-review prevention.
- Run `mvn clean verify` from the project root to execute the full JUnit/Mockito suite.
