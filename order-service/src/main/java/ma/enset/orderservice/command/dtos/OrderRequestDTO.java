package ma.enset.orderservice.command.dtos;

import ma.enset.orderservice.events.OrderLineData;

import java.util.Date;
import java.util.List;

public record OrderRequestDTO(String customerId, Date deliveryDate, String deliveryAddress, List<OrderLineData> lines) {
}
