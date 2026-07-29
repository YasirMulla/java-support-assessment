public class BankStatementBatchProcessor {

    // FIX: Replace int with AtomicInteger because processedCount is updated by
    // multiple threads. AtomicInteger provides atomic operations and prevents
    // race conditions during concurrent increments.
    private AtomicInteger processedCount = new AtomicInteger(0);

    public void process(List<StatementRecord> records) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (StatementRecord record : records) {
            executor.submit(() -> {
                processRecord(record);

                // FIX: incrementAndGet() performs the increment atomically,
                // preventing lost updates from concurrent threads.
                processedCount.incrementAndGet();
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.MINUTES);
    }

    public int getProcessedCount() {

        // FIX: Retrieve the current counter value using AtomicInteger.get().
        return processedCount.get();
    }
}