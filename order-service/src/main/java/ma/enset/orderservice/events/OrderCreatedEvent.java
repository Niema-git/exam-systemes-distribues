package ma.enset.orderservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.orderservice.enums.OrderStatus;

import java.util.Date;
import java.util.List;

@Getter @AllArgsConstructor @NoArgsConstructor
public class OrderCreatedEvent {
    private String id;
    private String customerId;
    private Date orderDate;
    private Date deliveryDate;
    private String deliveryAddress;
    private OrderStatus status;
    private List<OrderLineData> lines;
}
