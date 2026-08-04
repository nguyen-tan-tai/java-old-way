# Deep Customization Points in Spring Boot

When discussing **"deep customization in Spring Boot"**, I organize it by layers from **Boot → Spring Framework → MVC/Web → Data → Security → Runtime**. These are the places where people actually write internal frameworks or perform strong customizations.

## 1. Spring Boot startup & auto-configuration (deepest at Boot layer)

### Custom Auto Configuration

Create a custom starter for your company.

```java
@AutoConfiguration
@ConditionalOnClass(MyClient.class)
@EnableConfigurationProperties(MyProperties.class)
public class MyAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    MyClient myClient(MyProperties props) {
        return new MyClient(props.getUrl());
    }
}
```

Declare in:

* Boot 3: `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

### EnvironmentPostProcessor

Intercept properties before context initialization.

```java
public class MyEnvPostProcessor implements EnvironmentPostProcessor {
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env,
                                       SpringApplication app) {
        env.getPropertySources().addFirst(
            new MapPropertySource("custom",
                Map.of("app.mode", "internal"))
        );
    }
}
```

### ApplicationContextInitializer

Intercept BeanFactory before refresh.

---

## 2. Bean lifecycle & IoC container

This is where Spring Framework is very powerful.

### BeanFactoryPostProcessor

Modify BeanDefinition before bean creation.

```java
@Component
public class MyBeanFactoryPostProcessor
        implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(
            ConfigurableListableBeanFactory bf) {

        BeanDefinition bd = bf.getBeanDefinition("userService");
        bd.setLazyInit(true);
    }
}
```

### BeanPostProcessor

Wrap bean after creation (AOP does this internally).

```java
@Component
public class TimingPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(
            Object bean, String name) {

        if (bean instanceof PaymentService target) {
            return Proxy.newProxyInstance(
                bean.getClass().getClassLoader(),
                bean.getClass().getInterfaces(),
                (p, m, a) -> {
                    long s = System.nanoTime();
                    try {
                        return m.invoke(target, a);
                    } finally {
                        System.out.println(System.nanoTime() - s);
                    }
                });
        }
        return bean;
    }
}
```

### InstantiationAwareBeanPostProcessor

Intercept during bean instantiation.

---

## 3. Dependency injection resolution

### Custom Qualifier

Create custom annotation.

```java
@Qualifier
@Target({FIELD, PARAMETER})
@Retention(RUNTIME)
public @interface ReadDb {}
```

### Custom AutowireCandidateResolver

Change bean selection logic.

---

## 4. AOP & proxy

### Custom annotation + aspect

```java
@Target(METHOD)
@Retention(RUNTIME)
public @interface Audit {}
```

```java
@Aspect
@Component
class AuditAspect {

    @Around("@annotation(Audit)")
    Object audit(ProceedingJoinPoint pjp) throws Throwable {
        System.out.println("AUDIT " + pjp.getSignature());
        return pjp.proceed();
    }
}
```

Can replace transaction, retry, metrics, permission…

---

## 5. Spring MVC / Web layer

This is the most customized layer in backend.

### HandlerInterceptor

```java
@Component
class TraceInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req,
                             HttpServletResponse res,
                             Object handler) {

        req.setAttribute("traceId", UUID.randomUUID().toString());
        return true;
    }
}
```

### WebMvcConfigurer

* add interceptor
* converter
* formatter
* CORS
* argument resolver

### HandlerMethodArgumentResolver

Inject custom objects into controller.

```java
public class CurrentUserResolver
        implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter p) {
        return p.getParameterType() == CurrentUser.class;
    }

    @Override
    public Object resolveArgument(...) {
        return new CurrentUser(123L);
    }
}
```

Controller:

```java
@GetMapping("/me")
public UserDto me(CurrentUser user) { ... }
```

### HttpMessageConverter

Custom serialize/deserialize JSON, Avro, protobuf…

### ResponseBodyAdvice

Wrap all responses.

---

## 6. Embedded server (Tomcat/Jetty/Undertow)

### Tomcat connector

```java
@Bean
WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcat() {
    return factory -> factory.addConnectorCustomizers(connector -> {
        connector.setProperty("maxThreads", "400");
        connector.setProperty("acceptCount", "1000");
    });
}
```

Can add Valve, access log, SSL, HTTP/2…

---

## 7. Spring Security (very deep)

### Custom AuthenticationProvider

```java
@Component
class OtpAuthenticationProvider
        implements AuthenticationProvider {

    @Override
    public Authentication authenticate(Authentication auth) {
        // verify OTP
        return new UsernamePasswordAuthenticationToken(
                auth.getPrincipal(), null, List.of());
    }
}
```

### Custom Filter

Insert JWT filter before UsernamePasswordAuthenticationFilter.

### MethodSecurityExpressionHandler

Define custom `@PreAuthorize` expressions.

---

## 8. Data layer

### Hibernate Interceptor / EventListener

Audit, soft delete, multi-tenant.

```java
@Component
class AuditListener {

    @PrePersist
    public void prePersist(BaseEntity e) {
        e.setCreatedAt(Instant.now());
    }
}
```

### PhysicalNamingStrategy

Change table/column naming.

### MultiTenantConnectionProvider

Multi-tenant by schema/database.

---

## 9. Transaction management

### Custom PlatformTransactionManager

Rare but possible for custom resources.

### TransactionSynchronization

Hook afterCommit.

```java
TransactionSynchronizationManager.registerSynchronization(
    new TransactionSynchronization() {
        @Override
        public void afterCommit() {
            publisher.publish(event);
        }
    });
```

This is the pattern commonly used for outbox/event after commit.

---

## 10. Event system

### ApplicationEventMulticaster

Change executor for all events async.

```java
@Bean(name = ApplicationEventMulticaster.APPLICATION_EVENT_MULTICASTER_BEAN_NAME)
ApplicationEventMulticaster multicaster() {
    SimpleApplicationEventMulticaster m =
            new SimpleApplicationEventMulticaster();
    m.setTaskExecutor(Executors.newVirtualThreadPerTaskExecutor());
    return m;
}
```

---

## 11. Validation

### Custom Constraint

```java
@Target(FIELD)
@Retention(RUNTIME)
@Constraint(validatedBy = SkuValidator.class)
public @interface ValidSku { }
```

---

## 12. Actuator / Observability

### Custom endpoint

```java
@Endpoint(id = "buildinfo")
@Component
class BuildInfoEndpoint {

    @ReadOperation
    public Map<String, Object> info() {
        return Map.of("version", "1.0.0");
    }
}
```

### Micrometer MeterBinder

Create custom metrics.

---

## 13. Scheduler & Async

### Custom ThreadPoolTaskExecutor

```java
@Bean
ThreadPoolTaskExecutor appExecutor() {
    ThreadPoolTaskExecutor ex = new ThreadPoolTaskExecutor();
    ex.setCorePoolSize(10);
    ex.setMaxPoolSize(50);
    ex.setQueueCapacity(1000);
    ex.setThreadNamePrefix("app-");
    ex.initialize();
    return ex;
}
```

### AsyncConfigurer

Change default executor for `@Async`.

---

## 14. Native image / AOT (Boot 3)

* `RuntimeHintsRegistrar`
* `BeanFactoryInitializationAotProcessor`
* `BeanRegistrationAotProcessor`

Very deep layer for GraalVM native.

---

# How deep do senior backend engineers typically customize?

| Layer                        | Practical Usage |
| ---------------------------- | --------------- |
| Interceptor / Filter         | Very often      |
| ArgumentResolver             | Often           |
| ResponseBodyAdvice           | Often           |
| BeanPostProcessor            | Sometimes       |
| AutoConfiguration            | Framework team  |
| Security Provider/Filter     | Often           |
| Hibernate EventListener      | Often           |
| TransactionSynchronization   | Quite often     |
| AOT / Native internals       | Very rare       |
| Custom BeanFactory internals | Very rare       |

---

With your background (Spring Boot + Kafka + Flink + retail system), I think **5 points most worth learning deeply for senior/staff interviews** are:

1. `BeanPostProcessor` (understand how proxy/AOP works)
2. `HandlerMethodArgumentResolver`
3. `ResponseBodyAdvice`
4. `TransactionSynchronization.afterCommit()` (publish event after commit)
5. `@AutoConfiguration` + custom starter

Master these 5 points and you'll deeply understand how Spring Boot works internally, not just using surface-level annotations.
