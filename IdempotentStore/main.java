/**
 * Coding question: Idempotency Key Store

Design and implement an in-memory idempotency key store for an API service.

When a client sends a request with an idempotency key:

key = "abc123"

payloadHash = "h1"

The store should support:

Start(key, payloadHash) -> result

Complete(key, response)

Behavior:

First request for a key should be allowed to proceed.

A duplicate request with the same key while the first is in progress should return “in progress”.

A duplicate request with the same key after completion should return the stored response.



A duplicate request with the same key but a different payload hash should return an error. - done

Keys should expire after a TTL.
 * 
 * 
 */

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class main {

    public static void main(String[] args) throws Exception{
        testConcurrentStart();
    }

    static void testConcurrentStart() throws Exception {
        System.out.println("COncurrent Start ----");
        IdempotencyStore store = new InMemoryIdempotencyStore(Duration.ofSeconds(20));
        int threads = 100;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        
        AtomicInteger started = new AtomicInteger();
        AtomicInteger inProgress = new AtomicInteger();

        List<Future<?>> futures = new ArrayList<>();
        for(int i=0; i<threads; i++){
            futures.add(executor.submit(()->{
                ready.countDown();
                try {
                    start.await();

                    StartResult result =
                        store.start("abc", "h1");

                    if (result.status() == Status.STARTED) {
                        started.incrementAndGet();
                    }

                    if (result.status() == Status.IN_PROGRESS) {
                        inProgress.incrementAndGet();
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }

            }));
        }

        ready.await();
        start.countDown();
        for(Future<?> future: futures){
            future.get();
        }
        System.out.println("Started " + started.get());
        System.out.println("IN PROGRESS " + inProgress.get());

        executor.shutdown();

        
        
    }

}

enum Status {
    STARTED,
    IN_PROGRESS,
    COMPLETED,
    CONFLICT
}

record Response(int statusCode, String body) {}

record StartResult(Status status, Response response) {
    public StartResult(Status status) {
        this(status, null);
    }
}

interface IdempotencyStore {
    StartResult start(String key, String payloadHash);

    /**
     * Marks an in-progress key as completed and stores its response.
     * Throw an exception if the key does not exist, is expired, or cannot be completed.
     */
    void complete(String key, Response response);
}

class InMemoryIdempotencyStore implements IdempotencyStore {
    private final ConcurrentHashMap<String, ApiData> store;
    private final long ttl;

    public InMemoryIdempotencyStore(Duration ttl){
        this.store = new ConcurrentHashMap<>();
        if(ttl == null || ttl.isZero() || ttl.isNegative()){
            throw new IllegalStateException("Invalid TTL");
        }
        this.ttl = ttl.toNanos();
    }

    public StartResult start(String key, String payloadHash) {

        StartResult[] result = new StartResult[1];

        store.compute(key, (k, existing)->{
            if(existing == null || existing.isExpired()){
                result[0] = new StartResult(Status.STARTED);
                return new ApiData(payloadHash, System.nanoTime()+ttl, Status.IN_PROGRESS);
            }
            if(!existing.payloadHash().equals(payloadHash)){
                result[0] = new StartResult(Status.CONFLICT);
                return existing;
            }
            if(existing.status() == Status.COMPLETED){
                result[0] = new StartResult(Status.COMPLETED, existing.response());
                return existing;
            }
            result[0] = new StartResult(Status.IN_PROGRESS);
            return existing;
        });

        return result[0];

        
    }
    public void complete(String key, Response _response) {
        boolean[] status = {false};
        store.computeIfPresent(key,(k, existing)->{
            if(existing.isExpired()){
                return null;
            }
            if(existing.status() == Status.COMPLETED){
                return existing;
            }
            status[0] = true;
            return new ApiData(existing.payloadHash(), existing.expiresAt(), Status.COMPLETED, _response);

        });
        if(!status[0]){
            throw new IllegalStateException("Expired or incorrect key");
        }
        
    }

}


record ApiData(String payloadHash, long expiresAt, Status status , Response response){
    public ApiData(String payloadHash, long expiresAt, Status status){
        this(payloadHash, expiresAt, status, null);
    }
    boolean isExpired(){
        return System.nanoTime() - this.expiresAt >= 0;
    }
}