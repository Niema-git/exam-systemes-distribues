package ma.enset.orderservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class GetOrdersByCustomerQuery {
    private String customerId;
}
