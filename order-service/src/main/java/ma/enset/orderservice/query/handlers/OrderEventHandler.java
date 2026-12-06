package ma.enset.orderservice.query.handlers;

import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderStatusUpdatedEvent;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderLine;
import ma.enset.orderservice.query.repositories.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class OrderEventHandler {
    public static final String ORDERS_TOPIC = "orders";
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderEventHandler(OrderRepository orderRepository, KafkaTemplate<String, String> kafkaTemplate,
                             ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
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
        List<OrderLine> lines = new ArrayList<>();
        event.getLines().forEach(line -> lines.add(OrderLine.builder()
                .productId(line.getProductId())
                .quantity(line.getQuantity())
                .unitPrice(line.getUnitPrice())
                .discount(line.getDiscount())
                .order(order)
                .build()));
        order.setLines(lines);
        orderRepository.save(order);
        publish(order);
    }

    private void publish(Order order) {
        try {
            String message = objectMapper.writeValueAsString(Map.of(
                    "orderId", order.getId(),
                    "customerId", order.getCustomerId(),
                    "total", order.getTotal(),
                    "date", order.getOrderDate().getTime()));
            kafkaTemplate.send(ORDERS_TOPIC, order.getId(), message);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        Order order = orderRepository.findById(event.getId()).orElseThrow();
        order.setStatus(event.getStatus());
        orderRepository.save(order);
    }
}
