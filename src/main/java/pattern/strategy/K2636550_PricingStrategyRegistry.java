package pattern.strategy;

import model.K2636550_ProductCategory;

import java.util.EnumMap;
import java.util.Map;

// Strategy registry managing dynamic lookup and mapping of category-specific pricing strategies.
public class K2636550_PricingStrategyRegistry {
    private static final Map<K2636550_ProductCategory, K2636550_PricingStrategy> STRATEGY_MAP = new EnumMap<>(K2636550_ProductCategory.class);

    static {
        STRATEGY_MAP.put(K2636550_ProductCategory.VEGETABLES, new K2636550_VegetablePricingStrategy());
        STRATEGY_MAP.put(K2636550_ProductCategory.FRUITS, new K2636550_FruitPricingStrategy());
        STRATEGY_MAP.put(K2636550_ProductCategory.DAIRY, new K2636550_DairyPricingStrategy());
        STRATEGY_MAP.put(K2636550_ProductCategory.HOUSEHOLD, new K2636550_HouseholdPricingStrategy());
    }

    public static K2636550_PricingStrategy getStrategy(K2636550_ProductCategory category) {
        K2636550_PricingStrategy strategy = STRATEGY_MAP.get(category);
        if (strategy == null) {
            return new K2636550_VegetablePricingStrategy(); // default fallback
        }
        return strategy;
    }
}
