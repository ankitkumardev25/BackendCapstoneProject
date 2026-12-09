package com.scaler.backendcapstoneproject.repositories;

import com.scaler.backendcapstoneproject.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);
}
