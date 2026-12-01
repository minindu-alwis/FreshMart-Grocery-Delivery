package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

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
public class E314115_PricingStrategyRegistry {

    private final Map<E314115_Category, E314115_PricingStrategy> strategies =
            new EnumMap<>(E314115_Category.class);

    /** The four categories from Table 1 of the case study. */
    public static E314115_PricingStrategyRegistry createDefault() {
        E314115_PricingStrategyRegistry registry = new E314115_PricingStrategyRegistry();
        registry.register(new E314115_VegetablesPricingStrategy());
        registry.register(new E314115_FruitsPricingStrategy());
        registry.register(new E314115_DairyPricingStrategy());
        registry.register(new E314115_HouseholdEssentialsPricingStrategy());
        return registry;
    }

    /** Adds a strategy, or replaces the old one for the same category (e.g. when a rate changes). */
    public void register(E314115_PricingStrategy strategy) {
        strategies.put(strategy.getCategory(), strategy);
    }

    public E314115_PricingStrategy strategyFor(E314115_Category category) {
        E314115_PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No pricing strategy is registered for " + category);
        }
        return strategy;
    }

    public Collection<E314115_PricingStrategy> getAll() {
        return Collections.unmodifiableCollection(strategies.values());
    }

    /**
     * Minimum order value for a set of categories: the highest minimum among
     * them (assumption A2), so a mixed order meets every category's minimum.
     */
    public BigDecimal minimumOrderValueFor(Set<E314115_Category> categories) {
        BigDecimal minimum = BigDecimal.ZERO;
        for (E314115_Category category : categories) {
            minimum = minimum.max(strategyFor(category).getMinimumOrderValue());
        }
        return minimum;
    }
}
