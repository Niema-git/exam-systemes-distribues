package ma.enset.orderservice.command.aggregates;

import ma.enset.orderservice.command.commands.CreateOrderCommand;
import ma.enset.orderservice.command.commands.UpdateOrderStatusCommand;
import ma.enset.orderservice.enums.OrderStatus;
import ma.enset.orderservice.events.OrderCreatedEvent;
import ma.enset.orderservice.events.OrderLineData;
import ma.enset.orderservice.events.OrderStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.Date;
import java.util.List;

@Aggregate
public class OrderAggregate {
    @AggregateIdentifier
    private String id;
    private String customerId;
    private OrderStatus status;
    private List<OrderLineData> lines;

    public OrderAggregate() {
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        if (command.getCustomerId() == null || command.getCustomerId().isBlank())
            throw new IllegalArgumentException("Le client est obligatoire");
        if (command.getLines() == null || command.getLines().isEmpty())
            throw new IllegalArgumentException("La commande doit contenir au moins une ligne");
        for (OrderLineData line : command.getLines()) {
            if (line.getQuantity() <= 0)
                throw new IllegalArgumentException("La quantité doit être positive");
            if (line.getDiscount() < 0 || line.getDiscount() > 100)
                throw new IllegalArgumentException("La remise doit être entre 0 et 100");
        }
        AggregateLifecycle.apply(new OrderCreatedEvent(command.getId(), command.getCustomerId(), new Date(),
                command.getDeliveryDate(), command.getDeliveryAddress(), OrderStatus.CREATED, command.getLines()));
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        this.id = event.getId();
        this.customerId = event.getCustomerId();
        this.status = event.getStatus();
        this.lines = event.getLines();
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command) {
        if (status == OrderStatus.ABANDONED || status == OrderStatus.DELIVERED)
            throw new IllegalStateException("La commande est déjà " + status);
        if (command.getStatus() != OrderStatus.ABANDONED && command.getStatus().ordinal() <= status.ordinal())
            throw new IllegalStateException("Passage de " + status + " à " + command.getStatus() + " impossible");
        AggregateLifecycle.apply(new OrderStatusUpdatedEvent(command.getId(), command.getStatus()));
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }
}
