# Practical Design Patterns in Spring Boot

This document focuses on **design patterns that developers usually implement directly in Spring Boot applications**, not patterns hidden inside the framework.

For each pattern:

* **Short description**
* **Typical use case**
* **Minimal practical code**

---

# 1. Strategy

## Description

Choose one implementation at runtime.

## Use case

Payment gateways, exporters, notification providers, parsers.

## Minimal code

```java
public interface PaymentStrategy {
    void pay(long amount);
}

@Service
class MomoPayment implements PaymentStrategy {
    public void pay(long amount) {
        System.out.println("Momo: " + amount);
    }
}

@Service
class VnpayPayment implements PaymentStrategy {
    public void pay(long amount) {
        System.out.println("VNPay: " + amount);
    }
}

@Service
class PaymentService {

    private final Map<String, PaymentStrategy> strategies;

    PaymentService(List<PaymentStrategy> list) {
        this.strategies = list.stream()
                .collect(Collectors.toMap(
                        s -> s.getClass().getSimpleName(),
                        Function.identity()));
    }

    public void checkout(String type, long amount) {
        strategies.get(type).pay(amount);
    }
}
```

---

# 2. Template Method

## Description

Define the workflow once and customize only specific steps.

## Use case

Import jobs, batch processing, report generation.

## Minimal code

```java
public abstract class AbstractImportService {

    public final void importFile(String file) {
        validate(file);
        parse(file);
        save();
    }

    protected abstract void parse(String file);

    protected void validate(String file) {
        System.out.println("Validate " + file);
    }

    protected void save() {
        System.out.println("Save data");
    }
}

@Service
class CsvImportService extends AbstractImportService {

    @Override
    protected void parse(String file) {
        System.out.println("Parse CSV");
    }
}
```

---

# 3. Adapter

## Description

Convert a third-party API into an internal interface.

## Use case

External payment SDK, SMS provider, shipping provider.

## Minimal code

```java
public interface SmsSender {
    void send(String phone, String message);
}

// Third-party SDK
class TwilioClient {
    void sendSms(String to, String body) {}
}

@Service
class TwilioAdapter implements SmsSender {

    private final TwilioClient client = new TwilioClient();

    @Override
    public void send(String phone, String message) {
        client.sendSms(phone, message);
    }
}
```

---

# 4. Facade

## Description

Provide a simple API over multiple services.

## Use case

Checkout, onboarding, order processing.

## Minimal code

```java
@Service
class InventoryService {
    void reserve() {}
}

@Service
class PaymentService {
    void charge() {}
}

@Service
class EmailService {
    void sendConfirmation() {}
}

@Service
class CheckoutFacade {

    private final InventoryService inventory;
    private final PaymentService payment;
    private final EmailService email;

    CheckoutFacade(
            InventoryService inventory,
            PaymentService payment,
            EmailService email) {
        this.inventory = inventory;
        this.payment = payment;
        this.email = email;
    }

    public void checkout() {
        inventory.reserve();
        payment.charge();
        email.sendConfirmation();
    }
}
```

---

# 5. Observer (Event)

## Description

Publish an event and let listeners react independently.

## Use case

Send email after order creation, audit logging, analytics.

## Minimal code

```java
public record OrderCreatedEvent(Long orderId) {}

@Service
class OrderService {

    private final ApplicationEventPublisher publisher;

    OrderService(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void createOrder(Long id) {
        publisher.publishEvent(new OrderCreatedEvent(id));
    }
}

@Component
class OrderEmailListener {

    @EventListener
    public void handle(OrderCreatedEvent event) {
        System.out.println("Send email for order " + event.orderId());
    }
}
```

---

# 6. Decorator

## Description

Add behavior without modifying the original implementation.

## Use case

Logging, metrics, tracing, retry.

## Minimal code

```java
public interface UserClient {
    String getUser(Long id);
}

@Service
class UserClientImpl implements UserClient {

    @Override
    public String getUser(Long id) {
        return "Alice";
    }
}

@Service
class LoggingUserClient implements UserClient {

    private final UserClient delegate;

    LoggingUserClient(UserClientImpl delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getUser(Long id) {
        long start = System.currentTimeMillis();
        try {
            return delegate.getUser(id);
        } finally {
            System.out.println(
                    "getUser took " +
                    (System.currentTimeMillis() - start) + " ms");
        }
    }
}
```

---

# 7. Command

## Description

Represent an action as an object.

## Use case

Background jobs, message handlers, scheduled tasks.

## Minimal code

```java
public interface JobCommand {
    void execute();
}

@Component
class GenerateReportCommand implements JobCommand {

    @Override
    public void execute() {
        System.out.println("Generate report");
    }
}

@Service
class JobRunner {

    private final TaskExecutor executor;
    private final GenerateReportCommand command;

    JobRunner(TaskExecutor executor,
              GenerateReportCommand command) {
        this.executor = executor;
        this.command = command;
    }

    public void runAsync() {
        executor.execute(command::execute);
    }
}
```

---

# 8. Builder

## Description

Create complex objects step by step.

## Use case

DTOs, API requests, immutable objects.

## Minimal code

```java
@Builder
@Getter
class CreateOrderRequest {
    private String customerId;
    private List<String> items;
    private String note;
}

// Usage
CreateOrderRequest request = CreateOrderRequest.builder()
        .customerId("C001")
        .items(List.of("A", "B"))
        .note("Urgent")
        .build();
```

---

# 9. Repository

## Description

Hide persistence details behind a domain-oriented interface.

## Use case

Complex queries, aggregate loading, custom persistence logic.

## Minimal code

```java
public interface OrderRepository {
    Optional<Order> findActiveById(Long id);
    void save(Order order);
}

@Repository
class JpaOrderRepository implements OrderRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Order> findActiveById(Long id) {
        return em.createQuery(
                "select o from Order o where o.id = :id and o.active = true",
                Order.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public void save(Order order) {
        em.persist(order);
    }
}
```

---

# 10. Chain of Responsibility

## Description

Process a request through a sequence of handlers.

## Use case

Validation pipeline, payment checks, request processing.

## Minimal code

```java
public interface OrderValidator {
    void validate(Order order);
}

@Component
class StockValidator implements OrderValidator {

    @Override
    public void validate(Order order) {
        System.out.println("Check stock");
    }
}

@Component
class CreditValidator implements OrderValidator {

    @Override
    public void validate(Order order) {
        System.out.println("Check credit");
    }
}

@Service
class ValidationService {

    private final List<OrderValidator> validators;

    ValidationService(List<OrderValidator> validators) {
        this.validators = validators;
    }

    public void validate(Order order) {
        validators.forEach(v -> v.validate(order));
    }
}
```

---

# Quick Selection Guide

| Problem                           | Pattern                 |
| --------------------------------- | ----------------------- |
| Choose one provider at runtime    | Strategy                |
| Shared workflow with custom steps | Template Method         |
| Wrap external API                 | Adapter                 |
| Simplify many services            | Facade                  |
| Notify independent components     | Observer                |
| Add logging/metrics/retry         | Decorator               |
| Execute task later                | Command                 |
| Create complex object             | Builder                 |
| Isolate persistence logic         | Repository              |
| Run sequential validations        | Chain of Responsibility |

---

# Recommended First Five

For most Spring Boot backend projects, learn these first:

1. **Strategy**
2. **Adapter**
3. **Facade**
4. **Observer**
5. **Chain of Responsibility**

These five patterns usually provide the highest practical value in real business applications.
