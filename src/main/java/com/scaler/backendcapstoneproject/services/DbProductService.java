package com.scaler.backendcapstoneproject.services;

import com.scaler.backendcapstoneproject.exceptions.ProductNotFoundException;
import com.scaler.backendcapstoneproject.models.Category;
import com.scaler.backendcapstoneproject.models.Product;
import com.scaler.backendcapstoneproject.models.State;
import com.scaler.backendcapstoneproject.repositories.CategoryRepository;
import com.scaler.backendcapstoneproject.repositories.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Primary   // injected instead of FakeStoreProductService
@Transactional
public class DbProductService implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public DbProductService(ProductRepository productRepository,
                            CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findByIdAndState(id, State.ACTIVE).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAllByState(State.ACTIVE);
    }

    @Override
    public Product createProduct(Product product) {
        product.setId(null);   // the database generates ids; ignore any id sent by the client
        product.setCategory(resolveCategory(product.getCategory()));
        return productRepository.save(product);
    }

    @Override
    public Product replaceProduct(Long id, Product input) {
        Product existing = productRepository.findByIdAndState(id, State.ACTIVE).orElse(null);
        if (existing == null) {
            return null;   // controller turns this into a 404
        }
        // Copy onto the managed entity so createdAt and state are preserved
        existing.setName(input.getName());
        existing.setDescription(input.getDescription());
        existing.setPrice(input.getPrice());
        existing.setImageUrl(input.getImageUrl());
        existing.setCategory(resolveCategory(input.getCategory()));
        return productRepository.save(existing);
    }

    @Override
    public void deleteProduct(Long id) {
        Product existing = productRepository.findByIdAndState(id, State.ACTIVE)
                .orElseThrow(() -> new ProductNotFoundException(id));
        // Soft delete: the row stays, reads filter it out.
        // No save() needed - dirty checking writes the change on commit.
        existing.setState(State.DELETED);
    }

    // Link to an existing category by id, or by name (creating it if it is new)
    private Category resolveCategory(Category input) {
        if (input == null) {
            return null;
        }
        if (input.getId() != null) {
            return categoryRepository.findById(input.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Category with id " + input.getId() + " does not exist"));
        }
        if (input.getName() == null || input.getName().isBlank()) {
            throw new IllegalArgumentException("Category needs an id or a name");
        }
        return categoryRepository.findByName(input.getName())
                .orElseGet(() -> {
                    Category category = new Category();
                    category.setName(input.getName());
                    category.setDescription(input.getDescription());
                    return categoryRepository.save(category);
                });
    }
}
