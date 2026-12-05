package ma.enset.orderservice.query.handlers;

import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.queries.GetAllOrdersQuery;
import ma.enset.orderservice.query.queries.GetOrderByIdQuery;
import ma.enset.orderservice.query.queries.GetOrdersByCustomerQuery;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderQueryHandler {
    private final OrderRepository orderRepository;

    public OrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryHandler
    public List<Order> on(GetAllOrdersQuery query) {
        return orderRepository.findAll();
    }

    @QueryHandler
    public Order on(GetOrderByIdQuery query) {
        return orderRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Order> on(GetOrdersByCustomerQuery query) {
        return orderRepository.findByCustomerId(query.getCustomerId());
    }
}
