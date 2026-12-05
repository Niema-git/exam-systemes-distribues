package ma.enset.inventoryservice.command.controllers;

import ma.enset.inventoryservice.command.commands.CreateCategoryCommand;
import ma.enset.inventoryservice.command.commands.CreateProductCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStateCommand;
import ma.enset.inventoryservice.command.commands.UpdateProductStockCommand;
import ma.enset.inventoryservice.command.dtos.CategoryRequestDTO;
import ma.enset.inventoryservice.command.dtos.ProductRequestDTO;
import ma.enset.inventoryservice.enums.ProductState;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands")
public class InventoryCommandController {
    private final CommandGateway commandGateway;

    public InventoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/categories")
    public CompletableFuture<String> createCategory(@RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(UUID.randomUUID().toString(),
                request.name(), request.description()));
    }

    @PostMapping("/products")
    public CompletableFuture<String> createProduct(@RequestBody ProductRequestDTO request) {
        return commandGateway.send(new CreateProductCommand(UUID.randomUUID().toString(),
                request.name(), request.price(), request.quantity(), request.categoryId()));
    }

    @PutMapping("/products/{id}/stock/{quantity}")
    public CompletableFuture<Void> updateStock(@PathVariable String id, @PathVariable int quantity) {
        return commandGateway.send(new UpdateProductStockCommand(id, quantity));
    }

    @PutMapping("/products/{id}/state/{state}")
    public CompletableFuture<Void> updateState(@PathVariable String id, @PathVariable ProductState state) {
        return commandGateway.send(new UpdateProductStateCommand(id, state));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handle(Exception exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
