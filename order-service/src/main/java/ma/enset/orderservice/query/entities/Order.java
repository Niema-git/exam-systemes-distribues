package ma.enset.orderservice.query.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import ma.enset.orderservice.enums.OrderStatus;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    private String id;
    private String customerId;
    private Date orderDate;
    private Date deliveryDate;
    private String deliveryAddress;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderLine> lines = new ArrayList<>();

    public List<OrderLine> getLines() {
        return lines == null ? null : new ArrayList<>(lines);
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public double getTotal() {
        return lines.stream().mapToDouble(OrderLine::getAmount).sum();
    }
}
