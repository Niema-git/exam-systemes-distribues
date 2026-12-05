package ma.enset.orderservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.orderservice.events.OrderLineData;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.Date;
import java.util.List;

@Getter @AllArgsConstructor @NoArgsConstructor
public class CreateOrderCommand {
    @TargetAggregateIdentifier
    private String id;
    private String customerId;
    private Date deliveryDate;
    private String deliveryAddress;
    private List<OrderLineData> lines;
}
