package ma.enset.orderservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class OrderLineData {
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;
}
