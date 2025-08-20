package quarkus.order.notification.model;

import io.quarkus.mongodb.panache.PanacheMongoEntity;

public class Order extends PanacheMongoEntity {
    public String productName;
    public String status; // NOTIFY_PENDING, NOTIFIED, FAILED
}
