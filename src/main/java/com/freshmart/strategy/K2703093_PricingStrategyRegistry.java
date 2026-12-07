package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Picks the right pricing strategy for a category.
 *
 * An EnumMap gives constant-time look-up by category. Adding a category means
 * writing one new strategy class and registering it in {@link #createDefault()};
 * the bill decorators, which only call {@link #strategyFor}, stay untouched.
 */
public class K2703093_PricingStrategyRegistry {

    private final Map<K2703093_Category, K2703093_PricingStrategy> strategies =
            new EnumMap<>(K2703093_Category.class);

    /** The four categories from Table 1 of the case study. */
    public static K2703093_PricingStrategyRegistry createDefault() {
        K2703093_PricingStrategyRegistry registry = new K2703093_PricingStrategyRegistry();
        registry.register(new K2703093_VegetablesPricingStrategy());
        registry.register(new K2703093_FruitsPricingStrategy());
        registry.register(new K2703093_DairyPricingStrategy());
        registry.register(new K2703093_HouseholdEssentialsPricingStrategy());
        return registry;
    }

    /** Adds a strategy, or replaces the old one for the same category (e.g. when a rate changes). */
    public void register(K2703093_PricingStrategy strategy) {
        strategies.put(strategy.getCategory(), strategy);
    }

    public K2703093_PricingStrategy strategyFor(K2703093_Category category) {
        K2703093_PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No pricing strategy is registered for " + category);
        }
        return strategy;
    }

    public Collection<K2703093_PricingStrategy> getAll() {
        return Collections.unmodifiableCollection(strategies.values());
    }

    /**
     * Minimum order value for a set of categories: the highest minimum among
     * them (assumption A2), so a mixed order meets every category's minimum.
     */
    public BigDecimal minimumOrderValueFor(Set<K2703093_Category> categories) {
        BigDecimal minimum = BigDecimal.ZERO;
        for (K2703093_Category category : categories) {
            minimum = minimum.max(strategyFor(category).getMinimumOrderValue());
        }
        return minimum;
    }
}
