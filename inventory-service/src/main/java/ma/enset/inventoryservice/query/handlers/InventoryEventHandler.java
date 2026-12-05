package ma.enset.inventoryservice.query.handlers;

import ma.enset.inventoryservice.events.CategoryCreatedEvent;
import ma.enset.inventoryservice.events.ProductCreatedEvent;
import ma.enset.inventoryservice.events.ProductStateUpdatedEvent;
import ma.enset.inventoryservice.events.ProductStockUpdatedEvent;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventHandler {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryEventHandler(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(new Category(event.getId(), event.getName(), event.getDescription()));
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        Category category = event.getCategoryId() == null ? null
                : categoryRepository.findById(event.getCategoryId()).orElse(null);
        productRepository.save(Product.builder()
                .id(event.getId())
                .name(event.getName())
                .price(event.getPrice())
                .quantity(event.getQuantity())
                .state(event.getState())
                .category(category)
                .build());
    }

    @EventHandler
    public void on(ProductStockUpdatedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setQuantity(event.getQuantity());
        product.setState(event.getState());
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStateUpdatedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setState(event.getState());
        productRepository.save(product);
    }
}
