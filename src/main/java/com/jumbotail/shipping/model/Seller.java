package com.jumbotail.shipping.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a product seller in the marketplace.
 * <p>
 * Sellers can list multiple products. Their location determines the nearest
 * warehouse where they drop off items for shipping.
 */
@Entity
@Table(name = "sellers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Seller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Seller display name (e.g., "Nestle Seller") */
    @Column(nullable = false)
    private String name;

    /** Contact email */
    private String email;

    /** Contact phone number */
    private String phoneNumber;

    /** Business address */
    private String address;

    /** Average seller rating (1.0 – 5.0) */
    private Double rating;

    /** Seller location latitude — used to find nearest warehouse */
    @Column(nullable = false)
    private Double latitude;

    /** Seller location longitude — used to find nearest warehouse */
    @Column(nullable = false)
    private Double longitude;

    /** Products listed by this seller */
    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Product> products = new ArrayList<>();
}
