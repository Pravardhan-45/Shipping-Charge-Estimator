package com.jumbotail.shipping.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a geographic location with latitude and longitude.
 * Serializes "lng" field as "long" in JSON to match the API specification.
 */
public record WarehouseLocation(
        double lat,
        @JsonProperty("long") double lng) {
}
