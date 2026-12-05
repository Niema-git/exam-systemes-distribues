package ma.enset.orderservice.query.handlers;

import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderStatusUpdatedEvent;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class OrderEventHandler {
    private final OrderRepository orderRepository;

    public OrderEventHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        Order order = Order.builder()
                .id(event.getId())
                .customerId(event.getCustomerId())
                .orderDate(event.getOrderDate())
                .deliveryDate(event.getDeliveryDate())
                .deliveryAddress(event.getDeliveryAddress())
                .status(event.getStatus())
                .build();
        event.getLines().forEach(line -> order.getLines().add(OrderLine.builder()
                .productId(line.getProductId())
                .quantity(line.getQuantity())
                .unitPrice(line.getUnitPrice())
                .discount(line.getDiscount())
                .order(order)
                .build()));
        orderRepository.save(order);
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        Order order = orderRepository.findById(event.getId()).orElseThrow();
        order.setStatus(event.getStatus());
        orderRepository.save(order);
    }
}
