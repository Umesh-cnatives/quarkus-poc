package quarkus.order.notification;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.order.notification.model.Order;
import quarkus.order.notification.service.OrderService;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject 
    OrderService service;

    @POST
    public Response create(Order body) {
        if (body == null || body.productName == null || body.productName.isBlank()) {
            throw new BadRequestException("productName required");
        }
        Order order = service.createOrder(body.productName);
        return Response.ok(order).build();
    }

    @GET
    @Path("/{id}")
    public Order get(@PathParam("id") String id) {
        return service.get(id);
    }
}
