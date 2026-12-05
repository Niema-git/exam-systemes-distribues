package ma.enset.inventoryservice.command.dtos;

public record ProductRequestDTO(String name, double price, int quantity, String categoryId) {
}
