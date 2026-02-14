# Building message queue

## Understanding
- I recently learned about message queue: that is producer send message to a system where it stores the message as queue , and broker gets the message from the queue and send to correct consumer who needs the message.
- And i learned about what if consumer breaks before getting the message , so that we introduced ACK for the message on the queue with status like ( READY, IN-FLIGHT, DONE ) . And about methods like sending back the message to the queue in-spite of consumer broken or to the dead letter queue.

Instead of Spring/Spring boot, Kafka, RabbitMQ ( we are going to build custom implementation with Java ) , with files [ Producer, Consumer, Message, Broker ]

## Order
- **Message**
  - Producer creates it
  - Broker stores & tracks it
  - Consumer processes & Acks it
  - DLQ stores failed messages
- **Broker**
  - Owns the queue
- **Producer**
  - Creates the message
  - Publish the message
- **Consumer**
  - Broker consumes the message
- **Main**

## What we need to have

### Message
- Id
- message_content
- retryCount
- status

### Broker
- message_stream : Queue<Message>
- message_intransist : Map<String,Message>
- deadLetterQueue : Queue<Message>
- Ack : Success, remove from intransist, mark done
- Fail : Failure, increase message retryCount , if retryCount > limit -> DLQ

### Producer
- Set message content
- Publish the message

### Consumer
- Broker consume, with type (string)
- process the message
- Success -> Ack
- Fail -> fail

## Visual Flow
Producer ( set the message ) -> publish -> Broker : message_stream -> Consumer : Broker.consume(need) -> Broker : intransist -> Success -> Fail

## Generate a new Java Project
- Create 4 files : Message, Producer, Consumer, Broker

## Message
- int id
- string messageContent
- enum message status
- int retry count
- constructor, get and set

## Broker
- Receive message from producer
- Store them in queue
- Give message to consumer
- Change the message status to IN-FLIGHT
- Handle ACK/Failure
- Move failed messages to:
  - Retry
  - Dead Letter Queue
