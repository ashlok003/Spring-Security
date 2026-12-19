# Java Multi-Threading Learning Plan

**Package:** `com.learning.security.multithreading`  
**Demo stubs already created:**
- `ThreadBasicsDemo.java`
- `ExecutorServiceDemo.java`
- `CompletableFutureDemo.java`

---

## 1. Objectives

By the end of this plan you will be able to:

1. Explain what a thread is and how it differs from a process.
2. Create and start threads using all four common approaches.
3. Manage thread lifecycle states and priorities.
4. Write thread-safe code using `synchronized`, `Lock`, `volatile`, and atomic classes.
5. Coordinate threads with `wait/notify`, `CountDownLatch`, `CyclicBarrier`, `Semaphore`, and `Exchanger`.
6. Avoid deadlocks, livelocks, and race conditions.
7. Use the `Executor` framework, thread pools, `ScheduledExecutorService`, and `ForkJoinPool`.
8. Compose asynchronous pipelines with `CompletableFuture`.
9. Choose the right concurrent collection for a given scenario.
10. Answer 30+ common Java threading interview questions confidently.

---

## 2. Core Concepts – Definitions & Implementation

### 2.1 Thread vs Process

| Aspect          | Process                                                          | Thread                                                           |
|-----------------|------------------------------------------------------------------|------------------------------------------------------------------|
| Definition      | An instance of a program in execution with its own memory space. | A lightweight sub-process; the smallest unit of CPU utilization. |
| Memory          | Separate address space (heavyweight).                            | Shares the process heap & method area; has its own stack.        |
| Communication   | IPC (sockets, pipes, files).                                     | Direct via shared objects (faster).                              |
| Context switch  | Expensive.                                                       | Cheaper.                                                         |
| Java equivalent | JVM process                                                      | `java.lang.Thread` or `java.lang.Runnable` task                  |

---

### 2.2 Creating a Thread (4 ways)

#### Approach 1 – Extend `java.lang.Thread`
```java
public class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("Running in " + Thread.currentThread().getName());
    }
}
// Usage: new MyThread().start();
```
**Pros:** Simple; **Cons:** Java single inheritance – you cannot extend another class.

#### Approach 2 – Implement `java.lang.Runnable`
```java
public class MyRunnable implements Runnable {
    @Override
    public void run() {
        System.out.println("Running in " + Thread.currentThread().getName());
    }
}
// Usage: new Thread(new MyRunnable()).start();
```
**Pros:** Preferred; decouples task from thread; can extend another class.

#### Approach 3 – Implement `java.util.concurrent.Callable` + `FutureTask`
```java
Callable<Integer> task = () -> 123;
FutureTask<Integer> futureTask = new FutureTask<>(task);
new Thread(futureTask).start();
Integer result = futureTask.get(); // blocks until done
```
**Pros:** Returns a result and can throw checked exceptions.

#### Approach 4 – `ExecutorService` (recommended for production)
```java
ExecutorService executor = Executors.newFixedThreadPool(4);
Future<Integer> future = executor.submit(() -> 123);
Integer result = future.get();
executor.shutdown();
```

---

### 2.3 Thread Lifecycle

```
NEW → RUNNABLE → BLOCKED/WAITING/TIMED_WAITING → TERMINATED
```

| State           | Meaning                                                                       |
|-----------------|-------------------------------------------------------------------------------|
| `NEW`           | Thread created but `start()` not called.                                      |
| `RUNNABLE`      | Executing in JVM (may be waiting for OS CPU).                                 |
| `BLOCKED`       | Waiting to acquire a monitor lock.                                            |
| `WAITING`       | Waiting indefinitely for another thread (`wait()`, `join()` without timeout). |
| `TIMED_WAITING` | Waiting with a maximum time limit (`sleep()`, `wait(long)`, `join(long)`).    |
| `TERMINATED`    | `run()` completed or an exception propagated.                                 |

---

### 2.4 Thread Priority & Daemon Threads

- **Priority:** `Thread.MIN_PRIORITY (1)` … `Thread.MAX_PRIORITY (10)`, default `NORM_PRIORITY (5)`. Only a hint; OS scheduling may ignore it.
- **Daemon:** Service threads (e.g., GC). JVM exits when only daemon threads remain.
```java
thread.setDaemon(true);
thread.setPriority(Thread.MAX_PRIORITY);
```
### 2.5 Race Condition & Thread Safety

**Race condition:** Two or more threads access shared data and at least one writes; outcome depends on timing.

**Thread safety approaches:**
1. Immutability (e.g., `String`, `Integer`, `LocalDate`).
2. Confinement (`ThreadLocal`, local variables).
3. Locking (`synchronized`, `ReentrantLock`).
4. Atomic variables (`AtomicInteger`, `AtomicReference`).
5. Volatile (visibility only, not atomicity for compound actions).

---

### 2.6 Synchronization

#### `synchronized` instance method (locks on `this`)
```java
public synchronized void increment() { count++; }
```

#### `synchronized` static method (locks on `Class.class`)
```java
public static synchronized void staticIncrement() { staticCount++; }
```

#### `synchronized` block (fine-grained lock on any object)
```java
private final Object lock = new Object();
public void doSomething() {
    synchronized (lock) {
        // critical section
    }
}
```

**Properties:** mutual exclusion, visibility (happens-before), reentrancy.

---

### 2.7 Explicit Locks (`java.util.concurrent.locks`)

```java
ReentrantLock lock = new ReentrantLock();
lock.lock();
try {
    // critical section
} finally {
    lock.unlock();  // always unlock in finally
}
```

**Advantages over `synchronized`:** try-lock, timed-lock, interruptible lock, fairness policy, multiple condition variables.

---

### 2.8 Thread Communication – `wait()` / `notify()` / `notifyAll()`

Must be called from a synchronized context.

```java
synchronized (queue) {
    while (queue.isEmpty()) {
        queue.wait(); // releases lock, waits
    }
    Object item = queue.remove();
    queue.notifyAll(); // wakes waiting threads
}
```

**Producer-Consumer classic example:** one thread waits on empty queue, producer adds item and notifies.


---

### 2.9 Deadlock

**Definition:** Two or more threads are blocked forever, each waiting for a resource held by the other.

**Four necessary conditions (Coffman conditions):** mutual exclusion, hold & wait, no preemption, circular wait.

**Prevention techniques:**
1. Lock ordering (always acquire locks in same global order).
2. Use `tryLock()` with timeout.
3. Avoid nested locks; use `java.util.concurrent` higher-level constructs.
4. Keep critical sections short.

---

### 2.10 `volatile` Keyword

- Guarantees **visibility**: writes are immediately visible to other threads.
- Does **not** guarantee atomicity (e.g., `volatile int i++; ` is not atomic).
- Use for status flags, double-checked locking (with care), and publication.

---

### 2.11 Atomic Classes (`java.util.concurrent.atomic`)

`AtomicInteger`, `AtomicLong`, `AtomicReference`, `AtomicStampedReference`, etc. Use CAS (Compare-And-Swap) for lock-free thread-safe increments.

```java
AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet(); // thread-safe, lock-free
```

---

### 2.12 `ThreadLocal`

Provides thread-confined variables; each thread has its own copy. Useful for per-thread context (e.g., `SimpleDateFormat`, `Random`, DB connection, user session).

```java
private static final ThreadLocal<SimpleDateFormat> sdf =
    ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
```
**Caution:** Remove in thread pools (`remove()`) to avoid memory leaks.

---

### 2.13 Concurrent Collections

| Collection                                                                                                 | Use Case                                                       |
|------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------|
| `ConcurrentHashMap`                                                                                        | High-concurrency map; lock-stripping; no locking on reads.     |
| `CopyOnWriteArrayList`                                                                                     | Read-heavy, write-rare list; immutable snapshot on each write. |
| `CopyOnWriteArraySet`                                                                                      | Set backed by `CopyOnWriteArrayList`.                          |
| `BlockingQueue` (`ArrayBlockingQueue`, `LinkedBlockingQueue`, `PriorityBlockingQueue`, `SynchronousQueue`) | Producer-consumer; blocks on full/empty.                       |
| `ConcurrentLinkedQueue`                                                                                    | Lock-free non-blocking queue.                                  |
| `ConcurrentSkipListMap` / `ConcurrentSkipListSet`                                                          | Concurrent sorted map/set.                                     |


---

### 2.14 Executor Framework

**Interfaces:** `Executor`, `ExecutorService`, `ScheduledExecutorService`.

**Common factories (`Executors`):**
- `newFixedThreadPool(n)` – fixed number of threads; unbounded queue.
- `newCachedThreadPool()` – creates threads as needed; reuses idle ones (60s keep-alive).
- `newSingleThreadExecutor()` – one worker; tasks run sequentially.
- `newScheduledThreadPool(n)` – delayed/periodic execution.

**Submitting tasks:**
```java
ExecutorService executor = Executors.newFixedThreadPool(4);
Future<String> future = executor.submit(() -> "result");
executor.shutdown();
executor.awaitTermination(60, TimeUnit.SECONDS);
```

**`ThreadPoolExecutor`** (for full control):
```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
    2, 4, 60L, TimeUnit.SECONDS,
    new ArrayBlockingQueue<>(10),
    Executors.defaultThreadFactory(),
    new ThreadPoolExecutor.CallerRunsPolicy()
);
```

---

### 2.15 Synchronizers (`java.util.concurrent`)

| Synchronizer     | Purpose                                                                       |
|------------------|-------------------------------------------------------------------------------|
| `CountDownLatch` | One or more threads wait until a set of operations complete. Cannot be reset. |
| `CyclicBarrier`  | A group of threads wait at a barrier point; can be reused.                    |
| `Semaphore`      | Limits number of concurrent accesses to a resource (counting).                |
| `Exchanger`      | Two threads swap data at a synchronization point.                             |
| `Phaser`         | More flexible reusable barrier with phase advancement.                        |

---

### 2.16 CompletableFuture (Async Programming)

```java
CompletableFuture.supplyAsync(() -> fetchData())
    .thenApply(data -> process(data))
    .thenAccept(result -> save(result))
    .exceptionally(ex -> handle(ex));
```

**Key methods:** `supplyAsync`, `runAsync`, `thenApply`, `thenCompose`, `thenCombine`, `allOf`, `anyOf`, `exceptionally`, `handle`, `get()`.

**Executors:** Use an explicit `Executor` instead of the common ForkJoinPool for blocking calls.

---

### 2.17 Fork/Join Framework

Designed for recursive divide-and-conquer tasks (e.g., parallel sort, array sum).

```java
RecursiveTask<Integer> task = new ForkJoinTask() {
    protected Integer compute() {
        if (small enough) return directCompute();
        // split into subtasks, fork(), join(), combine results
    }
};
ForkJoinPool.commonPool().invoke(task);
```

---

### 2.18 Java Memory Model & Happens-Before

**Happens-Before guarantees** (visibility & ordering without explicit synchronization):
1. Program order rule (actions in a thread happen-before subsequent actions in same thread).
2. Monitor lock rule (unlock happens-before subsequent lock on same monitor).
3. Volatile variable rule (write happens-before subsequent read).
4. Thread start rule (`Thread.start()` happens-before actions in the started thread).
5. Thread termination rule (all actions in a thread happen-before `Thread.isAlive()` returns false / `join()` returns).
6. Interruption rule.
7. Finalizer rules.
8. Transitivity.


---

## 3. Implementation Plan (Mapped to Demo Stubs)

### Phase 1 – Thread Basics (`ThreadBasicsDemo.java`)
1. Create a class extending `Thread`; override `run()`; call `start()`.
2. Create a `Runnable` lambda; pass to `new Thread()`.
3. Demonstrate thread lifecycle states via `getState()`.
4. Show daemon thread vs user thread (JVM exit behaviour).
5. Show thread priority setting.
6. Implement a simple race condition (unsynchronized counter) and fix it with `synchronized`.

### Phase 2 – Executor Framework (`ExecutorServiceDemo.java`)
1. Replace raw `new Thread()` with `Executors.newFixedThreadPool(4)`.
2. Submit `Runnable` and `Callable` tasks; retrieve results via `Future`.
3. Demonstrate `shutdown()` vs `shutdownNow()`.
4. Configure a `ThreadPoolExecutor` with a bounded queue and `CallerRunsPolicy`.
5. Use `ScheduledExecutorService` for fixed-delay and fixed-rate tasks.
6. Implement producer-consumer using `ArrayBlockingQueue` and worker threads.

### Phase 3 – Synchronization & Communication
1. `synchronized` block vs method vs static method.
2. `ReentrantLock` with `tryLock()` and fairness.
3. `wait()` / `notifyAll()` producer-consumer.
4. `CountDownLatch` (wait for N workers).
5. `CyclicBarrier` (threads wait at common point).
6. `Semaphore` (limit concurrent DB connections).
7. `AtomicInteger` lock-free counter vs `synchronized` counter.
8. `ThreadLocal` for per-thread `SimpleDateFormat`.

### Phase 4 – Concurrent Collections & CompletableFuture (`CompletableFutureDemo.java`)
1. `ConcurrentHashMap` putIfAbsent/compute under concurrent load.
2. `CopyOnWriteArrayList` iteration while modifying.
3. `BlockingQueue` producer-consumer.
4. `CompletableFuture.supplyAsync()` / `runAsync()` chains.
5. `thenApply`, `thenCompose`, `thenCombine`, `allOf`, `anyOf`.
6. Exception handling with `exceptionally` and `handle`.
7. Supply a custom `Executor` to avoid blocking the common ForkJoinPool.

### Phase 5 – Fork/Join & Advanced
1. Recursive sum using `RecursiveTask` and `ForkJoinPool`.
2. Work-stealing concept explanation.

### Phase 6 – Review
1. Re-read Java Memory Model happens-before rules.
2. Solve all 30 interview questions below without looking at answers first.
3. Write a mini-project: multi-threaded file downloader or concurrent cache.


---

## 4. 30 Java Threading Interview Questions & Answers

### Q1. What is the difference between a process and a thread?
**A:** A process is an independent program in execution with its own memory space. A thread is a lightweight unit of execution within a process; threads share the process's heap and method area but have their own stack. Context switching between threads is cheaper than between processes.

### Q2. How many ways can you create a thread in Java?
**A:** Four common ways:
1. Extend `java.lang.Thread`.
2. Implement `java.lang.Runnable`.
3. Implement `java.util.concurrent.Callable` with `FutureTask`.
4. Use `ExecutorService` / thread pool.

### Q3. What is the difference between `start()` and `run()`?
**A:** `start()` creates a new thread and calls `run()` in that new thread. Calling `run()` directly executes it in the current thread (no new thread is created).

### Q4. Can we start a thread twice?
**A:** No. Calling `start()` on an already started thread throws `IllegalThreadStateException`.

### Q5. What are the thread states in Java?
**A:** `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING`, `TERMINATED`.

### Q6. What is a daemon thread? When does the JVM exit?

**A:** Daemon threads are service threads (e.g., GC). The JVM exits when only daemon threads remain; user threads keep the JVM alive.

### Q7. What is the default thread priority?

**A:** `Thread.NORM_PRIORITY` (5). Range is `MIN_PRIORITY` (1) to `MAX_PRIORITY` (10).

### Q8. What is a race condition?
**A:** A race condition occurs when two or more threads access shared data concurrently and at least one modifies it, making the outcome depend on thread timing.

### Q9. What is the difference between `synchronized` method and `synchronized` block?
**A:** A synchronized instance method locks on `this`; a static synchronized method locks on the class object. A synchronized block lets you choose any object as the lock and provides finer-grained locking.

### Q10. Is `synchronized` reentrant?
**A:** Yes. A thread holding a lock can re-enter the same synchronized block/method on the same monitor without blocking.

### Q11. What is the difference between `wait()` and `sleep()`?
|                 | `wait()`                                       | `sleep()`                 |
|-----------------|------------------------------------------------|---------------------------|
| Class           | `Object`                                       | `Thread`                  |
| Lock            | Releases the lock                              | Does not release the lock |
| Must be in sync | Yes                                            | No                        |
| Woken by        | `notify()`/`notifyAll()` / interrupt / timeout | Timeout / interrupt       |

### Q12. Why must `wait()`/`notify()` be called from a synchronized block?
**A:** To ensure the thread owns the monitor before releasing it (`wait`) or before changing state and waking others (`notify`). Otherwise `IllegalMonitorStateException` is thrown.

### Q13. What is `notify()` vs `notifyAll()`?
**A:** `notify()` wakes a single waiting thread (choice is arbitrary); `notifyAll()` wakes all waiting threads. Use `notifyAll()` in most cases to avoid missed signals.

### Q14. What is deadlock? How do you prevent it?
**A:** Deadlock is when threads wait forever for resources held by each other. Prevention: consistent lock ordering, `tryLock()` with timeout, avoid nested locks, keep critical sections short.

### Q15. What is `volatile` in Java?
**A:** `volatile` guarantees visibility of variable writes across threads and prevents instruction reordering around the volatile access. It does **not** make compound actions (e.g., `i++`) atomic.

### Q16. Difference between `volatile` and `atomic`?
**A:** `volatile` = visibility only. `AtomicInteger` etc. = visibility + atomicity via CAS (Compare-And-Swap) for compound operations.

### Q17. What is `ThreadLocal`? When to use it? Risk in thread pools?
**A:** `ThreadLocal` gives each thread its own copy of a variable. Use for per-thread context (e.g., `SimpleDateFormat`, `Random`). Risk: in thread pools, threads are reused, so values can leak between tasks unless `remove()` is called.

### Q18. What is `ConcurrentHashMap` and how does it differ from `Collections.synchronizedMap(new HashMap<>())`?
**A:** `ConcurrentHashMap` uses lock-striping (or CAS at bucket level in Java 8+) for high concurrency; reads are typically lock-free. `Collections.synchronizedMap` locks the entire map on every operation, causing contention.

### Q19. What is `CopyOnWriteArrayList`?
**A:** A thread-safe list where each write creates a fresh copy of the underlying array. Good for read-heavy, write-rare scenarios. Iterators are immutable and do not throw `ConcurrentModificationException`.

### Q20. What is `BlockingQueue`? Name implementations.
**A:** A queue that blocks when retrieving from an empty queue or adding to a full queue. Implementations: `ArrayBlockingQueue`, `LinkedBlockingQueue`, `PriorityBlockingQueue`, `SynchronousQueue`, `DelayQueue`, `LinkedTransferQueue`.

### Q21. What is the Executor framework?
**A:** A high-level API (`Executor`, `ExecutorService`, `ScheduledExecutorService`) that separates task submission from thread creation and management. It provides thread pools, task scheduling, and lifecycle control (`shutdown`, `awaitTermination`).

### Q22. Difference between `submit()` and `execute()`?
**A:** `execute(Runnable)` (from `Executor`) returns void and cannot retrieve results or check exceptions easily. `submit(Runnable/Callable)` (from `ExecutorService`) returns a `Future` that lets you get results and check completion/exceptions.

### Q23. What is `Future`? What is `FutureTask`?
**A:** `Future` represents the result of an asynchronous computation. `FutureTask` is a concrete implementation that implements both `Future` and `Runnable`, so it can be passed to a `Thread` or `ExecutorService`.

### Q24. Difference between `shutdown()` and `shutdownNow()`?
**A:** `shutdown()` stops accepting new tasks but completes already-queued tasks. `shutdownNow()` attempts to stop running tasks via `interrupt()` and returns the list of never-started queued tasks.

### Q25. What is `CompletableFuture`?
**A:** Introduced in Java 8, it represents an asynchronous result and supports functional chaining (`thenApply`, `thenCompose`, `thenCombine`), exception handling (`exceptionally`, `handle`), and combining multiple futures (`allOf`, `anyOf`).

### Q26. What is the difference between `thenApply` and `thenCompose`?
**A:** `thenApply` transforms the result synchronously. `thenCompose` (like flatMap) chains another asynchronous stage that returns a `CompletableFuture`, flattening nested futures.

### Q27. What is the Fork/Join framework?
**A:** A Java 7 framework for recursive divide-and-conquer tasks using a work-stealing algorithm. Core classes: `ForkJoinPool`, `RecursiveAction` (no result), `RecursiveTask<V>` (returns result).

### Q28. What is `CountDownLatch` vs `CyclicBarrier`?
**A:** `CountDownLatch`: one or more threads wait for a count to reach zero; cannot be reset. `CyclicBarrier`: a fixed number of threads wait at a barrier and then proceed; can be reused after tripping.




### Q29. What is `Semaphore`?
**A:** A counting semaphore maintains a set of permits. `acquire()` blocks if no permits are available; `release()` returns a permit. Used to limit access to a finite resource pool (e.g., DB connections).

### Q30. What are the happens-before rules in the Java Memory Model?
**A:** Key rules include: program order, monitor lock (unlock-before-lock), volatile write-before-read, thread start, thread termination/interruption, and transitivity. These guarantee visibility and ordering without explicit synchronization in certain patterns.

---

## 5. Quick Reference Cheat Sheet

| Need                         | Use                                                    |
|------------------------------|--------------------------------------------------------|
| Run task in new thread       | `new Thread(task).start()`                             |
| Return value from thread     | `Callable` + `FutureTask` / `ExecutorService.submit()` |
| Run many tasks concurrently  | `Executors.newFixedThreadPool(n)`                      |
| Delayed/periodic task        | `ScheduledExecutorService`                             |
| Protect shared mutable state | `synchronized`, `ReentrantLock`, or `Atomic*`          |
| Wait for condition           | `wait()` / `notifyAll()` or `Condition`                |
| Coordinate N threads         | `CountDownLatch` / `CyclicBarrier`                     |
| Limit concurrent access      | `Semaphore`                                            |
| High-concurrency map         | `ConcurrentHashMap`                                    |
| Read-heavy list              | `CopyOnWriteArrayList`                                 |
| Async pipeline               | `CompletableFuture`                                    |
| Divide-and-conquer           | `ForkJoinPool`                                         |

---

*Update this file as you complete each phase. Add code snippets from the demo classes here once implemented.*
