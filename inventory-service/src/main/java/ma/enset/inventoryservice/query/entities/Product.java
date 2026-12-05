package ma.enset.inventoryservice.query.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.inventoryservice.enums.ProductState;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private ProductState state;
    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;
}
