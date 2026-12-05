package PaymentMessagingQueue;

import java.time.Duration;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

public class main {
    
}

/** The queue exposed an interface similar to:

interface PaymentMessageQueue {
    void submit(PaymentMessage message);
    PaymentMessage receive();
    void ack(String messageId);
}
The basic behavior was:

submit(message) adds a payment message to the queue.

receive() returns the next available message.

Once received, that message should become temporarily invisible to other consumers.

ack(messageId) permanently removes a successfully processed message.

If the message is not acknowledged before its visibility timeout expires, it should become available for delivery again.


#questions
1. what if same msg submitted twice ?
2. 

thought process 
we can have queue and pq as well 
once polled from qeueu add in pq with timeout 
if ack then check in pq and remove (or lazaily using map)
if not before pulling from queue check pq 

now we have 3 DS to maintian 
Queue, PQ, MAP all in sync problem in concurrent env 
use TreeMap might have blocking , and blocking queue 
**/


interface PaymentMessageQueue {
    void submit(PaymentMessage message);
    PaymentMessage receive();
    void ack(String messageId);
}

class InMemoryPaymentMessageQueue implements PaymentMessageQueue{
    private Queue<PaymentMessage> queue;
    private PriorityQueue<TimeoutPaymentMessage> timeoutQueue;
    private HashMap<String, Boolean> ackMap;

    public InMemoryPaymentMessageQueue(){
        this.queue = new LinkedList<>();
        this.timeoutQueue = new PriorityQueue<>(Comparator.comparingLong(TimeoutPaymentMessage::expiresAt));
        this.ackMap = new HashMap<>();
    }

    public void submit(PaymentMessage message){
        synchronized(this){
            this.queue.offer(message);
        }
    }

    public PaymentMessage receive(){
        synchronized(this){
            if(this.queue.isEmpty() && this.timeoutQueue.isEmpty()){
                throw new IllegalStateException("Empty Queue");
            }

            while(!this.timeoutQueue.isEmpty()){
                TimeoutPaymentMessage timeoutMsg = this.timeoutQueue.peek();
                PaymentMessage paymentMessage = timeoutMsg.paymentMessage();
                if(!this.ackMap.containsKey(paymentMessage.idempotentKey())){
                    this.timeoutQueue.poll();
                }
                if(timeoutMsg.isExpired()){
                    this.queue.offer(timeoutMsg.paymentMessage());
                    break;
                }
            }

            PaymentMessage potentialMessage = this.queue.poll();
            this.timeoutQueue.offer(new TimeoutPaymentMessage(potentialMessage, System.nanoTime()+ Duration.ofSeconds(10).toNanos()));
            this.ackMap.put(potentialMessage.idempotentKey(), true);
            return potentialMessage;
            
        }
    }

    public void ack(String messageId) {
        synchronized(this){
            this.ackMap.remove(messageId);
        }
    }

}

record PaymentMessage(String msg, String idempotentKey){
}
record TimeoutPaymentMessage(PaymentMessage paymentMessage, long expiresAt){
    public boolean isExpired(){
        return System.nanoTime() - expiresAt >=0;
    }
}