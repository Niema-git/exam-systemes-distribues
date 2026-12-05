package ma.enset.customerservice.command.controllers;

import ma.enset.customerservice.command.commands.CreateCustomerCommand;
import ma.enset.customerservice.command.commands.UpdateCustomerCommand;
import ma.enset.customerservice.command.dtos.CustomerRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/customers")
public class CustomerCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public CustomerCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new CreateCustomerCommand(UUID.randomUUID().toString(),
                request.name(), request.address(), request.email(), request.phone()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody CustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(id,
                request.name(), request.address(), request.email(), request.phone()));
    }

    @GetMapping("/events/{id}")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(e -> (Object) e.getPayload()).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handle(Exception exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
