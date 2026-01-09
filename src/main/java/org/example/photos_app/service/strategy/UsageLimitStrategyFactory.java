package org.example.photos_app.service.strategy;
//
//FACTORY DESIGN PATTERN - because it returns strategy objects based on input

import org.example.photos_app.model.SubscriptionPackage;

public class UsageLimitStrategyFactory {

    public static UsageLimitStrategy forPackage(SubscriptionPackage pack) {
        if (pack == null || pack.getName() == null) {
            throw new IllegalStateException("Invalid subscription package.");
        }

        return switch (pack.getName().toUpperCase()) {
            case "FREE" -> new FreeUsageLimitStrategy();
            case "PRO"  -> new ProUsageLimitStrategy();
            case "GOLD" -> new GoldUsageLimitStrategy();
            default     -> new FreeUsageLimitStrategy();
        };
    }
}
