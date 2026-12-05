package ma.enset.orderservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.orderservice.enums.OrderStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor @NoArgsConstructor
public class UpdateOrderStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private OrderStatus status;
}
