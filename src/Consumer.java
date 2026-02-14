public class Consumer {
    private Broker broker;

    public Consumer(Broker broker){
        this.broker = broker;
    }
    public void consumeMessage(){
        Message message = broker.consumeMessage();
        if(message == null){
            System.out.println("No message to consume");
            return;
        }
        processMessage(message);
    }

    public void processMessage(Message message){
        String content = message.getMessageContent();
        if(content.contains("00")){
            sendAck(message);
        }else{
            sendFail(message);
        }
    }

    public void sendAck(Message message){
        broker.messageACK(message);
    }

    public void sendFail(Message message){
        broker.messageFail(message);
    }
}
