package ma.enset.inventoryservice.events;

import ma.enset.inventoryservice.enums.ProductState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class ProductStockUpdatedEvent {
    private String id;
    private int quantity;
    private ProductState state;
}
