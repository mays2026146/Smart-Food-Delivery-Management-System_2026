# UML Class Diagram Notes

The UML diagram for Sprint 1 should contain:

User
- id: int
- username: String
- password: String
- role: UserRole
- checkPassword(password): boolean

UserRole
- CUSTOMER
- MANAGER

Restaurant
- id: int
- name: String
- open: boolean
- menuItems: List<MenuItem>
- addMenuItem(item): void
- getAvailableMenuItems(): List<MenuItem>

MenuItem
- id: int
- name: String
- price: double
- available: boolean

AuthenticationService
- userRepository: UserRepository
- login(username, password): User

RestaurantService
- restaurantRepository: RestaurantRepository
- getAvailableRestaurants(): List<Restaurant>
- getAvailableMenuItems(restaurant): List<MenuItem>

UserRepository
- users: List<User>
- findByUsername(username): Optional<User>

RestaurantRepository
- restaurants: List<Restaurant>
- findAll(): List<Restaurant>

Relationships:
- Restaurant contains many MenuItem objects.
- User has one UserRole.
- AuthenticationService depends on UserRepository.
- RestaurantService depends on RestaurantRepository.
- LoginUI depends on AuthenticationService.
- RestaurantUI depends on RestaurantService.

## Sprint 2 UML Additions

Order
- id: int
- customer: User
- restaurant: Restaurant
- items: List<OrderItem>
- deliveryAddress: DeliveryAddress
- total: double
- status: OrderStatus
- cancel(): void

OrderItem
- menuItem: MenuItem
- quantity: int
- getSubtotal(): double

OrderStatus
- PENDING
- CONFIRMED
- PREPARING
- READY
- OUT_FOR_DELIVERY
- DELIVERED
- CANCELLED

DeliveryAddress
- city: String
- street: String
- isValid(): boolean

OrderService
- orderRepository: OrderRepository
- placeOrder(...): Order
- cancelOrder(orderId): void
- findOrder(orderId): Order

OrderRepository
- orders: List<Order>
- nextId(): int
- save(order): Order
- findById(id): Optional<Order>
- findAll(): List<Order>
