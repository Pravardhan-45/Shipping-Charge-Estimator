package com.jumbotail.shipping.model.enums;

/**
 * Delivery speed options available to customers.
 * <p>
 * STANDARD: Rs 10 standard courier charge + calculated shipping charge.
 * EXPRESS: Rs 10 standard courier charge + Rs 1.2/kg express surcharge +
 * calculated shipping charge.
 */
public enum DeliverySpeed {
    STANDARD,
    EXPRESS
}
