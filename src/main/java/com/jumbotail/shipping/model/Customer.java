package com.jumbotail.shipping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a Kirana store customer in the marketplace.
 * <p>
 * Customers place orders for products from sellers.
 * Location (latitude/longitude) is used to calculate shipping distance from the
 * warehouse.
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Customer display name (e.g., "Shree Kirana Store") */
    @Column(nullable = false)
    private String name;

    /** Contact phone number */
    @Column(nullable = false)
    private String phoneNumber;

    /** Email address for order confirmations */
    private String email;

    /** Physical street address */
    private String address;

    /** Postal PIN code */
    private String pincode;

    /** GST identification number for B2B invoicing */
    private String gstNumber;

    /** Customer location latitude for distance calculations */
    @Column(nullable = false)
    private Double latitude;

    /** Customer location longitude for distance calculations */
    @Column(nullable = false)
    private Double longitude;
}
