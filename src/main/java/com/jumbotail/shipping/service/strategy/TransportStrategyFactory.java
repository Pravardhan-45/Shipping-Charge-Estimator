package com.jumbotail.shipping.service.strategy;

import com.jumbotail.shipping.exception.InvalidParameterException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Factory that selects the appropriate {@link TransportStrategy} based on
 * distance.
 * <p>
 * Strategies are injected via Spring's dependency injection and evaluated
 * in {@link org.springframework.core.annotation.Order} priority.
 * This makes the factory open for extension: simply add a new strategy bean
 * and it will be picked up automatically.
 */
@Component
public class TransportStrategyFactory {

    private final List<TransportStrategy> strategies;

    public TransportStrategyFactory(List<TransportStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * Select the transport strategy for a given distance.
     *
     * @param distanceKm Distance from warehouse to customer in km
     * @return The applicable transport strategy
     * @throws InvalidParameterException if no strategy matches (should not happen
     *                                   with default config)
     */
    public TransportStrategy getStrategy(double distanceKm) {
        return strategies.stream()
                .filter(strategy -> strategy.isApplicable(distanceKm))
                .findFirst()
                .orElseThrow(() -> new InvalidParameterException(
                        "No transport mode available for distance: " + distanceKm + " km"));
    }
}
