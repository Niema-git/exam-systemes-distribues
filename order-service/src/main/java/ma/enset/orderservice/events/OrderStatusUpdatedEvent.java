package ma.enset.orderservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.orderservice.enums.OrderStatus;

@Getter @AllArgsConstructor @NoArgsConstructor
public class OrderStatusUpdatedEvent {
    private String id;
    private OrderStatus status;
}
