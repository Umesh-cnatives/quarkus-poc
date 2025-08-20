# Quarkus Order Notification Service

## Overview

This service implements a simple **Order Notification System** using **Quarkus**, **MongoDB Panache**, and **Vert.x EventBus**.  

It follows an **Outbox pattern** for guaranteed event delivery:

1. When an order is created via the service, an **OutboxEvent** is persisted in MongoDB.  
2. The **NotificationService** listens to `order.created` events on the EventBus.  
3. Events are dispatched and retried until the consumer successfully processes the message.  
4. Once the consumer processes the event, the status is updated to `ACKED` → retries stop.  

---

## Features

- **Event-driven order notification**  
- **Outbox pattern with MongoDB**  
- **Retry with exponential backoff** until consumer successfully acknowledges  
- **Persistent state** ensures no message is lost, even if service restarts  

---

## Database Schema (MongoDB)

**Collection:** `outboxevent`

| Field       | Type           | Description |
|------------|----------------|------------|
| _id        | ObjectId       | Auto-generated Mongo ID |
| orderId    | String         | ID of the order |
| type       | String         | Event type (e.g., `order.created`) |
| payload    | JSON String    | Event payload containing order data |
| status     | String         | PENDING / ACKED |
| attempts   | Integer        | Number of retry attempts |
| nextTryAt  | DateTime       | When to retry next |
| lastError  | String         | Error message if dispatch failed |

**Collection:** `order`

| Field       | Type     | Description |
|------------|----------|------------|
| _id         | ObjectId | Order ID |
| productName | String   | Product name |
| status      | String   | Order status (NOTIFY_PENDING / NOTIFIED) |

---

## Event Flow

1. Client calls **OrderService.createOrder(productName)**  
2. Order is persisted in MongoDB (`status = NOTIFY_PENDING`)  
3. OutboxEvent is created (`status = PENDING`)  
4. EventBus dispatch sends `order.created` event  
5. **NotificationService** consumes the event, prints logs, simulates sending email  
6. On successful processing, **OutboxEvent.status = ACKED** and **Order.status = NOTIFIED**  
7. If delivery fails, OutboxEvent remains **PENDING** and will retry according to backoff  

**Retry mechanism:**  
- Exponential backoff: 2^attempts seconds (max 60s)  
- Only PENDING events whose `nextTryAt <= now` are retried  
- Stops retries after successful processing  

---

## Run Instructions

### Prerequisites

- Java 17+  
- Maven 3.8+  
- MongoDB running locally on default port 27017  

---

### Clone & Build

```bash
git clone <repository-url>
cd quarkus-order-notification
mvn clean install

### Run in Dev Mode
```bash
mvn quarkus:dev

###  Expected logs on startup:

Notification consumer ready on 'order.created'
quarkus-order-notification 1.0.0 started on JVM

Test the Service
Call Create Order REST endpoint
curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"productName": "Sample Product"}'

###  Check terminal logs
📧 Email sent for order <orderId> (Sample Product)
✅ Event<eventId> processed successfully

### Verify MongoDB
mongo
use quarkus-order-notification
db.outboxevent.find().pretty()
db.order.find().pretty()


###  OutboxEvent status should now be ACKED

Order status should be NOTIFIED

### Retry Behavior

If NotificationService fails to process the event (e.g., exception occurs), the OutboxEvent remains PENDING.

Scheduler / retry loop will attempt again based on nextTryAt and exponential backoff.

Retries continue until the consumer successfully processes the event.

###  Components
|Component          |	Responsibility|
|-------------------|----------------  |
|OrderService       |	Create orders, generate OutboxEvent, dispatch events|
|NotificationService|	Listen for EventBus messages, process order notifications, ACK events|
|OutboxEven|t	    |Persist event metadata, status, retry information|
|Order              |	Persist order details and status|
|Scheduler(optional)|	Retry pending events every 5s or configured interval|

### Notes

EventBus delivery timeout: 3 seconds (configurable in DeliveryOptions)

Exponential backoff caps at 60 seconds

Service is safe for restarts because OutboxEvents are persisted in MongoDB