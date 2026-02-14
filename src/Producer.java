public class Producer {
    private final Broker broker;

    public Producer(Broker broker){
        this.broker = broker;
    }

    public void publish(String messageContent){
        Message message = new Message(messageContent);
        broker.publishMessage(message);
    }
}
