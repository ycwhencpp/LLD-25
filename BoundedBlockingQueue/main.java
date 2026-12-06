package BoundedBlockingQueue;

import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class main {
    public static void main(String[] args) {
        BlockingBoundedQueue bbq = new BlockingBoundedQueue(5);
        ExecutorService producerExecutor = Executors.newFixedThreadPool(5);
        producerExecutor.submit(()->{
            for(int i=1; i<=5; i++){
                int task = i;
                // try {
                //     // Thread.sleep(1000);
                // } catch (InterruptedException e) {
                //     // TODO Auto-generated catch block
                //     e.printStackTrace();
                // }
                bbq.enque(task);
            }
        });
        ExecutorService consumerExecutor = Executors.newFixedThreadPool(5);
        consumerExecutor.submit(()->{
            for(int i=1; i<=5; i++){
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                bbq.remove();
            }
        });

        producerExecutor.shutdown();
        consumerExecutor.shutdown();
    }
}

class BlockingBoundedQueue{
    private ConcurrentLinkedDeque<Integer> q;
    private final int MAX;
    private Semaphore producer;
    private Semaphore consumer;

    public BlockingBoundedQueue(int _max){
        this.q = new ConcurrentLinkedDeque<>();
        this.MAX = _max;
        this.producer = new Semaphore(_max);
        this.consumer = new Semaphore(0);
    }

    public void enque(int num){
        try {
            producer.acquire();
            if (producer.availablePermits() == 0) {// q is full producer to wait
                System.out.println("Waiting since queue is full ");
            }

            q.offerFirst(num);
            System.out.println("Adding : " + num);
            consumer.release();

        } catch (Exception e) {
            // TODO: handle exception
        }
       
    }

    public void remove(){
        try {
            consumer.acquire();
            if (consumer.availablePermits() == 0) {
                System.out.println("Waiting since Qeue is Empty");
            }
            int var = q.pollLast();
            System.out.println("removed num : " +  var);

            producer.release();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}
