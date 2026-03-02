package com.jumbotail.shipping.repository;

import com.jumbotail.shipping.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for Product entity operations.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Find all products belonging to a specific seller. */
    List<Product> findBySellerId(Long sellerId);
}
