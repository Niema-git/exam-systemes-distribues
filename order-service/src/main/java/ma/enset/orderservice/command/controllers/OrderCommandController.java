package ma.enset.orderservice.command.controllers;

import ma.enset.orderservice.command.commands.CreateOrderCommand;
import ma.enset.orderservice.command.commands.UpdateOrderStatusCommand;
import ma.enset.orderservice.command.dtos.OrderRequestDTO;
import ma.enset.orderservice.enums.OrderStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/orders")
public class OrderCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public OrderCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> create(@RequestBody OrderRequestDTO request) {
        return commandGateway.send(new CreateOrderCommand(UUID.randomUUID().toString(), request.customerId(),
                request.deliveryDate(), request.deliveryAddress(), request.lines()));
    }

    @PutMapping("/{id}/status/{status}")
    public CompletableFuture<Void> updateStatus(@PathVariable String id, @PathVariable OrderStatus status) {
        return commandGateway.send(new UpdateOrderStatusCommand(id, status));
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
