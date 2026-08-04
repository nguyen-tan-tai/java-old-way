# Design Patterns in Spring Boot (Cheat Sheet)

A practical cheat sheet showing **how classic design patterns appear in Spring Boot and the Spring Framework**.

Rules used in this document:

* Only **1-2 examples per pattern**
* Examples are intentionally **different from each other**
* Code snippets are **shortened versions** inspired by real Spring APIs
* Focus is on **recognition in everyday Spring Boot code**

---

# Creational Patterns

## Factory Method

### `org.springframework.beans.factory.BeanFactory#getBean(...)`

**Spring idea**

The container decides how the bean is created.

```java
ApplicationContext ctx = ...;

UserService service =
        ctx.getBean(UserService.class);
```

**Simplified**

```java
class BeanFactory {
    Object getBean(Class<?> type) {
        return createBean(type);
    }
}
```

**Key point**

* Caller does not use `new`.
* Creation is delegated to the container.

### `org.springframework.boot.web.client.RestTemplateBuilder#build()`

```java
RestTemplate restTemplate =
        new RestTemplateBuilder()
                .setConnectTimeout(Duration.ofSeconds(2))
                .build();
```

**Difference**

* `BeanFactory` manages container beans.
* `RestTemplateBuilder` creates configured client objects.

---

## Builder

### `org.springframework.boot.web.client.RestTemplateBuilder`

```java
RestTemplate rt = new RestTemplateBuilder()
        .basicAuthentication("u", "p")
        .build();
```

### `org.springframework.web.reactive.function.client.WebClient.Builder`

```java
WebClient client = WebClient.builder()
        .baseUrl("https://api.example.com")
        .defaultHeader("Accept", "application/json")
        .build();
```

**Difference**

* Blocking client vs reactive client.
* Same fluent builder style.

---

## Singleton

### Default Spring Bean Scope

```java
@Service
class UserService {}
```

```java
UserService a = ctx.getBean(UserService.class);
UserService b = ctx.getBean(UserService.class);

System.out.println(a == b); // true
```

**Key point**

Spring beans are singleton by default.

---

# Structural Patterns

## Proxy

### `@Transactional`

```java
@Service
class PaymentService {

    @Transactional
    public void transfer() {
        // business logic
    }
}
```

**What Spring actually injects**

```java
PaymentService proxy = transactionProxy(target);
proxy.transfer();
```

**Key point**

The proxy adds transaction behavior before and after the method call.

### `@Async`

```java
@Service
class EmailService {

    @Async
    public void sendEmail() {
        // runs asynchronously
    }
}
```

**Difference**

* `@Transactional` adds transaction management.
* `@Async` adds asynchronous execution.

---

## Adapter

### `HandlerAdapter`

```java
interface HandlerAdapter {
    boolean supports(Object handler);
    ModelAndView handle(
            HttpServletRequest req,
            HttpServletResponse res,
            Object handler);
}
```

**Spring idea**

Adapt different controller styles to a single dispatcher.

---

## Facade

### `JdbcTemplate`

```java
Integer count = jdbcTemplate.queryForObject(
        "select count(*) from users",
        Integer.class);
```

**Without the facade**

* Obtain connection
* Create statement
* Execute query
* Read result set
* Close resources

**Key point**

`JdbcTemplate` hides repetitive JDBC boilerplate.

---

# Behavioral Patterns

## Template Method

### `JdbcTemplate`

```java
jdbcTemplate.query(
        "select name from users",
        rs -> rs.getString(1));
```

**Simplified**

```java
class JdbcTemplate {

    <T> T query(String sql, RowMapper<T> mapper) {
        Connection c = getConnection();
        ResultSet rs = execute(sql);
        return mapper.mapRow(rs, 0);
    }
}
```

**Key point**

Spring controls the algorithm; user supplies the variable step.

### `RestTemplate#execute(...)`

Same idea applied to HTTP request execution.

---

## Strategy

### `PasswordEncoder`

```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

Later:

```java
encoder.encode("secret");
```

### `HttpMessageConverter`

```java
@PostMapping
public User create(@RequestBody User user) {
    return user;
}
```

Spring chooses a converter strategy (Jackson, XML, etc.).

**Difference**

* Security strategy vs serialization strategy.

---

## Observer

### `ApplicationEventPublisher`

```java
publisher.publishEvent(new OrderCreatedEvent(id));
```

Listener:

```java
@Component
class OrderListener {

    @EventListener
    void handle(OrderCreatedEvent e) {
        System.out.println(e.id());
    }
}
```

**Key point**

Publisher is decoupled from subscribers.

---

# Concurrency Patterns

## Executor / Command

### `@Async`

```java
@Async
public void generateReport() {
    // background task
}
```

**Simplified**

```java
executor.submit(() -> generateReport());
```

### `TaskExecutor`

```java
taskExecutor.execute(() ->
        System.out.println("task"));
```

**Difference**

Annotation-driven vs explicit executor API.

---

## Future

### `CompletableFuture`

```java
@Async
public CompletableFuture<String> load() {
    return CompletableFuture.completedFuture("ok");
}
```

Caller:

```java
String value = service.load().get();
```

**Key point**

Represents a result available later.

---

# MVC / Front Controller Pattern

## `DispatcherServlet`

```java
HTTP Request
    ↓
DispatcherServlet
    ↓
HandlerMapping
    ↓
Controller
    ↓
View / Response
```

**Key point**

A single front controller receives all requests and delegates processing.

---

# Dependency Injection Pattern

## Constructor Injection

```java
@Service
class OrderService {

    private final PaymentService payment;

    OrderService(PaymentService payment) {
        this.payment = payment;
    }
}
```

**Spring idea**

Dependencies are supplied externally by the container.

---

# Repository Pattern

## Spring Data JPA

```java
interface UserRepository
        extends JpaRepository<User, Long> {}
```

Usage:

```java
userRepository.findById(1L);
userRepository.save(user);
```

**Key point**

Domain-oriented persistence abstraction.

---

# Stream / Pipeline Style

## `WebClient`

```java
client.get()
      .uri("/users")
      .retrieve()
      .bodyToMono(User.class)
      .map(User::name)
      .subscribe(System.out::println);
```

**Key point**

Operations form a reactive processing pipeline.

---

# Quick Recognition Table

| Pattern              | Spring Example              | Recognition Hint                       |
| -------------------- | --------------------------- | -------------------------------------- |
| Factory Method       | `BeanFactory.getBean()`     | Container creates objects              |
| Builder              | `WebClient.builder()`       | Fluent configuration                   |
| Singleton            | `@Service`                  | One bean instance by default           |
| Proxy                | `@Transactional`            | Wrapper adds behavior                  |
| Adapter              | `HandlerAdapter`            | Different controllers, same dispatcher |
| Facade               | `JdbcTemplate`              | Simpler API over JDBC                  |
| Template Method      | `JdbcTemplate.query()`      | Framework controls workflow            |
| Strategy             | `PasswordEncoder`           | Pluggable algorithm                    |
| Observer             | `ApplicationEventPublisher` | Publish/subscribe events               |
| Executor             | `@Async`                    | Execute command asynchronously         |
| Future               | `CompletableFuture`         | Deferred result                        |
| Front Controller     | `DispatcherServlet`         | Single request entry point             |
| Dependency Injection | Constructor injection       | Externalized dependencies              |
| Repository           | `JpaRepository`             | Persistence abstraction                |
| Pipeline             | `WebClient`                 | Chained reactive stages                |

---

# One-Minute Spring Interview Memory

* **BeanFactory** → *"Spring creates the object."*
* **@Service singleton** → *"One bean per container."*
* **@Transactional** → *"A proxy surrounds the method."*
* **JdbcTemplate** → *"Template controls JDBC boilerplate."*
* **PasswordEncoder** → *"Swap the algorithm, keep the API."*
* **ApplicationEventPublisher** → *"Publish now, listeners react later."*
* **@Async + CompletableFuture** → *"Run in background, obtain result later."*
* **DispatcherServlet** → *"All web requests enter through one door."*
