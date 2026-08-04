# Summary: Java Garbage Collection (GC)

## Learning Goal

The goal is not to memorize every collector, but to understand:

- how objects are allocated,
- how they become unreachable,
- how GC pauses affect applications,
- how to observe and tune GC in production.

---

# 1. Core Memory Areas

A simplified JVM memory view:

```text
+-----------------------+
|       Heap            |
|  Young | Old          |
+-----------------------+
| Metaspace             |
+-----------------------+
| Thread Stacks         |
+-----------------------+
```

- **Young Generation**: most new objects are created here.
- **Old Generation**: long-lived objects are promoted here.
- **Metaspace**: class metadata.
- **Stacks**: local variables and method frames; not managed by GC.

---

# 2. The Weak Generational Hypothesis

Two observations:

1. Most objects die young.
2. Objects that survive several collections tend to live longer.

Therefore JVM focuses GC effort on the Young Generation.

---

# 3. Object Allocation Path

Typical allocation flow:

```text
new Object()
   ↓
Eden
   ↓ minor GC
Survivor From / To
   ↓ survive enough times
Old Generation
```

Most short-lived objects never reach Old Generation.

---

# 4. Minor GC vs Major / Full GC

| GC Type | Area | Pause |
|---|---|---|
| Minor GC | Young only | Usually short |
| Major GC | Old generation | Longer |
| Full GC | Entire heap + metadata | Usually longest |

In healthy services, Minor GC happens frequently; Full GC should be rare.

---

# 5. Stop-The-World (STW)

During many GC phases, application threads pause.

Important metric:

```text
Pause time ≠ GC throughput
```

A system can have low CPU overhead but unacceptable pause latency.

---

# 6. Reachability and Garbage

Objects are collected when they are no longer reachable from GC roots:

- thread stacks,
- static fields,
- JNI references,
- active monitors.

This is why memory leaks in Java are usually **unwanted references**, not forgotten `free()` calls.

---

# 7. Common Memory Leak Patterns

## Static collection

```java
static List<Object> cache = new ArrayList<>();
```

## Listener not removed

## ThreadLocal not cleared

```java
threadLocal.remove();
```

## Unbounded cache

Use size limits or eviction policies.

---

# 8. Young Generation Tuning

Larger Young Generation:

- fewer Minor GCs,
- higher throughput,
- potentially longer Minor GC pauses.

Smaller Young Generation:

- more frequent Minor GCs,
- shorter pauses,
- potentially lower throughput.

The trade-off depends on allocation rate and latency target.

---

# 9. Promotion and Promotion Failure

Objects surviving multiple Minor GCs are promoted to Old Generation.

If Old Generation lacks space, JVM may trigger a costly Full GC.

Watch for:

- promotion failure,
- allocation failure,
- frequent Full GC.

---

# 10. Modern Collectors Overview

| Collector | Goal | Typical Use |
|---|---|---|
| Serial | Simplicity | Small heaps |
| Parallel | Throughput | Batch workloads |
| G1 | Balanced latency/throughput | Default server choice |
| ZGC | Very low pause | Large heaps, low latency |
| Shenandoah | Very low pause | Low-latency workloads |

Current practical default for many backend services is **G1GC**.

---

# 11. G1GC Mental Model

G1 divides heap into regions instead of contiguous generations.

Key ideas:

- collect regions with most garbage first,
- perform mixed collections,
- target pause time.

Useful flag:

```bash
-XX:MaxGCPauseMillis=200
```

This is a goal, not a strict guarantee.

---

# 12. Reading GC Logs

Enable logging:

```bash
-Xlog:gc*
```

Look for:

- pause duration,
- GC frequency,
- heap before/after,
- promotion rate,
- Full GC occurrences.

Example:

```text
Pause Young (Normal) 256M->64M(1024M) 12.3ms
```

Interpretation:

- before GC: 256 MB used,
- after GC: 64 MB used,
- heap size: 1024 MB,
- pause: 12.3 ms.

---

# 13. Important Production Metrics

Monitor:

- heap used,
- allocation rate,
- GC pause p95/p99,
- Full GC count,
- old generation occupancy,
- metaspace usage.

Latency systems care more about **pause percentiles** than average pause.

---

# 14. Diagnostic Tools Learned

## Process discovery

```bash
jps
```

## GC statistics

```bash
jstat -gc <pid> 1s
```

## Heap information

```bash
jcmd <pid> GC.heap_info
```

## Heap dump

```bash
jmap -dump:live,format=b,file=heap.hprof <pid>
```

## Thread dump

```bash
jstack <pid>
```

## Flight Recorder

```bash
jcmd <pid> JFR.start
```

Analyze with **JDK Mission Control (JMC)**.

---

# 15. Heap Dump Workflow

1. Capture heap dump.
2. Open in MAT or JMC.
3. Find biggest retained objects.
4. Inspect reference chain to GC root.
5. Determine why objects are still referenced.

Focus on **retained size**, not shallow size.

---

# 16. Throughput vs Latency

| Priority | Collector Tendency |
|---|---|
| Max throughput | Parallel |
| Balanced | G1 |
| Low latency | ZGC / Shenandoah |

Choose according to business SLA, not benchmarks.

---

# 17. Container / Kubernetes Considerations

JVM now respects container memory limits, but always set explicit limits.

Common practice:

```bash
-Xms1g -Xmx1g
```

Avoid large difference between Xms and Xmx in stable services.

---

# 18. Useful JVM Flags Remembered

```bash
-Xms2g
-Xmx2g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-Xlog:gc*
```

Start simple; tune only after observing real metrics.

---

# 19. Symptoms → Likely Cause

| Symptom | Likely Cause |
|---|---|
| Frequent Minor GC | High allocation rate |
| Frequent Full GC | Old generation pressure |
| Increasing old gen after each GC | Memory leak |
| Long pauses | Large heap or Full GC |
| Metaspace OOM | Classloader leak |

---

# 20. Practical Production Heuristics

- Full GC during normal traffic is a warning sign.
- Rising old generation after each GC deserves investigation.
- Optimize object allocation before tweaking dozens of JVM flags.
- Measure first, tune second.
- Keep GC logging enabled in non-trivial services.

---

# 21. What Was Learned About Real Systems

- Many backend services are **I/O bound**, so GC is often not the first bottleneck.
- Simple metrics (CPU, memory, GC pauses) catch most operational issues.
- Premature micro-optimization is less valuable than observability.

---

# Final Mental Model

Think of GC as a **memory recycling system**:

1. New objects enter Young Generation.
2. Most die quickly during Minor GC.
3. Survivors are promoted to Old Generation.
4. Old Generation is collected less often.
5. Long pauses usually come from collecting too much old data or from memory leaks.

The practical skill is not remembering every collector algorithm; it is being able to **read GC behavior, detect abnormal patterns, and make evidence-based tuning decisions in production**.
