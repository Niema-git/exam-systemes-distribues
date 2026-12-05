package ma.enset.inventoryservice.events;

import ma.enset.inventoryservice.enums.ProductState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class ProductCreatedEvent {
    private String id;
    private String name;
    private double price;
    private int quantity;
    private ProductState state;
    private String categoryId;
}
