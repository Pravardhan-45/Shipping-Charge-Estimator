package com.jumbotail.shipping.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a product listed by a seller on the marketplace.
 * <p>
 * Product weight and dimensions determine shipping logistics.
 * Weight (in kg) is the primary factor for calculating shipping charges.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Product display name (e.g., "Maggie 500g Packet") */
    @Column(nullable = false)
    private String name;

    /** Optional product description */
    private String description;

    /** Product category (e.g., "Noodles", "Rice", "Sugar") */
    private String category;

    /** Selling price in Rupees */
    @Column(nullable = false)
    private Double sellingPrice;

    /** Product weight in kilograms — used for shipping charge calculation */
    @Column(nullable = false)
    private Double weightKg;

    /** Package length in centimeters */
    private Double lengthCm;

    /** Package width in centimeters */
    private Double widthCm;

    /** Package height in centimeters */
    private Double heightCm;

    /** Available stock quantity */
    private Integer stockQuantity;

    /** Seller who owns this product */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    @JsonIgnore
    private Seller seller;
}
