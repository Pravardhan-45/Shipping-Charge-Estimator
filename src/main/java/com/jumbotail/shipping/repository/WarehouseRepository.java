package com.jumbotail.shipping.repository;

import com.jumbotail.shipping.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for Warehouse entity operations.
 */
@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    /** Retrieve only active warehouses that can accept shipments. */
    List<Warehouse> findByIsActiveTrue();
}
