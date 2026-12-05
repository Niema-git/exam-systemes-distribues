package ma.enset.inventoryservice.query.handlers;

import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.queries.GetAllCategoriesQuery;
import ma.enset.inventoryservice.query.queries.GetAllProductsQuery;
import ma.enset.inventoryservice.query.queries.GetProductByIdQuery;
import ma.enset.inventoryservice.query.queries.GetProductsByCategoryQuery;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryQueryHandler {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryQueryHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @QueryHandler
    public List<Category> on(GetAllCategoriesQuery query) {
        return categoryRepository.findAll();
    }

    @QueryHandler
    public List<Product> on(GetAllProductsQuery query) {
        return productRepository.findAll();
    }

    @QueryHandler
    public Product on(GetProductByIdQuery query) {
        return productRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Product> on(GetProductsByCategoryQuery query) {
        return productRepository.findByCategoryId(query.getCategoryId());
    }
}
