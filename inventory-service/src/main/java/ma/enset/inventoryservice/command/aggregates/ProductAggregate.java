package ma.enset.inventoryservice.command.aggregates;

import ma.enset.inventoryservice.command.commands.CreateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStateCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStockCommand;
import ma.enset.inventoryservice.enums.ProductState;
import ma.enset.inventoryservice.events.ProductCreatedEvent;
import ma.enset.inventoryservice.events.ProductStateUpdatedEvent;
import ma.enset.inventoryservice.events.ProductStockUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class ProductAggregate {
    @AggregateIdentifier
    private String id;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;

    public ProductAggregate() {
    }

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        if (command.getPrice() <= 0)
            throw new IllegalArgumentException("Le prix doit être positif");
        if (command.getQuantity() < 0)
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductState state = command.getQuantity() > 0 ? ProductState.DISPONIBLE : ProductState.RUPTURE;
        AggregateLifecycle.apply(new ProductCreatedEvent(command.getId(), command.getName(), command.getPrice(),
                command.getQuantity(), state, command.getCategoryId()));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.price = event.getPrice();
        this.quantity = event.getQuantity();
        this.state = event.getState();
        this.categoryId = event.getCategoryId();
    }

    @CommandHandler
    public void handle(UpdateProductStockCommand command) {
        if (state == ProductState.ABANDON)
            throw new IllegalStateException("Produit abandonné");
        if (command.getQuantity() < 0)
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        ProductState newState = command.getQuantity() > 0 ? ProductState.DISPONIBLE : ProductState.RUPTURE;
        AggregateLifecycle.apply(new ProductStockUpdatedEvent(command.getId(), command.getQuantity(), newState));
    }

    @EventSourcingHandler
    public void on(ProductStockUpdatedEvent event) {
        this.quantity = event.getQuantity();
        this.state = event.getState();
    }

    @CommandHandler
    public void handle(UpdateProductStateCommand command) {
        if (command.getState() == state)
            throw new IllegalStateException("Le produit est déjà " + state);
        AggregateLifecycle.apply(new ProductStateUpdatedEvent(command.getId(), command.getState()));
    }

    @EventSourcingHandler
    public void on(ProductStateUpdatedEvent event) {
        this.state = event.getState();
    }
}
