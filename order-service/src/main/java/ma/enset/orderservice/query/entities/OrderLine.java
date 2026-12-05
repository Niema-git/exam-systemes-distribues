package ma.enset.orderservice.query.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderLine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;
    @ManyToOne
    @JsonIgnore
    private Order order;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public double getAmount() {
        return quantity * unitPrice * (1 - discount / 100);
    }
}
