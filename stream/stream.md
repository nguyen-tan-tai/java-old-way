# Summary: Java Stream API

## Goal

The Stream API provides a declarative way to process collections of data.

Instead of describing how to loop, we describe what operations should be applied.

Example:

```java
List<String> names = users.stream()
    .filter(u -> u.isActive())
    .map(User::getName)
    .toList();
```

---

# 1. What a Stream Is

A Stream is not a data structure.

It is a pipeline of operations that processes elements from a source such as:

- List
- Set
- arrays
- files
- generated values

Streams do not store data; they process data.

---

# 2. Stream Pipeline

Typical flow:

```text
Source -> Intermediate operations -> Terminal operation
```

Example:

```java
numbers.stream()
       .filter(n -> n % 2 == 0)
       .map(n -> n * 2)
       .forEach(System.out::println);
```

- filter and map are intermediate.
- forEach is terminal.

Nothing executes until a terminal operation is invoked.

---

# 3. Lazy Evaluation

Intermediate operations are lazy.

```java
Stream<Integer> s = numbers.stream()
    .filter(n -> {
        System.out.println(n);
        return n > 10;
    });
```

No output occurs until a terminal operation such as count() is called.

This allows operation fusion and optimization.

---

# 4. Common Intermediate Operations

| Operation | Purpose |
|---|---|
| filter | keep matching elements |
| map | transform elements |
| flatMap | flatten nested structures |
| distinct | remove duplicates |
| sorted | sort elements |
| limit | keep first N |
| skip | skip first N |

Example:

```java
orders.stream()
      .flatMap(o -> o.getItems().stream())
      .map(Item::getName)
      .distinct()
      .sorted()
      .toList();
```

---

# 5. Common Terminal Operations

| Operation | Result |
|---|---|
| toList() | list |
| collect(...) | custom container |
| count() | number |
| findFirst() | optional element |
| anyMatch() | boolean |
| allMatch() | boolean |
| reduce() | combined value |
| forEach() | side effect |

Example:

```java
int sum = numbers.stream()
                 .reduce(0, Integer::sum);
```

---

# 6. map vs flatMap

## map

```java
List<List<String>> result =
    users.stream()
         .map(User::getRoles)
         .toList();
```

Produces nested lists.

## flatMap

```java
List<String> roles =
    users.stream()
         .flatMap(u -> u.getRoles().stream())
         .toList();
```

Produces a single flattened stream.

---

# 7. Collectors

Useful collectors:

```java
Collectors.toList()
Collectors.toSet()
Collectors.joining(", ")
Collectors.groupingBy(...)
Collectors.partitioningBy(...)
Collectors.counting()
Collectors.summingInt(...)
```

Example:

```java
Map<String, Long> countByDept =
    employees.stream()
             .collect(Collectors.groupingBy(
                 Employee::getDepartment,
                 Collectors.counting()));
```

---

# 8. Reduction

reduce combines elements into one value.

```java
int product = numbers.stream()
                     .reduce(1, (a, b) -> a * b);
```

Think of it as repeatedly applying an accumulator.

---

# 9. Optional with Streams

Methods like findFirst() return Optional.

```java
users.stream()
     .filter(User::isAdmin)
     .findFirst()
     .ifPresent(System.out::println);
```

Avoid calling get() without checking presence.

---

# 10. Parallel Streams

```java
list.parallelStream()
    .map(this::compute)
    .toList();
```

Can use multiple CPU cores.

Use only when:

- work is CPU-intensive,
- operations are stateless,
- data size is large enough.

Avoid for blocking I/O.

---

# 11. Important Rules

- Streams are single-use.
- Operations should be stateless.
- Avoid modifying the source during streaming.
- Prefer pure functions in map and filter.

Incorrect:

```java
List<Integer> out = new ArrayList<>();
numbers.stream().forEach(out::add);
```

Prefer:

```java
List<Integer> out = numbers.stream().toList();
```

---

# 12. Performance Notes

Streams improve readability, not always performance.

- Simple loops may be faster in hot paths.
- Streams create additional objects and lambdas.
- Measure before optimizing.

For typical business applications, readability usually matters more.

---

# 13. When Streams Fit Well

Good use cases:

- filtering data,
- transforming DTOs,
- aggregation,
- grouping,
- reporting queries.

Less suitable:

- complex stateful algorithms,
- heavy mutation,
- very performance-critical loops.

---

# 14. Imperative vs Stream Style

## Imperative

```java
List<String> result = new ArrayList<>();
for (User u : users) {
    if (u.isActive()) {
        result.add(u.getName());
    }
}
```

## Stream

```java
List<String> result = users.stream()
    .filter(User::isActive)
    .map(User::getName)
    .toList();
```

The stream version emphasizes intent rather than iteration mechanics.

---

# Final Mental Model

Think of a Stream as a lazy data-processing pipeline:

1. Take elements from a source.
2. Apply transformations (filter, map, flatMap, ...).
3. Trigger execution with a terminal operation (toList, count, reduce, ...).

The main benefit is clearer expression of data-processing logic while keeping the code concise and composable.
