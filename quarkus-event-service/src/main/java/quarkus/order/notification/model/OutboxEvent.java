package quarkus.order.notification.model;

import io.quarkus.mongodb.panache.PanacheMongoEntity;
import java.time.Instant;

public class OutboxEvent extends PanacheMongoEntity {
    public String type;       // e.g. "order.created"
    public String orderId;
    public String payload;    // JSON payload
    public String status;     // PENDING, SENT, ACKED, FAILED
    public int attempts;
    public Instant nextTryAt;
    public String lastError;
}
