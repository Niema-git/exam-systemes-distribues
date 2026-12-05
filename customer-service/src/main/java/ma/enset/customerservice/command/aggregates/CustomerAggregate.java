package ma.enset.customerservice.command.aggregates;

import ma.enset.customerservice.command.commands.CreateCustomerCommand;
import ma.enset.customerservice.command.commands.UpdateCustomerCommand;
import ma.enset.customerservice.events.CustomerCreatedEvent;
import ma.enset.customerservice.events.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;

    public CustomerAggregate() {
    }

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.getName() == null || command.getName().isBlank())
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        if (command.getEmail() == null || !command.getEmail().contains("@"))
            throw new IllegalArgumentException("Email invalide");
        AggregateLifecycle.apply(new CustomerCreatedEvent(command.getId(), command.getName(),
                command.getAddress(), command.getEmail(), command.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        if (command.getEmail() == null || !command.getEmail().contains("@"))
            throw new IllegalArgumentException("Email invalide");
        AggregateLifecycle.apply(new CustomerUpdatedEvent(command.getId(), command.getName(),
                command.getAddress(), command.getEmail(), command.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }
}
