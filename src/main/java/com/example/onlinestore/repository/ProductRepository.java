package com.example.onlinestore.repository;
import com.example.onlinestore.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>{
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByPriceBetween(double min, double max);

    @Query("""
    SELECT p FROM Product p
    WHERE LOWER(p.category) = LOWER(:category)
    AND (p.price) >= (:minPrice)
    AND (p.price) <= (:maxPrice)
    """)

    List<Product> findByCategoryAndPriceRange(
            @Param("category") String category,
            @Param("minPrice") double minPrice,
            @Param("maxPrice") double maxPrice);
}

