//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Broker broker = new Broker();
        Producer producer = new Producer(broker);

        producer.publish("Order_001");
        producer.publish("Order_002");
        producer.publish("Order_123");
        producer.publish("Payment_456");
        producer.publish("Order_007");
        producer.publish("Task_999");

        Consumer consumer1 = new Consumer(broker);
        Consumer consumer2 = new Consumer(broker);

        for(int i=0;i<5;i++){
            consumer1.consumeMessage();
            consumer2.consumeMessage();

            try{
                Thread.sleep(300);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}