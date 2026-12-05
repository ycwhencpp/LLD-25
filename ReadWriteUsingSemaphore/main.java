package ReadWriteUsingSemaphore;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class main {
    public static void main(String[] args) {
        ReadWriteLockUsingSemaphore readWriteLock = new ReadWriteLockUsingSemaphore();

        Thread readerThread = new Thread(()->{
            try {
                System.out.println("reader from main trying to acquire lock from 1 ");
                readWriteLock.lockRead();
                // System.out.println("meeeeeowwww isnide i am  from 1");
                readWriteLock.unlockRead();
            } catch (Exception e) {
                // TODO: handle exception
                Thread.currentThread().interrupt();
            }
            
        });
        Thread readerThread2 = new Thread(()->{
            try{
                System.out.println("reader from main trying to acquire lock from 2");
                readWriteLock.lockRead();
                // System.out.println("meeeeeowwww isnide i am from 2");
                readWriteLock.unlockRead();
            } catch (Exception e) {
                // TODO: handle exception
                Thread.currentThread().interrupt();
            }
        });
        Thread writerThread = new Thread(()->{
            try{
                System.out.println("writer from main trying to acquire lock from 1");
                readWriteLock.lockWrite();
                // System.out.println("wufffff isnide i am from 1");
                readWriteLock.unlockWrite();
            } catch (Exception e) {
                // TODO: handle exception
                Thread.currentThread().interrupt();
            }
        });
        try {
            writerThread.start();
                    readerThread.start();
                    // Thread.sleep(200);
        readerThread2.start();

        } catch (Exception e) {
            // TODO: handle exception
        }


    }
}

class ReadWriteLockUsingSemaphore{
    /**
     * 2 semaphore 1 write and normal threads 
     * so before going into function try to get permit if permit is 0 then write is happening , on write completin put back permit ,
     * so multiple read 1 write 
     */

    Semaphore writeMutex = new Semaphore(1);
    Semaphore readMutex = new Semaphore(1);
    int readerCount = 0;

    public void lockRead(){
        try {
            readMutex.acquire();

            readerCount++;
            if(readerCount == 1){
                writeMutex.acquire();
            }
            System.out.println("reader critical section -----");

            readMutex.release();
        } catch (Exception e) {
            // TODO: handle exception
        }
        

    }

    public void unlockRead(){
        try {
            readMutex.acquire();
            readerCount--;
             System.out.println("leaving read lock ");

            if(readerCount == 0){
                writeMutex.release();
            }
            readMutex.release();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public void lockWrite(){
        try {
            writeMutex.acquire();
            System.out.println("writing critical section ");
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public void unlockWrite(){
        try {
            System.out.println("leavinf write lock");

            writeMutex.release();
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

}