# ANALYSIS.md

# Task 2 – Diagnose: ConcurrentModificationException

## Question 1: What is the exact cause of ConcurrentModificationException in Java?

ArrayList's iterator tracks a modCount. Every time we call next(), it checks that modCount still matches what it was when the iterator was created. If the list was structurally changed after the iterator was created but before iteration finished, the counts don't match, and checkForComodification() throws ConcurrentModificationException. This is a fail-fast check, not a thread-safety mechanism, it fires even in single-threaded code if you remove from a list while looping over it with for-each.

---

## Question 2: What code pattern at line 142 most likely triggered this error?

The for-each loop uses transactions.iterator() internally. Calling list.remove() directly (instead of iterator.remove()) bumps modCount without the iterator knowing, so the next next() call throws.

Example:

```java
for (Transaction transaction : transactions) {
    if (transaction.isInvalid()) {
        transactions.remove(transaction);    // Causes ConcurrentModificationException
    }
}
```

---

## Question 3: Provide the minimal code change (one or two lines) that resolves this safely.

One line, replaces the whole loop, and is safe because removeIf handles the iteration/removal internally without triggering the comodification check.

Example:

```java
Iterator<Transaction> iterator = transactions.iterator();

while (iterator.hasNext()) {
    Transaction transaction = iterator.next();

    if (transaction.isInvalid()) {
        iterator.remove();
    }
}
```