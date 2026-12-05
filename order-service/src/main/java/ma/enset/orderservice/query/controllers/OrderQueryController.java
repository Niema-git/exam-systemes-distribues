package ma.enset.orderservice.query.controllers;

import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.queries.GetAllOrdersQuery;
import ma.enset.orderservice.query.queries.GetOrderByIdQuery;
import ma.enset.orderservice.query.queries.GetOrdersByCustomerQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/orders")
public class OrderQueryController {
    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<Order>> all() {
        return queryGateway.query(new GetAllOrdersQuery(), ResponseTypes.multipleInstancesOf(Order.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Order> byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.instanceOf(Order.class));
    }

    @GetMapping("/customer/{customerId}")
    public CompletableFuture<List<Order>> byCustomer(@PathVariable String customerId) {
        return queryGateway.query(new GetOrdersByCustomerQuery(customerId), ResponseTypes.multipleInstancesOf(Order.class));
    }
}
