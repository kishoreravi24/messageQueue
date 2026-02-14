import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Broker{
    private static final int retryCountLimit = 3;
    private AtomicInteger idGenerator = new AtomicInteger(0);

    // Message queue
    Queue<Message> messageQueue = new LinkedBlockingQueue<>();
    Queue<Message> deadLetterQueue = new LinkedBlockingQueue<>();

    // We need to track messages in transit
    // why concurrent hash map : consumer 1 -> Broker.consume(), consumer 2 -> Broker.consume(), consumer 1 -> broker.ack() , consumer 2 -> broker.fail() ( all these operations can happen at same time )
    Map<Integer, Message> messageInTransit = new ConcurrentHashMap<>();

    /*
     * publish -> put the message to the message queue
     * change the status of the message to in-flight
    */
    public void publishMessage(Message message){
        int id = idGenerator.incrementAndGet();
        message.setId(id);


        // put the message
        messageQueue.add(message);

        // change the status
        message.setStatus(MessageStatus.READY);
        System.out.println("Message published successfully: "+ message.getId() + " and its content: "+ message.getMessageContent());
    }


    /*
      * consume -> poll the message from message Queue
      * put the polled message to transit map
     */
    public Message consumeMessage(){
        // Get the message from messageQueue
        // we can consider using take() instead of poll() , take() waits if empty.
        Message currentMessage = messageQueue.poll();
        if(currentMessage == null) return null;

        // put the message in transit map
        messageInTransit.put(currentMessage.getId(), currentMessage);

        // update the status
        currentMessage.setStatus(MessageStatus.IN_FLIGHT);
        System.out.println("Message consumed successfully: "+ currentMessage.getMessageContent());

        return currentMessage;
    }

    /*
      * Ack - consumer will call the ACK, when the processed message is success
     */
    public void messageACK(Message message){
        // Remove message from the transit
        messageInTransit.remove(message.getId());

        // Change the status of the message
        message.setStatus(MessageStatus.DONE);
        System.out.println("Message successfully ACK: "+ message.getId());
    }

    /*
      * Fail - consumer will call the Fail, when the processed message is failed
     */
    public void messageFail(Message message){
        // Remove message from the transit
        messageInTransit.remove(message.getId());

        // Increment the retryCount
        message.incrementRetry();

        int retryCount = message.getRetryCount();
        if(retryCount < retryCountLimit){
            // we can give the message another chance
            message.setStatus(MessageStatus.READY);
            messageQueue.add(message);
            System.out.println("Retrying message: "+ message.getId() + "retry = "+ message.getRetryCount());
        }else{
            // Sorry buddy, go to Dead letter queue
            message.setStatus(MessageStatus.DEAD);
            deadLetterQueue.add(message);
            System.out.println("Moved to DLQ: "+ message.getId());
        }
    }
}
