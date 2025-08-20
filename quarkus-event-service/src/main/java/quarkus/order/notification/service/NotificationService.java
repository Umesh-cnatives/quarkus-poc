package quarkus.order.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

@ApplicationScoped
public class NotificationService {

    @Inject 
    Vertx vertx;
    @Inject
    ObjectMapper mapper;


    void onStart(@Observes StartupEvent ev) {
        vertx.eventBus().consumer("order.created", this::handle);
        System.out.println("Notification consumer ready on 'order.created'");
    }

    void handle(Message<String> msg) {
        try {
            JsonNode json = mapper.readTree(msg.body());
            String orderId = json.get("orderId").asText();
            String product = json.get("productName").asText();

            // Simulate sending notification
            System.out.printf("📧 Email sent for order %s (%s)%n", orderId, product);

            // ACK back to EventBus
            msg.reply("OK");
        } catch (Exception e) {
            e.printStackTrace(); // Will cause retry
        }
    }

}
