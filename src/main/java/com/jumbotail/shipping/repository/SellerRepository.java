package com.jumbotail.shipping.repository;

import com.jumbotail.shipping.model.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Seller entity operations.
 */
@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {
}
