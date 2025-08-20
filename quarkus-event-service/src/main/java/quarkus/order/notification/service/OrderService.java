package quarkus.order.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.DeliveryOptions;
import io.vertx.core.eventbus.EventBus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import quarkus.order.notification.model.Order;
import quarkus.order.notification.model.OutboxEvent;

import java.time.Instant;
import java.util.Map;

@ApplicationScoped
public class OrderService {

    @Inject
    Vertx vertx;
    @Inject 
    ObjectMapper mapper;
    @Inject
    NotificationService notificationService;

    public Order createOrder(String productName) {
        Order order = new Order();
        order.productName = productName;
        order.status = "NOTIFY_PENDING";
        order.persist();

        OutboxEvent ev = new OutboxEvent();
        ev.type = "order.created";
        ev.orderId = order.id.toString();
        ev.payload = json(Map.of("orderId", ev.orderId, "productName", productName));
        ev.status = "PENDING";
        ev.attempts = 0;
        ev.nextTryAt = Instant.now();
        ev.persist();

        dispatch(ev);
        return order;
    }

    public Order get(String id) {
        return Order.findById(id);
    }

    // Dispatch to event bus
    public void dispatch(OutboxEvent ev) {
        EventBus bus = vertx.eventBus();
        DeliveryOptions opts = new DeliveryOptions().setSendTimeout(3000);

        bus.<String>request(ev.type, ev.payload, opts, ar -> {
            if (ar.succeeded()) {
                // Correctly update Mongo Panache
                OutboxEvent evInDb = OutboxEvent.findById(ev.id);
                if (evInDb != null) {
                    evInDb.status = "ACKED";
                    evInDb.lastError = null;
                    evInDb.update(); // persist change
                }

                Order o = Order.findById(ev.orderId);
                if (o != null) {
                    o.status = "NOTIFIED";
                    o.update();
                }

                System.out.printf("✅ Event %s processed successfully%n", ev.id);
            } else {
                // Retry logic
                OutboxEvent evInDb = OutboxEvent.findById(ev.id);
                if (evInDb != null) {
                    evInDb.status = "PENDING";
                    evInDb.attempts += 1;
                    evInDb.lastError = ar.cause() != null ? ar.cause().toString() : "unknown error";
                    evInDb.nextTryAt = Instant.now().plusSeconds(backoffSeconds(ev.attempts));
                    evInDb.update();
                }

                System.out.printf("⚠️ Event %s failed, will retry%n", ev.id);
            }
        });
    }



    private String json(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private int backoffSeconds(int attempt) {
        return Math.min(60, (int) Math.pow(2, Math.max(0, attempt - 1)));
    }
}
