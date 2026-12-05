package ma.enset.inventoryservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class CategoryCreatedEvent {
    private String id;
    private String name;
    private String description;
}
