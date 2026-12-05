package ma.enset.inventoryservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class GetProductsByCategoryQuery {
    private String categoryId;
}
