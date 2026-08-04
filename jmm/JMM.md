# Summary: Java Memory Model (JMM) and Threads

## Goal

JMM answers three questions when multiple threads access shared data:

| Problem | Meaning |
|---|---|
| Visibility | Will thread B see the value written by thread A? |
| Ordering | Can CPU/JIT reorder operations? |
| Atomicity | Can an operation be interrupted midway? |

---

## Simplified Memory Model

- Heap / Main memory: shared by all threads.
- Each thread has a working memory (CPU cache, registers, buffers).
- Threads usually read/write from working memory first, then synchronize with main memory.

This is why one thread may update a value while another thread still sees the old value.

---

## 1. Visibility with `volatile`

```java
class Flag {
    private volatile boolean stop = false;

    void work() {
        while (!stop) {
            // do work
        }
    }

    void shutdown() {
        stop = true;
    }
}
```

`volatile` guarantees:

- writes are flushed to main memory,
- reads observe the latest value.

Important: `volatile` solves visibility, not atomicity.

---

## 2. Atomicity

```java
volatile int count = 0;
count++;
```

`count++` is actually:

1. read count
2. add 1
3. write count

Two threads can still lose updates.

Use:

- `synchronized`
- `AtomicInteger`
- `LongAdder`

---

## 3. Ordering and Reordering

Code:

```java
a = 1;
flag = true;
```

May be reordered as:

```java
flag = true;
a = 1;
```

Another thread may see `flag == true` but `a == 0`.

`volatile` creates memory barriers and prevents dangerous reorderings around that variable.

---

## 4. Happens-before

If A happens-before B, then all changes before A are visible to B.

Common rules:

- unlock -> subsequent lock on same monitor
- volatile write -> volatile read
- `Thread.start()` -> actions inside new thread
- actions in thread -> successful `Thread.join()`
- constructor completion -> safely published object

Most JMM questions reduce to: **is there a happens-before relationship?**

---

## 5. What `synchronized` Provides

```java
synchronized(lock) {
    count++;
}
```

It provides:

- mutual exclusion,
- visibility,
- ordering.

Therefore `synchronized` is stronger than `volatile`.

---

## 6. Safe Publication

Unsafe:

```java
Holder h;
h = new Holder();
```

Another thread may observe a partially constructed object.

Safe when:

- stored in a `final` field,
- stored in a `volatile` field,
- published inside synchronized,
- published through static initialization.

---

## 7. Final Field Semantics

```java
class User {
    final int id;
    User(int id) { this.id = id; }
}
```

After proper publication, other threads always see the correct `id` value without synchronization.

Immutable objects are naturally thread-safe.

---

## 8. Thread Lifecycle Memory Effects

```java
Thread t = new Thread(task);
shared = 42;
t.start();
```

Thread `t` is guaranteed to see `shared == 42`.

But:

```java
t.start();
shared = 42;
```

has no guarantee.

`join()` establishes happens-before in the reverse direction.

---

## 9. Executor and Thread Pool

Submitting a task to `ExecutorService` safely publishes data to that task.

Tasks running concurrently still need synchronization for shared mutable state.

---

## 10. Common Misconceptions

| Misconception | Reality |
|---|---|
| `volatile` makes code thread-safe | Only visibility and ordering |
| `int` is always safe | Single read/write is atomic, compound actions are not |
| No bug observed means correct | JMM bugs are often timing-dependent |
| CPU executes exactly in source order | CPU/JIT may reorder legally |
| Shared `HashMap` is fine if mostly reads | Still unsafe; use `ConcurrentHashMap` or immutable data |

---

## 11. Which Tool to Use?

| Need | Tool |
|---|---|
| Stop flag | `volatile boolean` |
| Simple counter | `AtomicInteger` |
| High-throughput counter | `LongAdder` |
| Multiple related fields | `synchronized` / `ReentrantLock` |
| Read-mostly data | Immutable objects or read-write lock |
| Shared cache | `ConcurrentHashMap` |

---

## 12. Practical Analysis Checklist

When reviewing concurrent code:

1. What data is shared?
2. Is it written by multiple threads?
3. Is there a happens-before relationship?
4. If not, should we use volatile, lock, or atomic classes?
5. Is the operation compound and therefore non-atomic?

---

## One-sentence Summary

**JMM is the rulebook that tells us when data written by one thread becomes visible to another thread, in what order operations are observed, and whether compound actions are safe; the main tools are `volatile`, `synchronized`, atomic classes, and happens-before relationships.**
