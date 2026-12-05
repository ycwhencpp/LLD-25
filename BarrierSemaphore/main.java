package BarrierSemaphore;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class main {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        SemaphoreBarrier semaphoreBarrier = new SemaphoreBarrier();
        for(int i=0; i<5; i++){
            int taskId = i;
            executor.submit(()->{
                try {
                    System.out.println("starting service : " +  taskId);
                    // Thread.sleep(1000);
                    semaphoreBarrier.await();

                    System.out.println("awaited for some time now resuming :" + taskId);
                    // Thread.sleep(1000);
                    semaphoreBarrier.await();

                    System.out.println("executed all tasks");
                } catch (Exception e) {
                    // TODO: handle exception
                }
                

            });
        }

        executor.shutdown();
    }

}

class SemaphoreBarrier{
    public final int THREAD_COUNT = 5;
    public int count = 5;
    
    final Semaphore  mutex = new Semaphore(1);
    final Semaphore barrier = new Semaphore(0);

    public void await(){
        try {
            mutex.acquire();
            count--;
            if(count == 0){
                barrier.release(THREAD_COUNT -1);
                count = THREAD_COUNT;
                mutex.release();
            } else {
                mutex.release();
                barrier.acquire();
            }
        } catch (Exception e) {
            // TODO: handle exception
            System.out.println(e);
        }
    }
}