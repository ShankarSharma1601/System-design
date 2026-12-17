Zomato Food Delivery App – Low-Level Design (LLD)

Let's design a Zomato-like food delivery application using object-oriented design principles, SOLID principles, design patterns, and extensible Java-style code.

We'll approach this as an LLD interview question, starting with requirements and gradually moving toward class diagrams, APIs, workflows, and code.

1. Functional requirements

The system should support:

1. Customer

- Register/login.
- Search restaurants based on location.
- Browse restaurant menus.
- Add/remove items from cart.
- Place orders.
- Make payments.
- Track orders.
- Cancel orders and provide ratings.

2. Restaurant

- Register and manage restaurant details.
- Manage menu items and prices.
- Accept/reject orders.
- Update food preparation status.

3. Delivery partner

- Register and manage availability.
- Accept delivery assignments.
- Pick up orders.
- Update delivery status.
- Complete deliveries.

4. System

- Calculate bills.
- Apply coupons and discounts.
- Assign delivery partners.
- Send notifications.
- Track order status.

2. Identify core entities

Let's identify the major objects.

Core domain entities

User

Customer, restaurant owner, delivery partner

Restaurant

Restaurant, menu, menu items

Cart

Cart items and quantities

Order

Order items, payment, order status

Payment

Payment transactions and refunds

Delivery

Delivery partner and tracking

3. Class diagram

Here is the high-level class relationship.

mermaid

classDiagram
class User {
+String id
+String name
+String phone
+String email
}

    class Customer {
        +List~Address~ addresses
        +searchRestaurant()
        +addToCart()
        +placeOrder()
    }

    class RestaurantOwner {
        +manageMenu()
        +manageRestaurant()
    }

    class DeliveryPartner {
        +boolean available
        +Location location
        +acceptDelivery()
        +updateLocation()
    }

    class Restaurant {
        +String id
        +String name
        +Address address
        +boolean isOpen
        +Menu menu
    }

    class Menu {
        +List~MenuItem~ items
        +addItem()
        +removeItem()
    }

    class MenuItem {
        +String id
        +String name
        +double price
        +boolean available
    }

    class Cart {
        +String id
        +List~CartItem~ items
        +addItem()
        +removeItem()
        +calculateTotal()
    }

    class CartItem {
        +MenuItem item
        +int quantity
    }

    class Order {
        +String id
        +OrderStatus status
        +List~OrderItem~ items
        +double totalAmount
        +placeOrder()
        +cancelOrder()
    }

    class OrderItem {
        +String itemName
        +double price
        +int quantity
    }

    class Payment {
        +String id
        +double amount
        +PaymentStatus status
        +processPayment()
        +refund()
    }

    class Delivery {
        +String id
        +DeliveryStatus status
        +assignPartner()
        +updateStatus()
    }

    User <|-- Customer
    User <|-- RestaurantOwner
    User <|-- DeliveryPartner
    RestaurantOwner --> Restaurant
    Restaurant *-- Menu
    Menu *-- MenuItem
    Customer --> Cart
    Cart *-- CartItem
    Customer --> Order
    Order *-- OrderItem
    Order --> Payment
    Order --> Delivery
    Delivery --> DeliveryPartner
    Order --> Restaurant

4. Define enums

Enums help avoid invalid states and inconsistent status strings.

java

enum OrderStatus {
CREATED,
PAYMENT_PENDING,
CONFIRMED,
RESTAURANT_ACCEPTED,
PREPARING,
READY_FOR_PICKUP,
PICKED_UP,
DELIVERED,
CANCELLED,
REJECTED
}

enum PaymentStatus {
INITIATED,
SUCCESS,
FAILED,
REFUNDED
}

enum DeliveryStatus {
ASSIGNED,
ACCEPTED,
PICKED_UP,
IN_TRANSIT,
DELIVERED,
FAILED
}

enum UserRole {
CUSTOMER,
RESTAURANT_OWNER,
DELIVERY_PARTNER
}

5. Class-level design

Let's define the important classes.

A. User hierarchy

Use inheritance for common user properties.

java

abstract class User {
private String id;
private String name;
private String phone;
private String email;

    public User(String id, String name,
                String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

}

class Customer extends User {
private List<Address> addresses;

    public void addAddress(Address address) {
        addresses.add(address);
    }

}

class DeliveryPartner extends User {
private boolean available;
private Location currentLocation;

    public void updateLocation(Location location) {
        this.currentLocation = location;
    }

    public void updateAvailability(boolean available) {
        this.available = available;
    }

}

B. Restaurant and Menu

A restaurant owns a menu, and a menu contains multiple menu items.

java

class Restaurant {
private String id;
private String name;
private Address address;
private boolean open;
private Menu menu;

    public boolean isOpen() {
        return open;
    }

    public void updateMenu(Menu menu) {
        this.menu = menu;
    }

}

class Menu {
private List<MenuItem> items;

    public void addItem(MenuItem item) {
        items.add(item);
    }

    public void removeItem(String itemId) {
        items.removeIf(
            item -> item.getId().equals(itemId)
        );
    }

}

class MenuItem {
private String id;
private String name;
private double price;
private boolean available;
}

C. Cart

Important business rule: A cart should contain items from only one restaurant at a time.

java

class Cart {
private String id;
private String customerId;
private String restaurantId;
private List<CartItem> items;

    public void addItem(MenuItem item, int quantity) {

        if (!item.isAvailable()) {
            throw new RuntimeException(
                "Item is unavailable"
            );
        }

        items.add(new CartItem(item, quantity));
    }

    public void removeItem(String itemId) {
        items.removeIf(
            item -> item.getItem().getId()
                .equals(itemId)
        );
    }

    public double calculateTotal() {
        return items.stream()
            .mapToDouble(
                item -> item.getItem().getPrice()
                    * item.getQuantity()
            )
            .sum();
    }

}

class CartItem {
private MenuItem item;
private int quantity;
}

In production, the cart should also validate that the restaurant ID matches before adding an item. Changing restaurants should require an explicit cart reset.

D. Order

The order is the most important domain entity.

One important design decision: OrderItem should store a snapshot of the item name and price.

Why?

Suppose a pizza costs ₹200 today and ₹250 tomorrow. An order placed today must retain the original ₹200 price.

java

class Order {
private String id;
private String customerId;
private String restaurantId;

    private List<OrderItem> items;

    private OrderStatus status;
    private double totalAmount;

    private Payment payment;
    private Delivery delivery;

    public void updateStatus(OrderStatus status) {
        this.status = status;
    }

    public void cancelOrder() {
        if (status == OrderStatus.PICKED_UP ||
            status == OrderStatus.DELIVERED) {
            throw new RuntimeException(
                "Cannot cancel this order"
            );
        }

        status = OrderStatus.CANCELLED;
    }

}

class OrderItem {
private String itemId;
private String itemName;
private double price;
private int quantity;
}

In a production implementation, order state transitions should be validated centrally rather than allowing arbitrary status updates.

6. Design patterns to use

This is an important part of an LLD interview.

Design pattern | Where to use | Why
Strategy | Payment | Support multiple payment methods
Strategy | Delivery assignment | Different partner assignment algorithms
Factory | Payment creation | Create appropriate payment processor
Observer | Notifications | Notify customer about order updates
State | Order lifecycle | Manage valid state transitions
Repository | Persistence | Separate database from business logic
Singleton | Configuration | Shared application configuration

A. Strategy pattern – Payment

We should support:

- UPI
- Credit/debit card
- Wallet
- Cash on delivery

Instead of writing multiple if-else blocks, use the Strategy pattern.

java

interface PaymentStrategy {
PaymentResult pay(double amount);
}

class UpiPayment implements PaymentStrategy {
public PaymentResult pay(double amount) {
// Integrate UPI payment gateway
return new PaymentResult(true);
}
}

class CardPayment implements PaymentStrategy {
public PaymentResult pay(double amount) {
// Integrate card payment gateway
return new PaymentResult(true);
}
}

class CashPayment implements PaymentStrategy {
public PaymentResult pay(double amount) {
return new PaymentResult(true);
}
}

class PaymentService {

    public PaymentResult processPayment(
        double amount,
        PaymentStrategy strategy
    ) {
        return strategy.pay(amount);
    }

}

Usage:

java

PaymentService service = new PaymentService();

PaymentStrategy strategy = new UpiPayment();

PaymentResult result =
service.processPayment(500, strategy);

The actual payment gateway should determine success; the example above only demonstrates the abstraction.

B. Strategy pattern – Delivery partner assignment

We may have different partner assignment strategies.

- Nearest available partner.
- Partner with the lowest active workload.
- Partner with the best estimated delivery time.

java

interface DeliveryAssignmentStrategy {
DeliveryPartner assign(
Order order,
List<DeliveryPartner> partners
);
}

class NearestPartnerStrategy
implements DeliveryAssignmentStrategy {

    public DeliveryPartner assign(
        Order order,
        List<DeliveryPartner> partners
    ) {
        return partners.stream()
            .filter(DeliveryPartner::isAvailable)
            .min(Comparator.comparingDouble(
                p -> calculateDistance(
                    p.getCurrentLocation(),
                    order.getRestaurantLocation()
                )
            ))
            .orElse(null);
    }

    private double calculateDistance(
        Location a, Location b
    ) {
        return 0.0; // Distance calculation abstraction
    }

}

Now the assignment algorithm can be changed without modifying the DeliveryService.

C. Observer pattern – Notifications

Whenever an order changes state, the customer should receive a notification.

For example:

- Order confirmed.
- Food preparation started.
- Food ready.
- Delivery partner assigned.
- Order delivered.

java

interface OrderObserver {
void onOrderUpdate(Order order);
}

class EmailNotification
implements OrderObserver {

    public void onOrderUpdate(Order order) {
        System.out.println("Sending email");
    }

}

class SMSNotification
implements OrderObserver {

    public void onOrderUpdate(Order order) {
        System.out.println("Sending SMS");
    }

}

class OrderNotificationService {

    private List<OrderObserver> observers =
        new ArrayList<>();

    public void subscribe(OrderObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(Order order) {
        for (OrderObserver observer : observers) {
            observer.onOrderUpdate(order);
        }
    }

}

For a distributed production system, this can be implemented using event publishing and message queues.

7. Service layer design

Keep business logic outside controllers and domain-independent persistence code.

mermaid

classDiagram
class OrderController {
+placeOrder()
+getOrder()
+cancelOrder()
}

    class OrderService {
        +createOrder()
        +validateOrder()
        +confirmOrder()
        +cancelOrder()
    }

    class CartService {
        +addItem()
        +removeItem()
        +getCart()
    }

    class PaymentService {
        +processPayment()
        +refundPayment()
    }

    class RestaurantService {
        +searchRestaurants()
        +getMenu()
    }

    class DeliveryService {
        +assignDeliveryPartner()
        +trackDelivery()
    }

    class NotificationService {
        +sendNotification()
    }

    OrderController --> OrderService
    OrderService --> CartService
    OrderService --> PaymentService
    OrderService --> DeliveryService
    OrderService --> NotificationService
    OrderService --> RestaurantService

Responsibilities:

Service | Responsibility
UserService | User registration and profiles
RestaurantService | Restaurant and menu management
SearchService | Restaurant discovery
CartService | Cart management
OrderService | Order lifecycle
PaymentService | Payments and refunds
DeliveryService | Partner assignment and tracking
NotificationService | SMS, email, push notifications
PricingService | Tax, delivery fee, discounts

8. Order placement workflow

This is the most important flow in the entire design.

mermaid

flowchart TD
A[Customer selects food] --> B[Add items to cart]
B --> C[Validate restaurant and items]
C --> D{Items available?}
D -->|No| E[Return validation error]
D -->|Yes| F[Calculate final bill]
F --> G[Create order]
G --> H[Initiate payment]
H --> I{Payment successful?}
I -->|No| J[Mark payment failed]
I -->|Yes| K[Confirm order]
K --> L[Restaurant accepts order]
L --> M[Food preparation]
M --> N[Assign delivery partner]
N --> O[Partner picks up food]
O --> P[Deliver order]
P --> Q[Mark order delivered]
Q --> R[Notify customer]

A critical production consideration: payment and order creation must be coordinated carefully.

For example:

- Create an order with PAYMENT_PENDING.
- Initiate payment with a unique idempotency key.
- Process the payment gateway callback.
- Confirm the order only after successful payment.
- Handle payment success arriving after a timeout.
- Refund or reconcile payments if restaurant acceptance fails.

Do not assume that a payment API call and database transaction form one atomic transaction.

9. REST API design

Method | API | Description
POST | /users/register | Register user
GET | /restaurants | Search restaurants
GET | /restaurants/{id}/menu | Get menu
POST | /cart/items | Add item to cart
DELETE | /cart/items/{id} | Remove item
GET | /cart | Get cart
POST | /orders | Place order
GET | /orders/{id} | Get order details
PATCH | /orders/{id}/cancel | Cancel order
POST | /payments | Initiate payment
GET | /orders/{id}/tracking | Track delivery
PATCH | /delivery/{id}/status | Update delivery status

10. Database schema

A relational database such as PostgreSQL is a good starting point.

Table | Important columns
users | id, name, email, phone, role
addresses | id, user_id, address, latitude, longitude
restaurants | id, name, address_id, is_open
menu_items | id, restaurant_id, name, price, available
carts | id, customer_id, restaurant_id
cart_items | id, cart_id, menu_item_id, quantity
orders | id, customer_id, restaurant_id, status, total
order_items | id, order_id, item_name, price, quantity
payments | id, order_id, amount, status, transaction_id
delivery_partners | id, user_id, available, latitude, longitude
deliveries | id, order_id, partner_id, status

Important database considerations:

- Use foreign keys for relationships.
- Store monetary values using DECIMAL, not floating-point types.
- Store order item prices as historical snapshots.
- Add indexes on restaurant location, order status, customer ID, and partner availability.
- Use transactions for order creation and cart conversion.
- Use optimistic locking or versioning for concurrent order updates.

11. Important edge cases interviewers expect

These scenarios distinguish a basic design from a production-ready design.

Scenario | Expected handling
Item becomes unavailable | Reject or request cart modification
Restaurant closes | Prevent new orders
Customer double-clicks Place Order | Idempotency key
Payment succeeds but callback times out | Reconcile payment
Restaurant rejects order | Initiate refund
No delivery partner available | Retry assignment
Partner cancels delivery | Reassign partner
Customer cancels order | Check cancellation policy
Two customers order last item | Atomic inventory reservation
Duplicate notification | Event deduplication

12. SOLID principles

Let's connect the design to SOLID.

Principle | Application
S – Single Responsibility | PaymentService only handles payments
O – Open/Closed | Add new PaymentStrategy without changing PaymentService
L – Liskov Substitution | UpiPayment and CardPayment implement PaymentStrategy
I – Interface Segregation | Separate PaymentStrategy and DeliveryAssignmentStrategy
D – Dependency Inversion | OrderService depends on interfaces, not concrete payment implementations

13. Final architecture

tryexponent.com (https://www.tryexponent.com/courses/system-design-interviews/design-uber-eats?utm_source=chatgpt.com)

For a larger-scale implementation, we can organize the system into these modules:

text

             Customer App
                  |
             API Gateway
                  |
     +------------+-------------+
     |            |             |

User Service Restaurant Search Service
Service
| | |
+------------+-------------+
|
Cart Service
|
Order Service
|
+---------+----------+
| | |
Payment Delivery Notification
Service Service Service
| | |
Payment Partner Push/SMS
Gateway Matching Provider

Use a modular monolith initially if the application is small, and extract independently scalable services when justified by load and organizational needs.

14. How to present this in an LLD interview

A good interview approach is to spend your time in this order:

Phase | Focus

1. Requirements | Clarify scope and business rules
2. Entities | Identify classes and relationships
3. Class diagram | Show associations and inheritance
4. Design patterns | Strategy, Observer, State, Factory
5. Core implementation | Cart, Order, Payment, Delivery
6. Workflows | Place order, payment, delivery
7. Edge cases | Concurrency, retries, idempotency
8. SOLID | Explain extensibility and maintainability

My recommendation: In an interview, spend the most coding time on OrderService, PaymentStrategy, DeliveryAssignmentStrategy, and OrderState. These demonstrate the most important object-oriented design decisions.

What should we implement next?

We can take this design one level deeper and write a complete, compilable Java implementation.

I would recommend implementing the following in sequence:

1. Complete Java class structure with constructors, getters, and interfaces.
2. Cart and OrderService implementation.
3. Payment Strategy + Factory implementation.
4. Order State pattern with valid transitions.
5. Delivery Partner assignment.
6. End-to-end runnable main method demonstrating order placement.
