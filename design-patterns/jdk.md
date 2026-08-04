# Design Patterns in the JDK (Cheat Sheet)

A practical cheat sheet showing **how classic design patterns are used inside the Java Development Kit (JDK)**.

Rules used in this document:

* Only **1-2 examples per pattern**
* Examples are intentionally **different from each other**
* Code snippets are **shortened versions** inspired by the real JDK
* Focus is on **recognition**, not full implementation

---

# Creational Patterns

## Factory Method

### `java.util.Calendar#getInstance()`

**JDK idea**

The caller asks for a `Calendar`; the JDK chooses the concrete implementation.

```java
abstract class Calendar {
    public static Calendar getInstance() {
        return new GregorianCalendar();
    }
}

class GregorianCalendar extends Calendar {}
```

**Key point**

* Client does not know the concrete class.
* Factory method lives in the abstract type.

### `java.nio.charset.Charset#forName(String)`

**JDK idea**

Lookup by name and create the matching charset implementation.

```java
abstract class Charset {
    public static Charset forName(String name) {
        if (name.equalsIgnoreCase("UTF-8")) {
            return new UTF8Charset();
        }
        throw new IllegalArgumentException(name);
    }
}

class UTF8Charset extends Charset {}
```

**Difference from `Calendar`**

* `Calendar` selects by runtime environment.
* `Charset` selects by input parameter / registry.

---

## Builder

### `java.lang.StringBuilder`

```java
StringBuilder sb = new StringBuilder()
        .append("Hello")
        .append(" ")
        .append("JDK");

String s = sb.toString();
```

**Pattern role**

Incremental object construction through fluent methods.

### `java.net.http.HttpRequest.Builder`

```java
HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create("https://example.com"))
        .header("Accept", "application/json")
        .build();
```

**Difference**

* `StringBuilder` builds mutable text.
* `HttpRequest.Builder` builds an immutable request object.

---

## Singleton

### `java.lang.Runtime#getRuntime()`

```java
public final class Runtime {
    private static final Runtime CURRENT = new Runtime();

    private Runtime() {}

    public static Runtime getRuntime() {
        return CURRENT;
    }
}
```

**Key point**

Single JVM-wide instance.

---

# Structural Patterns

## Decorator

### `java.io.BufferedInputStream`

```java
InputStream in =
    new BufferedInputStream(
        new FileInputStream("data.txt"));
```

### `java.io.DataInputStream`

```java
InputStream in =
    new DataInputStream(
        new BufferedInputStream(
            new FileInputStream("data.txt")));
```

**Key point**

Each wrapper adds behavior while preserving the `InputStream` interface.

---

## Adapter

### `java.util.Arrays#asList(T...)`

```java
List<String> list = Arrays.asList("A", "B", "C");
```

**JDK idea**

Adapt an array to the `List` interface without copying elements.

---

## Facade

### `java.nio.file.Files`

```java
String text = Files.readString(Path.of("a.txt"));
Files.writeString(Path.of("b.txt"), text);
```

**JDK idea**

A simple facade over many lower-level file system APIs.

---

# Behavioral Patterns

## Iterator

### `java.util.ArrayList#iterator()`

```java
Iterator<String> it = list.iterator();

while (it.hasNext()) {
    System.out.println(it.next());
}
```

**JDK idea**

Sequential traversal without exposing internal storage.

---

## Strategy

### `java.util.Collections#sort(List, Comparator)`

```java
Collections.sort(users,
    Comparator.comparing(User::name));
```

**JDK idea**

Sorting algorithm stays the same; comparison strategy changes.

### `java.util.stream.Stream#sorted(Comparator)`

```java
stream.sorted(Comparator.reverseOrder());
```

**Difference**

Same strategy concept applied in the Stream pipeline.

---

## Template Method

### `java.io.InputStream`

```java
abstract class InputStream {
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    public abstract int read() throws IOException;
}
```

**JDK idea**

The base class defines the algorithm skeleton; subclasses implement the primitive operation.

---

## Observer

### `java.beans.PropertyChangeSupport`

```java
PropertyChangeSupport pcs =
    new PropertyChangeSupport(this);

pcs.addPropertyChangeListener(listener);
pcs.firePropertyChange("name", oldName, newName);
```

**JDK idea**

Listeners subscribe and receive change notifications.

---

# Concurrency Patterns

## Executor / Command

### `java.util.concurrent.ExecutorService`

```java
ExecutorService pool =
    Executors.newFixedThreadPool(4);

pool.submit(() -> System.out.println("task"));
```

**JDK idea**

Tasks are command objects executed by a separate executor.

---

## Future

### `java.util.concurrent.Future`

```java
Future<Integer> future =
    pool.submit(() -> 42);

Integer result = future.get();
```

**JDK idea**

Represents a result that will be available later.

### `java.util.concurrent.CompletableFuture`

```java
CompletableFuture.supplyAsync(() -> 42)
        .thenApply(x -> x * 2)
        .thenAccept(System.out::println);
```

**Difference**

Adds asynchronous composition and continuation chaining.

---

# Stream / Pipeline Pattern

### `java.util.stream.Stream`

```java
List<String> names =
    users.stream()
         .filter(User::active)
         .map(User::name)
         .sorted()
         .toList();
```

**JDK idea**

Each operation creates a new pipeline stage; execution is deferred until the terminal operation.

---

# Quick Recognition Table

| Pattern         | JDK Example                         | Recognition Hint                       |
| --------------- | ----------------------------------- | -------------------------------------- |
| Factory Method  | `Calendar.getInstance()`            | Static creator hides implementation    |
| Builder         | `HttpRequest.Builder`               | Fluent incremental construction        |
| Singleton       | `Runtime.getRuntime()`              | Single global instance                 |
| Decorator       | `BufferedInputStream`               | Wrapper adds behavior                  |
| Adapter         | `Arrays.asList()`                   | Convert one interface to another       |
| Facade          | `Files.readString()`                | Simplified high-level API              |
| Iterator        | `ArrayList.iterator()`              | Sequential traversal object            |
| Strategy        | `Collections.sort(..., Comparator)` | Behavior passed as parameter           |
| Template Method | `InputStream.read(...)`             | Base algorithm + subclass step         |
| Observer        | `PropertyChangeSupport`             | Listener registration and notification |
| Executor        | `ExecutorService.submit()`          | Command executed by executor           |
| Future          | `CompletableFuture`                 | Deferred asynchronous result           |
| Pipeline        | `Stream.filter().map()`             | Chained lazy stages                    |

---

# One-Minute Interview Memory

* **Factory** → *"JDK chooses the implementation."*
* **Builder** → *"Construct step by step."*
* **Decorator** → *"Wrap and add behavior."*
* **Strategy** → *"Pass the algorithm."*
* **Template Method** → *"Base class controls the flow."*
* **Observer** → *"Publish changes to listeners."*
* **Executor/Future** → *"Submit now, get result later."*
* **Stream Pipeline** → *"Build first, execute later."*
