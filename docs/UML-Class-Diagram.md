# UML Class Diagram

```mermaid
classDiagram
 direction TB
 class AuthenticationService { +login(username,password) User }
 class RestaurantService { +getAvailableRestaurants() List~Restaurant~ }
 class OrderService { +placeOrder(customer,restaurant,items,address) Order +cancelOrder(orderId) void +findOrder(orderId) Order }
 class OrderLifecycleService { +changeStatus(order,next) void }
 class OrderRepository { +save(order) Order +findById(id) Optional~Order~ +findAll() List~Order~ }
 class RestaurantRepository { +findAll() List~Restaurant~ }
 class UserRepository { +findByUsername(username) Optional~User~ }
 class User { -id:int -username:String -password:String -role:UserRole }
 class Restaurant { -id:int -name:String -open:boolean -menuItems:List~MenuItem~ -deliveryZone:String -minimumOrderValue:double }
 class MenuItem { -id:int -name:String -price:double -available:boolean }
 class Order { -id:int -customer:User -restaurant:Restaurant -items:List~OrderItem~ -status:OrderStatus -total:double }
 class OrderItem { -menuItem:MenuItem -quantity:int -subtotal:double }
 class DeliveryAddress { -city:String -street:String +isValid() boolean }
 class Driver { -id:String -name:String -type:DriverType -status:DriverStatus +canDeliver(distance,itemCount) boolean }
 class DriverAssignmentService { +assign(order,distance,strategy) Driver }
 class DriverSelectionStrategy { <<interface>> +select(drivers,order,distance) Driver }
 class NearestDriverStrategy
 class FastestDriverStrategy
 class DeliveryPricingStrategy { <<interface>> +calculate(distance) double }
 class NormalPricingStrategy
 class PeakHourPricingStrategy
 class ExpressPricingStrategy
 class PromotionalPricingStrategy
 class NotificationService { <<interface>> +notifyCustomer() +notifyRestaurant() +notifyDriver() +notifyStatusChanged() }
 class ConsoleNotificationService
 class PaymentService { <<interface>> +processCash(orderId,amount) Payment }
 class CashPaymentService
 class Payment { -orderId:int -amount:double -method:PaymentMethod -status:PaymentStatus }
 class OperationsUI
 class RestaurantUI
 class LoginUI
 OrderService --> OrderRepository
 OrderService --> Order
 OrderLifecycleService --> NotificationService
 DriverAssignmentService --> DriverSelectionStrategy
 DriverAssignmentService --> NotificationService
 DriverSelectionStrategy <|.. NearestDriverStrategy
 DriverSelectionStrategy <|.. FastestDriverStrategy
 DeliveryPricingStrategy <|.. NormalPricingStrategy
 DeliveryPricingStrategy <|.. PeakHourPricingStrategy
 DeliveryPricingStrategy <|.. ExpressPricingStrategy
 DeliveryPricingStrategy <|.. PromotionalPricingStrategy
 NotificationService <|.. ConsoleNotificationService
 PaymentService <|.. CashPaymentService
 Order --> User
 Order --> Restaurant
 Order *-- OrderItem
 Order --> DeliveryAddress
 OrderItem --> MenuItem
 DriverAssignmentService --> Driver
 OperationsUI --> OrderRepository
 OperationsUI --> DriverAssignmentService
 OperationsUI --> OrderLifecycleService
```
