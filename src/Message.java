public class Message {
    private int id;
    private final String messageContent;
    private MessageStatus status;
    // Current retry count state
    private int retryCount;

    public Message(String messageContent){
        this.messageContent = messageContent;
        this.status = MessageStatus.READY;
        this.retryCount = 0;
    }

    public void setId(int id){
        this.id = id;
    }

    public void setStatus(MessageStatus status){
        this.status = status;
    }

    public void incrementRetry(){
        this.retryCount++;
    }

    public int getId(){
        return id;
    }

    public String getMessageContent(){
        return messageContent;
    }

    public MessageStatus getStatus(){
        return status;
    }

    public int getRetryCount(){
        return retryCount;
    }

    @Override
    public String toString(){
        return "Message {id=" + id + ", message_content =" + messageContent + '\'' + ", Status = "+ status + ", retryCount ="+ retryCount + '}';
    }
}
