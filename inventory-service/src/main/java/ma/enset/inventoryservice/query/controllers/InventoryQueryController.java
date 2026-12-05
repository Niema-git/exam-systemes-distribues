package ma.enset.inventoryservice.query.controllers;

import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.query.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.query.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.query.queries.GetProductsByCategoryQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries")
public class InventoryQueryController {
    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<List<Category>> categories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.multipleInstancesOf(Category.class));
    }

    @GetMapping("/products")
    public CompletableFuture<List<Product>> products() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.multipleInstancesOf(Product.class));
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> product(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.instanceOf(Product.class));
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<Product>> productsByCategory(@PathVariable String id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.multipleInstancesOf(Product.class));
    }
}
