package com.jumbotail.shipping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a marketplace warehouse where sellers drop off products.
 * <p>
 * Warehouses are distributed across the country. The nearest active warehouse
 * to a seller's location is selected for product drop-off.
 */
@Entity
@Table(name = "warehouses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Warehouse identifier name (e.g., "BLR_Warehouse") */
    @Column(nullable = false)
    private String name;

    /** Warehouse latitude for distance calculations */
    @Column(nullable = false)
    private Double latitude;

    /** Warehouse longitude for distance calculations */
    @Column(nullable = false)
    private Double longitude;

    /** Maximum storage capacity in metric tons */
    private Double capacityTons;

    /** Current occupancy in metric tons */
    private Double currentOccupancyTons;

    /** Whether the warehouse is currently accepting shipments */
    @Column(nullable = false)
    private Boolean isActive = true;
}
