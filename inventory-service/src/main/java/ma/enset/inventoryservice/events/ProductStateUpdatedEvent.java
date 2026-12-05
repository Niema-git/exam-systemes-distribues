package ma.enset.inventoryservice.events;

import ma.enset.inventoryservice.enums.ProductState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class ProductStateUpdatedEvent {
    private String id;
    private ProductState state;
}
