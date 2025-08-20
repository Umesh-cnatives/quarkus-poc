package quarkus.order.notification.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import quarkus.order.notification.model.OutboxEvent;
import io.quarkus.scheduler.Scheduled;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class OutboxDispatcher {

    @Inject OrderService orderService;

    // Run every 10 seconds to re-dispatch pending or failed events
    @Scheduled(every = "10s")
    void tick() {
        List<OutboxEvent> due = OutboxEvent.list("status in ?1 and nextTryAt <= ?2",
                List.of("PENDING", "SENT"), Instant.now());
        for (OutboxEvent ev : due) {
            orderService.dispatch(ev);
        }
    }
}
