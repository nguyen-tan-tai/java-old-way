# Summary: Java Collections Framework

## Goal

The Java Collections Framework provides common abstractions and implementations for storing and processing groups of objects.

The interview goal is usually to explain:

1. the main interfaces,
2. the common implementations,
3. the trade-offs in performance, memory, and thread safety.

---

# 1. Main Abstractions

| Interface | Purpose |
|---|---|
| List | ordered, allows duplicates |
| Set | unique elements |
| Queue / Deque | FIFO or double-ended processing |
| Map | key-value storage (Map is not a subtype of Collection) |

---

# 2. Most Important Implementations

| Class | Key Characteristics |
|---|---|
| ArrayList | dynamic array, fast random access |
| LinkedList | linked nodes, good head/tail insertion |
| HashSet | hash table, no order |
| LinkedHashSet | preserves insertion order |
| TreeSet | sorted set |
| HashMap | hash table, average O(1) lookup |
| LinkedHashMap | preserves insertion/access order |
| TreeMap | sorted map |
| PriorityQueue | heap-based priority queue |

Practical default in many backend services:

- **ArrayList** for ordered collections,
- **HashMap** for key-value lookup.

---

# 3. Complexity Cheat Sheet

| Operation | Complexity |
|---|---|
| ArrayList.get | O(1) |
| ArrayList.add(end) | amortized O(1) |
| ArrayList.add(middle) | O(n) |
| LinkedList.get | O(n) |
| HashMap.get / put | average O(1) |
| TreeMap.get / put | O(log n) |
| PriorityQueue.offer / poll | O(log n) |

Remember only the representative operations.

---

# 4. ArrayList vs LinkedList

## ArrayList

- contiguous memory,
- cache-friendly,
- fast iteration,
- best for read-heavy workloads.

## LinkedList

- efficient insertion/removal at ends,
- poor random access,
- higher memory overhead.

Modern JVMs often make **ArrayList faster in practice** because of CPU cache locality.

---

# 5. Hash-Based Collections and equals/hashCode

For HashMap and HashSet:

- if `equals()` is overridden,
- `hashCode()` must also be overridden consistently.

Rule:

```text
a.equals(b) == true  =>  a.hashCode() == b.hashCode()
```

Otherwise lookups may fail unexpectedly.

---

# 6. Ordering Variants

| Need | Choice |
|---|---|
| No ordering | HashMap / HashSet |
| Preserve insertion order | LinkedHashMap / LinkedHashSet |
| Sorted order | TreeMap / TreeSet |

Example use case:

- LRU cache -> `LinkedHashMap` with access order.

---

# 7. Thread Safety

Most collection implementations are **not thread-safe**.

Use:

| Situation | Choice |
|---|---|
| Concurrent map | ConcurrentHashMap |
| Read-mostly list | CopyOnWriteArrayList |
| Compound atomic operation | synchronized / lock |

Important:

```java
map.putIfAbsent(k, v);
```

is safer than separate `containsKey` + `put` in concurrent code.

---

# 8. Fail-Fast Iterators

Many iterators are fail-fast.

```java
for (String s : list) {
    list.remove(s); // may throw ConcurrentModificationException
}
```

Structural modification during iteration may throw `ConcurrentModificationException`.

Use `Iterator.remove()` when removing while iterating.

---

# 9. Memory Considerations

- ArrayList stores elements compactly.
- LinkedList stores extra node objects and pointers.
- TreeMap/TreeSet keep tree node metadata.
- HashMap may allocate additional buckets during resize.

Choose structures based on access pattern, not only Big-O.

---

# 10. Common Interview Follow-Ups

Prepare for:

- ArrayList vs LinkedList,
- HashMap internals,
- ConcurrentHashMap,
- fail-fast iterator,
- equals/hashCode,
- TreeMap vs HashMap,
- LinkedHashMap LRU cache.

---

# 11. A 60-Second Interview Answer

> Java Collections provide abstractions such as List, Set, Queue, and Map for managing groups of objects. I usually choose the implementation according to the access pattern. ArrayList is my default ordered collection because reads are O(1) and iteration is cache-friendly. HashMap is my default key-value structure with average O(1) lookup. I use LinkedHashMap when order matters, TreeMap when sorted keys are required, and PriorityQueue for priority processing. I also pay attention to thread safety because most collections are not thread-safe; for concurrent access I typically use ConcurrentHashMap or synchronization for compound operations. Finally, when using hash-based collections, equals and hashCode must be implemented consistently.

---

# Final Mental Model

Choose a collection by asking three questions:

1. **Do I need ordering?**
2. **Do I need uniqueness?**
3. **Will multiple threads access it concurrently?**

The answers usually narrow the choice to one or two suitable collection implementations.
