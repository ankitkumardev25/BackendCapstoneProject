package com.scaler.backendcapstoneproject.repositories;

import com.scaler.backendcapstoneproject.models.Product;
import com.scaler.backendcapstoneproject.models.State;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Load the category in the same query: avoids N+1 queries and
    // LazyInitializationException (open-in-view is disabled)
    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndState(Long id, State state);

    @EntityGraph(attributePaths = "category")
    List<Product> findAllByState(State state);
}
